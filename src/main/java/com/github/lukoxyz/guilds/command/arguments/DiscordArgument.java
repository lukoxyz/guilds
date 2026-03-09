package com.github.lukoxyz.guilds.command.arguments;

import com.github.lukoxyz.guilds.GuildsConstants;
import com.github.lukoxyz.guilds.GuildsPlugin;
import com.github.lukoxyz.guilds.enums.PermissionType;
import com.github.lukoxyz.guilds.misc.command.CommandArgument;
import com.github.lukoxyz.guilds.misc.command.CommandContext;
import com.github.lukoxyz.guilds.model.guild.Guild;
import com.github.lukoxyz.guilds.model.user.User;
import com.github.lukoxyz.guilds.redis.packet.impl.GuildUpdatePacket;
import com.github.lukoxyz.guilds.redis.packet.impl.UsersMessagePacket;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

public class DiscordArgument implements CommandArgument {

    private final GuildsPlugin plugin;

    public DiscordArgument(GuildsPlugin plugin) { this.plugin = plugin; }

    @Override
    public String getPermission() { return null; }

    @Override
    public String getUsage() { return "§cUtilize /guilda discord <reset/link>."; }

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

        if (!guild.getRolePermissions(user.getRole()).get(PermissionType.UPDATE_DISCORD)) {

            player.sendMessage(GuildsConstants.INSUFFICIENT_ROLE);
            return;

        }

        String link = context.getAsString(0);

        if (link.equalsIgnoreCase("reset")) guild.setDiscordLink(null);

        else {

            if (!link.matches("^https://discord\\.gg/[A-Za-z0-9]+$")) {

                player.sendMessage("§cVocê inseriu um link inválido, o link deve estar no seguinte padrão: https://discord.gg/CÓDIGO DO CONVITE.");
                return;

            }

            guild.setDiscordLink(link);

        }

        String updateMessage = String.format("§a%s atualizou o link do discord da guilda.", player.getName());

        guild.getMemberList().forEach(guildUser -> {

            Player guildPlayer = Bukkit.getPlayerExact(guildUser.getName());

            if (guildPlayer == null) return;

            guildPlayer.sendMessage(updateMessage);

        });

        new UsersMessagePacket(new BaseComponent[] { new TextComponent(updateMessage) }, guild.getMemberList().toArray(new User[0])).write(plugin.getRedis());
        new GuildUpdatePacket(guild).write(plugin.getRedis());

        plugin.getWorkStealingPool().execute(() -> plugin.getStorage().insertGuild(guild));

    }

}
