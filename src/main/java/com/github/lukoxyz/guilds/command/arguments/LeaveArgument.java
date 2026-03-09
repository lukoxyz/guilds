package com.github.lukoxyz.guilds.command.arguments;

import com.github.lukoxyz.guilds.GuildsConstants;
import com.github.lukoxyz.guilds.GuildsPlugin;
import com.github.lukoxyz.guilds.misc.command.CommandArgument;
import com.github.lukoxyz.guilds.misc.command.CommandContext;
import com.github.lukoxyz.guilds.model.guild.Guild;
import com.github.lukoxyz.guilds.model.user.User;
import com.github.lukoxyz.guilds.redis.packet.impl.LeaveGuildPacket;
import com.github.lukoxyz.guilds.storage.Storage;
import org.bukkit.Bukkit;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.Objects;

public class LeaveArgument implements CommandArgument {

    private final GuildsPlugin plugin;

    public LeaveArgument(GuildsPlugin plugin) { this.plugin = plugin; }

    @Override
    public String getPermission() { return null; }

    @Override
    public String getUsage() { return "§cUtilize /guilda sair."; }

    @Override
    public int getRequiredArgs() { return 0; }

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

        if (user.getRoleId() == GuildsConstants.FOUNDER_ROLE.getId()) {

            player.sendMessage("§cVocê é o fundador da guilda, portanto, deve passar a liderança ou desfaze-lá.");
            return;

        }

        Storage storage = plugin.getStorage();

        guild.getMembers().stream().map(Bukkit::getPlayerExact)
                .filter(Objects::nonNull).forEach(guildPlayer -> guildPlayer.sendMessage(String.format(GuildsConstants.LEAVE_GUILD, user.getName())));

        guild.getMembers().remove(user.getName());

        user.setGuildColorlessTag(null);
        user.setRoleId(GuildsConstants.NONE_ROLE.getId());

        plugin.getWorkStealingPool().execute(() -> {

            storage.insertUser(user);
            storage.insertGuild(guild);

        });

        new LeaveGuildPacket(user).write(plugin.getRedis());

    }

}
