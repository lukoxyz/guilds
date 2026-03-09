package com.github.lukoxyz.guilds.command.arguments;

import com.github.lukoxyz.guilds.GuildsConstants;
import com.github.lukoxyz.guilds.GuildsPlugin;
import com.github.lukoxyz.guilds.misc.command.CommandArgument;
import com.github.lukoxyz.guilds.misc.command.CommandContext;
import com.github.lukoxyz.guilds.model.guild.Guild;
import com.github.lukoxyz.guilds.model.user.User;
import com.github.lukoxyz.guilds.redis.packet.impl.GuildMessagePacket;
import org.bukkit.Bukkit;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.craftbukkit.libs.joptsimple.internal.Strings;
import org.bukkit.entity.Player;

public class ChatArgument implements CommandArgument {

    private final GuildsPlugin plugin;

    public ChatArgument(GuildsPlugin plugin) { this.plugin = plugin; }

    @Override
    public String getPermission() { return null; }

    @Override
    public String getUsage() { return "§cUtilize /guilda chat <mensagem>."; }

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

        if (!user.isViewingGuildChannel()) {

            player.sendMessage("§cO seu canal da guilda deve estar ativo para enviar mensagens para sua guilda.");
            return;

        }

        String message = Strings.join(context.getArguments(), " ");
        String formattedMessage = String.format("§b§l[GUILDA]§r §f%s§b: %s", player.getName(), message);

        guild.getMemberList().stream().filter(User::isViewingGuildChannel).forEach(guildUser -> {

            Player guildPlayer = Bukkit.getPlayerExact(guildUser.getName());

            if (guildPlayer == null) return;

            guildPlayer.sendMessage(formattedMessage);

        });

        new GuildMessagePacket(guild.getColorlessTag(), player.getName(), message).write(plugin.getRedis());

    }

}
