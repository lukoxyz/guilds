package com.github.lukoxyz.guilds.command.arguments;

import com.github.lukoxyz.guilds.GuildsConstants;
import com.github.lukoxyz.guilds.GuildsPlugin;
import com.github.lukoxyz.guilds.misc.command.CommandArgument;
import com.github.lukoxyz.guilds.misc.command.CommandContext;
import com.github.lukoxyz.guilds.model.guild.Guild;
import com.github.lukoxyz.guilds.model.user.User;
import com.github.lukoxyz.guilds.redis.packet.impl.GuildUpdatePacket;
import com.github.lukoxyz.guilds.redis.packet.impl.UserUpdatePacket;
import com.github.lukoxyz.guilds.redis.packet.impl.UsersMessagePacket;
import com.github.lukoxyz.guilds.storage.Storage;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

public class JoinArgument implements CommandArgument {

    private final GuildsPlugin plugin;

    public JoinArgument(GuildsPlugin plugin) { this.plugin = plugin; }

    @Override
    public String getPermission() { return null; }

    @Override
    public String getUsage() { return "1§cUtilize /guilda entrar <guilda>."; }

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

        if (user.hasGuild()) {

            player.sendMessage("§cVocê já está em uma guilda.");
            return;

        }

        Guild guild = plugin.getGuildCache().get(context.getAsString(0));

        if (guild == null) {

            player.sendMessage(GuildsConstants.CANNOT_FIND_GUILD);
            return;

        }

        if (!guild.getInvites().containsKey(player.getName())) {

            player.sendMessage("§cVocê não possui um convite para entrar nesta guilda.");
            return;

        }

        user.setGuildColorlessTag(guild.getColorlessTag());
        guild.changeRole(user, GuildsConstants.MEMBER_ROLE.getId());

        guild.getMembers().add(user.getName());
        guild.getInvites().remove(user.getName());

        new GuildUpdatePacket(guild).write(plugin.getRedis());
        new UserUpdatePacket(user).write(plugin.getRedis());

        plugin.getWorkStealingPool().execute(() -> {

            Storage storage = plugin.getStorage();

            storage.insertGuild(guild);
            storage.insertUser(user);

        });

        String joinMessage = String.format("§a%s entrou para a guilda!", player.getName());

        guild.getMemberList().forEach(guildUser -> {

            Player guildPlayer = Bukkit.getPlayerExact(guildUser.getName());

            if (guildPlayer == null) return;

            guildPlayer.sendMessage(joinMessage);

        });

        new UsersMessagePacket(new BaseComponent[] { new TextComponent(joinMessage) }, guild.getMemberList().toArray(new User[0])).write(plugin.getRedis());

    }

}
