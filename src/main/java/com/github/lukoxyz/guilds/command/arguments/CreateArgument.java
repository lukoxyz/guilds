package com.github.lukoxyz.guilds.command.arguments;

import com.github.lukoxyz.guilds.GuildsConstants;
import com.github.lukoxyz.guilds.GuildsPlugin;
import com.github.lukoxyz.guilds.enums.PermissionType;
import com.github.lukoxyz.guilds.misc.command.CommandArgument;
import com.github.lukoxyz.guilds.misc.command.CommandContext;
import com.github.lukoxyz.guilds.model.guild.Guild;
import com.github.lukoxyz.guilds.model.user.User;
import com.github.lukoxyz.guilds.redis.packet.impl.CreateGuildPacket;
import com.github.lukoxyz.guilds.storage.Storage;
import com.google.common.collect.Maps;
import org.bukkit.ChatColor;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.Iterator;

public class CreateArgument implements CommandArgument {

    private final GuildsPlugin plugin;

    public CreateArgument(GuildsPlugin plugin) { this.plugin = plugin; }

    @Override
    public String getPermission() { return null; }

    @Override
    public String getUsage() { return "§cUtilize /guilda criar <tag colorida> <nome>."; }

    @Override
    public int getRequiredArgs() { return 2; }

    @Override
    public void execute(CommandContext context) {

        if (context.getSender() instanceof ConsoleCommandSender) {

            context.getSender().sendMessage(GuildsConstants.CANNOT_PERFORM_FROM_CONSOLE);
            return;

        }

        Player player = context.getSenderAsPlayer();
        User user = plugin.getUserCache().get(player.getName());

        if (user == null) {

            player.sendMessage(GuildsConstants.CANNOT_FIND_USER);
            return;

        }

        if (user.hasGuild()) {

            player.sendMessage(String.format("§cVocê já é %s de uma guilda.", user.getRole().getName().toLowerCase()));
            return;

        }

        String tag = ChatColor.translateAlternateColorCodes('&', GuildsConstants.FORCE_UPPERCASE_TAG ? context.getAsString(0).toUpperCase() : context.getAsString(0));
        String colorlessTag = ChatColor.stripColor(tag);

        if (colorlessTag.length() < GuildsConstants.MIN_TAG_LENGTH || colorlessTag.length() > GuildsConstants.MAX_TAG_LENGTH) {

            player.sendMessage(String.format("§cA tag da guilda deve possuir entre %s e %s caracteres.", GuildsConstants.MIN_TAG_LENGTH, GuildsConstants.MAX_TAG_LENGTH));
            return;

        }

        if (!colorlessTag.matches("[a-zA-Z0-9]*")
                || tag.contains("&k") || tag.contains("&l") || tag.contains("&m") || tag.contains("&n")) {

            player.sendMessage("§cA tag da guilda não pode conter caracteres especiais.");
            return;

        }

        String[] nameParts = new String[context.getArguments().length - 1];

        System.arraycopy(context.getArguments(), 1, nameParts, 0, context.getArguments().length - 1);

        Iterator<String> nameIterator = Arrays.stream(nameParts).iterator();
        StringBuilder nameBuilder = new StringBuilder();

        while (nameIterator.hasNext()) {

            nameBuilder.append(nameIterator.next());

            if (nameIterator.hasNext()) nameBuilder.append(" ");

        }

        String name = nameBuilder.toString();

        if (name.length() < GuildsConstants.MIN_NAME_LENGTH || name.length() > GuildsConstants.MAX_NAME_LENGTH) {

            player.sendMessage(String.format("§cO nome da guilda deve possuir entre %s e %s caracteres.", GuildsConstants.MIN_NAME_LENGTH, GuildsConstants.MAX_NAME_LENGTH));
            return;

        }

        if (!name.matches("[a-zA-Z0-9 ]*")) {

            player.sendMessage("§cO nome da guilda não pode conter caracteres especiais.");
            return;

        }

        Guild guildFoundByTag = plugin.getGuildCache().get(colorlessTag);

        if (guildFoundByTag != null) {

            player.sendMessage(String.format("§cA tag %s já está sendo utilizada por outra guilda.", colorlessTag));
            return;

        }

        Guild guildFoundByName = plugin.getGuildCache().get(name);

        if (guildFoundByName != null) {

            player.sendMessage(String.format("§cO nome %s já está sendo utilizado por outra guilda.", name));
            return;

        }

        Guild guild = Guild.of(tag, colorlessTag, name, null, null);

        guild.getRoles().put(GuildsConstants.FOUNDER_ROLE, Maps.newHashMap());
        guild.getRoles().put(GuildsConstants.MEMBER_ROLE, Maps.newHashMap());

        for (PermissionType permissionType : PermissionType.values()) {

            guild.getRolePermissions(GuildsConstants.FOUNDER_ROLE).put(permissionType, true);
            guild.getRolePermissions(GuildsConstants.MEMBER_ROLE).put(permissionType, false);

        }

        user.setGuildColorlessTag(colorlessTag);

        guild.getMembers().add(player.getName());
        guild.changeRole(user, GuildsConstants.FOUNDER_ROLE.getId());

        plugin.getGuildCache().add(guild);

        plugin.getWorkStealingPool().execute(() -> {

            Storage storage = plugin.getStorage();

            storage.insertUser(user);
            storage.insertGuild(guild);

        });

        new CreateGuildPacket(user, guild).write(plugin.getRedis());
        player.sendMessage("§aYay! Você criou sua própria guilda com êxito!");

    }

}
