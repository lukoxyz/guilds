package com.github.lukoxyz.guilds.command.arguments;

import com.github.lukoxyz.guilds.GuildsConstants;
import com.github.lukoxyz.guilds.GuildsPlugin;
import com.github.lukoxyz.guilds.enums.PermissionType;
import com.github.lukoxyz.guilds.misc.command.CommandArgument;
import com.github.lukoxyz.guilds.misc.command.CommandContext;
import com.github.lukoxyz.guilds.model.guild.Guild;
import com.github.lukoxyz.guilds.model.user.User;
import com.github.lukoxyz.guilds.redis.packet.impl.GuildUpdatePacket;
import org.bukkit.ChatColor;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

public class TagArgument implements CommandArgument {

    private final GuildsPlugin plugin;

    public TagArgument(GuildsPlugin plugin) { this.plugin = plugin; }

    @Override
    public String getPermission() { return null; }

    @Override
    public String getUsage() { return "§cUtilize /guilda tag <tag colorida>."; }

    @Override
    public int getRequiredArgs() { return 1; }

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

        Guild guild = user.getGuild();

        if (guild == null) {

            player.sendMessage(GuildsConstants.WITHOUT_GUILD);
            return;

        }

        if (!guild.getRolePermissions(user.getRole()).get(PermissionType.UPDATE_TAG)) {

            player.sendMessage(GuildsConstants.INSUFFICIENT_ROLE);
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

        Guild guildFoundByTag = plugin.getGuildCache().get(colorlessTag);

        if (guildFoundByTag != null) {

            player.sendMessage(String.format("§cA tag %s já está sendo utilizada por outra guilda.", colorlessTag));
            return;

        }

        guild.setTag(tag);
        guild.setColorlessTag(colorlessTag);

        player.sendMessage(String.format("§aA tag da guilda foi alterada para: §7%s", tag));

        plugin.getWorkStealingPool().execute(() -> plugin.getStorage().insertGuild(guild));
        new GuildUpdatePacket(guild).write(plugin.getRedis());

    }

}
