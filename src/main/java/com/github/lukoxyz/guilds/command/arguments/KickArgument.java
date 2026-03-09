package com.github.lukoxyz.guilds.command.arguments;

import com.github.lukoxyz.guilds.GuildsConstants;
import com.github.lukoxyz.guilds.GuildsPlugin;
import com.github.lukoxyz.guilds.enums.PermissionType;
import com.github.lukoxyz.guilds.misc.command.CommandArgument;
import com.github.lukoxyz.guilds.misc.command.CommandContext;
import com.github.lukoxyz.guilds.model.guild.Guild;
import com.github.lukoxyz.guilds.model.user.User;
import com.github.lukoxyz.guilds.redis.packet.impl.LeaveGuildPacket;
import com.github.lukoxyz.guilds.redis.packet.impl.UsersMessagePacket;
import com.github.lukoxyz.guilds.storage.Storage;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.Objects;

public class KickArgument implements CommandArgument {

    private final GuildsPlugin plugin;

    public KickArgument(GuildsPlugin plugin) { this.plugin = plugin; }

    @Override
    public String getPermission() { return null; }

    @Override
    public String getUsage() { return "§cUtilize /guilda expulsar <jogador>."; }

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

        if (!guild.getRolePermissions(user.getRole()).get(PermissionType.KICK)) {

            player.sendMessage(GuildsConstants.INSUFFICIENT_ROLE);
            return;

        }

        User targetUser = plugin.getUserCache().get(context.getAsString(0));

        if (targetUser == null || !guild.getColorlessTag().equals(targetUser.getGuildColorlessTag())) {

            player.sendMessage(GuildsConstants.IN_A_DIFFERENT_GUILD);
            return;

        }

        Storage storage = plugin.getStorage();

        guild.getMembers().remove(targetUser.getName());

        targetUser.setGuildColorlessTag(null);
        targetUser.setRoleId(GuildsConstants.NONE_ROLE.getId());

        String message = String.format(GuildsConstants.LEAVE_GUILD, targetUser.getName());

        guild.getMembers().stream().map(Bukkit::getPlayerExact)
                .filter(Objects::nonNull).forEach(guildPlayer -> guildPlayer.sendMessage(message));

        Player targetPlayer = Bukkit.getPlayerExact(targetUser.getName());

        if (targetPlayer != null)
            targetPlayer.sendMessage(message);

        else new UsersMessagePacket(new BaseComponent[] { new TextComponent(message) }, targetUser).write(plugin.getRedis());

        plugin.getWorkStealingPool().execute(() -> {

            storage.insertUser(targetUser);
            storage.insertGuild(guild);

        });

        new LeaveGuildPacket(user).write(plugin.getRedis());

    }

}
