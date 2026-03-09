package com.github.lukoxyz.guilds.command;

import com.github.lukoxyz.guilds.GuildsConstants;
import com.github.lukoxyz.guilds.GuildsPlugin;
import com.github.lukoxyz.guilds.command.arguments.*;
import com.github.lukoxyz.guilds.misc.command.CommandContext;
import com.github.lukoxyz.guilds.misc.command.CustomCommand;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

public class GuildCustomCommand extends CustomCommand {

    public GuildCustomCommand(GuildsPlugin plugin) {

        super("guild", "Main command of the guild system", "§cUtilize /guilda para obter ajuda.", "", "§cVocê não está autorizazdo a utilizar este comando.", "guilda");

        withArgument("menu", new MenuArgument(plugin));

        withArgument("criar", new CreateArgument(plugin));
        withArgument("desfazer", new DisbandArgument(plugin));

        withArgument("sair", new LeaveArgument(plugin));
        withArgument("expulsar", new KickArgument(plugin));

        withArgument("chat", new ChatArgument(plugin));

        withArgument("tag", new TagArgument(plugin));

        withArgument("transferir", new TransferArgument(plugin));
        withArgument("promover", new PromoteArgument(plugin));
        withArgument("rebaixar", new DemoteArgument(plugin));


        withArgument("convite", new InviteArgument(plugin));
        withArgument("entrar", new JoinArgument(plugin));

        withArgument("discord", new DiscordArgument(plugin));

    }

    @Override
    protected void executeEmpty(CommandContext context) {

        if (context.getSender() instanceof ConsoleCommandSender) {

            context.getSender().sendMessage(GuildsConstants.CANNOT_PERFORM_FROM_CONSOLE);
            return;

        }

        Player player = context.getSenderAsPlayer();

        ComponentBuilder componentBuilder = new ComponentBuilder(" \n‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒").color(ChatColor.AQUA);

        componentBuilder
                .append("\n/guilda criar <tag colorida> <nome>", ComponentBuilder.FormatRetention.FORMATTING)
                .color(ChatColor.YELLOW)
                .event(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/guilda criar "))
                .event(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("Clique para colocar o comando no chat.").color(ChatColor.GRAY).create()))
                .append(" - ").color(ChatColor.GRAY).append("Cria uma guilda com um nome e uma tag específica.");

        componentBuilder
                .append("\n/guilda convite enviar <jogador>", ComponentBuilder.FormatRetention.FORMATTING)
                .color(ChatColor.YELLOW)
                .event(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/guilda convite enviar "))
                .event(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("Clique para colocar o comando no chat.").color(ChatColor.GRAY).create()))
                .append(" - ").color(ChatColor.GRAY).append("Convida um jogador específico para sua guilda.");

        componentBuilder
                .append("\n/guilda convite remover <jogador>", ComponentBuilder.FormatRetention.FORMATTING)
                .color(ChatColor.YELLOW)
                .event(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/guilda convite remover "))
                .event(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("Clique para colocar o comando no chat.").color(ChatColor.GRAY).create()))
                .append(" - ").color(ChatColor.GRAY).append("Remove o convite de um jogador específico.");

        componentBuilder
                .append("\n/guilda entrar <guilda>", ComponentBuilder.FormatRetention.FORMATTING)
                .color(ChatColor.YELLOW)
                .event(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/guilda entrar "))
                .event(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("Clique para colocar o comando no chat.").color(ChatColor.GRAY).create()))
                .append(" - ").color(ChatColor.GRAY).append("Entra para uma guilda específica.");


        componentBuilder
                .append("\n/guilda sair", ComponentBuilder.FormatRetention.FORMATTING)
                .color(ChatColor.YELLOW)
                .event(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/guilda sair"))
                .event(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("Clique para colocar o comando no chat.").color(ChatColor.GRAY).create()))
                .append(" - ").color(ChatColor.GRAY).append("Sai da sua guilda atual.");

        componentBuilder
                .append("\n/guilda desfazer", ComponentBuilder.FormatRetention.FORMATTING)
                .color(ChatColor.YELLOW)
                .event(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/guilda desfazer"))
                .event(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("Clique para colocar o comando no chat.").color(ChatColor.GRAY).create()))
                .append(" - ").color(ChatColor.GRAY).append("Desfaz sua guilda atual.");

        componentBuilder
                .append("\n/guilda promover <jogador>", ComponentBuilder.FormatRetention.FORMATTING)
                .color(ChatColor.YELLOW)
                .event(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/guilda promover "))
                .event(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("Clique para colocar o comando no chat.").color(ChatColor.GRAY).create()))
                .append(" - ").color(ChatColor.GRAY).append("Promove um jogador específico de sua guilda.");

        componentBuilder
                .append("\n/guilda rebaixar <jogador>", ComponentBuilder.FormatRetention.FORMATTING)
                .color(ChatColor.YELLOW)
                .event(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/guilda rebaixar "))
                .event(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("Clique para colocar o comando no chat.").color(ChatColor.GRAY).create()))
                .append(" - ").color(ChatColor.GRAY).append("Rebaixa um jogador específico de sua guilda.");

        componentBuilder
                .append("\n/guilda transferir <jogador>", ComponentBuilder.FormatRetention.FORMATTING)
                .color(ChatColor.YELLOW)
                .event(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/guilda transferir "))
                .event(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("Clique para colocar o comando no chat.").color(ChatColor.GRAY).create()))
                .append(" - ").color(ChatColor.GRAY).append("Transfere a liderança da guilda para um jogador específico.");


        componentBuilder
                .append("\n/guilda chat <mensagem>", ComponentBuilder.FormatRetention.FORMATTING)
                .color(ChatColor.YELLOW)
                .event(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/guilda chat "))
                .event(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("Clique para colocar o comando no chat.").color(ChatColor.GRAY).create()))
                .append(" - ").color(ChatColor.GRAY).append("Envia uma mensagem para o canal exclusivo da guilda.");

        componentBuilder
                .append("\n/guilda discord", ComponentBuilder.FormatRetention.FORMATTING)
                .color(ChatColor.YELLOW)
                .event(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/guilda discord"))
                .event(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("Clique para colocar o comando no chat.").color(ChatColor.GRAY).create()))
                .append(" - ").color(ChatColor.GRAY).append("Configura o link do discord da guilda.");

        componentBuilder
                .append("\n/guilda menu", ComponentBuilder.FormatRetention.FORMATTING)
                .color(ChatColor.YELLOW)
                .event(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/guilda menu"))
                .event(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("Clique para colocar o comando no chat.").color(ChatColor.GRAY).create()))
                .append(" - ").color(ChatColor.GRAY).append("Abre o menu da guilda.");

        componentBuilder.append("\n‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒‒\n ", ComponentBuilder.FormatRetention.FORMATTING).color(ChatColor.AQUA);

        player.spigot().sendMessage(componentBuilder.create());

    }

}
