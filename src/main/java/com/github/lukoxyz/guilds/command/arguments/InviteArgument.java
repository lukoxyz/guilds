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
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import org.bukkit.Bukkit;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.concurrent.TimeUnit;

public class InviteArgument implements CommandArgument {

    private final GuildsPlugin plugin;

    public InviteArgument(GuildsPlugin plugin) {

        this.plugin = plugin;

        Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, () -> {

            long currentTime = System.currentTimeMillis();

            plugin.getGuildCache().values().forEach(guild -> {

                for (Map.Entry<String, Long> entry : guild.getInvites().entrySet()) {

                    if (currentTime - entry.getValue() < TimeUnit.MINUTES.toMillis(15)) continue;

                    guild.getInvites().remove(entry.getKey());

                    Player targetPlayer = Bukkit.getPlayerExact(entry.getKey());
                    String targetMessage = String.format("§cO convite recebido da guilda %s expirou!", guild.getName());

                    if (targetPlayer != null)
                        targetPlayer.sendMessage(targetMessage);

                    guild.getMemberList().forEach(user -> {

                        Player guildPlayer = Bukkit.getPlayerExact(user.getName());

                        if (guildPlayer == null) return;

                        guildPlayer.sendMessage(String.format("§cO convite da guilda enviado para %s expirou!", entry.getKey()));

                    });

                }

            });

        }, 20L * 60, 20L * 60);

    }

    @Override
    public String getPermission() { return null; }

    @Override
    public String getUsage() { return "§cUtilize /guilda convite <enviar/remover> <jogador>."; }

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

        Guild guild = user.getGuild();

        if (guild == null) {

            player.sendMessage(GuildsConstants.WITHOUT_GUILD);
            return;

        }

        if (!guild.getRolePermissions(user.getRole()).get(PermissionType.INVITE)) {

            player.sendMessage(GuildsConstants.INSUFFICIENT_ROLE);
            return;

        }

        User targetUser = plugin.getUserCache().get(context.getAsString(1));

        if (targetUser == null || targetUser.hasGuild()) {

            player.sendMessage(GuildsConstants.IN_A_DIFFERENT_GUILD);
            return;

        }

        switch (context.getAsString(0).toUpperCase()) {

            case "REMOVER": {

                if (!guild.getInvites().containsKey(targetUser.getName())) {

                    player.sendMessage("§cEste jogador não possui um convite pendente para entrar na guilda.");
                    return;

                }

                guild.getInvites().remove(targetUser.getName());
                player.sendMessage(String.format("§aVocê removeu o convite de %s com sucesso!", targetUser.getName()));

                new GuildUpdatePacket(guild).write(plugin.getRedis());
                plugin.getWorkStealingPool().execute(() -> plugin.getStorage().insertGuild(guild));

                return;

            }

            case "ENVIAR": {

                if (guild.getInvites().containsKey(targetUser.getName())) {

                    player.sendMessage("§cEste jogador já possui um convite pendente para entrar na guilda.");
                    return;

                }

                if (!targetUser.isOnline()) {

                    player.sendMessage("§cEste jogador não está online.");
                    return;

                }

                guild.getInvites().put(targetUser.getName(), System.currentTimeMillis());

                new GuildUpdatePacket(guild).write(plugin.getRedis());
                plugin.getWorkStealingPool().execute(() -> plugin.getStorage().insertGuild(guild));

                Player targetPlayer = Bukkit.getPlayerExact(targetUser.getName());
                ComponentBuilder componentBuilder = new ComponentBuilder("");

                componentBuilder
                        .append(player.getName()).color(ChatColor.GREEN)
                        .append(" ", ComponentBuilder.FormatRetention.FORMATTING)
                        .color(ChatColor.GREEN)
                        .append("convidou você para a guilda ").append(guild.getName()).append("!")
                        .append("\n", ComponentBuilder.FormatRetention.FORMATTING)
                        .append("Clique ").color(ChatColor.GREEN)
                        .append("", ComponentBuilder.FormatRetention.FORMATTING)
                        .append("§lAQUI").color(ChatColor.AQUA)
                        .event(new ClickEvent(ClickEvent.Action.RUN_COMMAND, String.format("/guilda entrar %s", guild.getColorlessTag())))
                        .event(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("Aceitar o convite!").color(ChatColor.GRAY).create()))
                        .append(" ", ComponentBuilder.FormatRetention.FORMATTING)
                        .append("para aceitar o convite.").color(ChatColor.GREEN);

                player.sendMessage(String.format("§aVocê convidou %s para a guilda.", targetUser.getName()));

                BaseComponent[] targetMessage = componentBuilder.create();

                if (targetPlayer != null)
                    targetPlayer.spigot().sendMessage(targetMessage);

                else new UsersMessagePacket(targetMessage, targetUser).write(plugin.getRedis());

                return;

            }

        }

        return;

    }

}
