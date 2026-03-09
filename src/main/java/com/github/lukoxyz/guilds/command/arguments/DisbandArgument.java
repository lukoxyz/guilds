package com.github.lukoxyz.guilds.command.arguments;

import com.github.lukoxyz.guilds.GuildsConstants;
import com.github.lukoxyz.guilds.GuildsPlugin;
import com.github.lukoxyz.guilds.misc.command.CommandArgument;
import com.github.lukoxyz.guilds.misc.command.CommandContext;
import com.github.lukoxyz.guilds.model.guild.Guild;
import com.github.lukoxyz.guilds.model.user.User;
import com.github.lukoxyz.guilds.redis.packet.impl.DeleteGuildPacket;
import com.github.lukoxyz.guilds.storage.Storage;
import org.bukkit.Bukkit;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

public class DisbandArgument implements CommandArgument {

    private final GuildsPlugin plugin;

    public DisbandArgument(GuildsPlugin plugin) { this.plugin = plugin; }

    @Override
    public String getPermission() { return null; }

    @Override
    public String getUsage() { return "§cUtilize /guilda desfazer."; }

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

        if (user.getRoleId() != GuildsConstants.FOUNDER_ROLE.getId()) {

            player.sendMessage("§cApenas o fundador da guilda pode desfaze-lá.");
            return;

        }

        Storage storage = plugin.getStorage();

        guild.getMemberList().forEach(guildUser -> {

            guildUser.setGuildColorlessTag(null);
            guildUser.setRoleId(GuildsConstants.NONE_ROLE.getId());

            Player guildPlayer = Bukkit.getPlayerExact(guildUser.getName());

            if (guildPlayer != null)
                guildPlayer.sendMessage(GuildsConstants.DELETE_GUILD);

            plugin.getWorkStealingPool().execute(() -> storage.insertUser(guildUser));

        });

        plugin.getGuildCache().remove(guild.getColorlessTag());
        plugin.getWorkStealingPool().execute(() -> storage.deleteGuild(guild.getColorlessTag()));

        new DeleteGuildPacket(guild).write(plugin.getRedis());

    }

}
