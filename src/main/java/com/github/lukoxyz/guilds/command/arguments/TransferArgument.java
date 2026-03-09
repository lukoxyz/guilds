package com.github.lukoxyz.guilds.command.arguments;

import com.github.lukoxyz.guilds.GuildsConstants;
import com.github.lukoxyz.guilds.GuildsPlugin;
import com.github.lukoxyz.guilds.misc.command.CommandArgument;
import com.github.lukoxyz.guilds.misc.command.CommandContext;
import com.github.lukoxyz.guilds.model.guild.Guild;
import com.github.lukoxyz.guilds.model.user.User;
import com.github.lukoxyz.guilds.redis.packet.impl.UserUpdatePacket;
import com.github.lukoxyz.guilds.redis.packet.impl.UsersMessagePacket;
import com.github.lukoxyz.guilds.storage.Storage;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

public class TransferArgument implements CommandArgument {

    private final GuildsPlugin plugin;

    public TransferArgument(GuildsPlugin plugin) { this.plugin = plugin; }

    @Override
    public String getPermission() { return null; }

    @Override
    public String getUsage() { return "§cUtilize /guilda transferir <jogador>."; }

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

        if (user.getRoleId() != GuildsConstants.FOUNDER_ROLE.getId()) {

            player.sendMessage("§cApenas o fundador da guilda pode passar a liderança da mesma.");
            return;

        }

        Guild guild = user.getGuild();

        if (guild == null) {

            player.sendMessage(GuildsConstants.WITHOUT_GUILD);
            return;

        }

        User targetUser = plugin.getUserCache().get(context.getAsString(0));

        if (targetUser == null || !guild.getColorlessTag().equals(targetUser.getGuildColorlessTag())) {

            player.sendMessage(GuildsConstants.IN_A_DIFFERENT_GUILD);
            return;

        }

        guild.changeRole(user, targetUser.getRoleId());
        guild.changeRole(targetUser, GuildsConstants.FOUNDER_ROLE.getId());

        player.sendMessage(String.format("§aVocê trasnferiu a guilda para %s.", targetUser.getName()));

        Player targetPlayer = Bukkit.getPlayerExact(targetUser.getName());
        String targetMessage = String.format("§aA liderança da guilda %s foi transferida para você.", guild.getName());

        if (targetPlayer != null)
            targetPlayer.sendMessage(targetMessage);

        else new UsersMessagePacket(new BaseComponent[] { new TextComponent(targetMessage) }, targetUser).write(plugin.getRedis());

        new UserUpdatePacket(user).write(plugin.getRedis());
        new UserUpdatePacket(targetUser).write(plugin.getRedis());

        plugin.getWorkStealingPool().execute(() -> {

            Storage storage = plugin.getStorage();

            storage.insertUser(user);
            storage.insertUser(targetUser);

        });

    }

}
