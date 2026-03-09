package com.github.lukoxyz.guilds.command.arguments;

import com.github.lukoxyz.guilds.GuildsConstants;
import com.github.lukoxyz.guilds.GuildsPlugin;
import com.github.lukoxyz.guilds.enums.PermissionType;
import com.github.lukoxyz.guilds.misc.command.CommandArgument;
import com.github.lukoxyz.guilds.misc.command.CommandContext;
import com.github.lukoxyz.guilds.model.guild.Guild;
import com.github.lukoxyz.guilds.model.user.User;
import com.github.lukoxyz.guilds.redis.packet.impl.UserUpdatePacket;
import com.github.lukoxyz.guilds.redis.packet.impl.UsersMessagePacket;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public class PromoteArgument implements CommandArgument {

    private final GuildsPlugin plugin;

    public PromoteArgument(GuildsPlugin plugin) { this.plugin = plugin; }

    @Override
    public String getPermission() { return null; }

    @Override
    public String getUsage() { return "§cUtilize /guilda promover <jogador>."; }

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

        if (!guild.getRolePermissions(user.getRole()).get(PermissionType.PROMOTE)) {

            player.sendMessage(GuildsConstants.INSUFFICIENT_ROLE);
            return;

        }

        User targetUser = plugin.getUserCache().get(context.getAsString(0));

        if (targetUser == null || !guild.getColorlessTag().equals(targetUser.getGuildColorlessTag())) {

            player.sendMessage(GuildsConstants.IN_A_DIFFERENT_GUILD);
            return;

        }

        if (targetUser.getRoleId() >= user.getRoleId()) {

            player.sendMessage("§cEste jogador possui um cargo maior ou igual ao seu.");
            return;

        }

        Guild.Role newRole = null;

        try {

            List<Guild.Role> roleList = guild.getRoleList();

            roleList.removeIf(guildRole -> guildRole.getId() == GuildsConstants.FOUNDER_ROLE.getId());

            newRole = roleList.get(roleList.indexOf(targetUser.getRole()) + 1);

        }

        catch (Exception exception) {

            player.sendMessage("§cEste jogador já está no maior cargo da guilda.");
            return;

        }

        if (newRole.getId() == Integer.MAX_VALUE) {

            player.sendMessage("§cApenas é permitido um fundador por guilda.");
            return;

        }

        guild.changeRole(targetUser, newRole.getId());
        player.sendMessage(String.format("§aVocê promoveu %s para %s.", targetUser.getName(), newRole.getName()));

        Player targetPlayer = Bukkit.getPlayerExact(targetUser.getName());
        String targetMessage = String.format("§aVocê foi promovido para %s.", newRole.getName());

        if (targetPlayer != null)
            targetPlayer.sendMessage(targetMessage);

        else new UsersMessagePacket(new BaseComponent[] { new TextComponent(targetMessage) }, targetUser).write(plugin.getRedis());

        new UserUpdatePacket(targetUser).write(plugin.getRedis());
        plugin.getWorkStealingPool().execute(() -> plugin.getStorage().insertUser(targetUser));

    }

}
