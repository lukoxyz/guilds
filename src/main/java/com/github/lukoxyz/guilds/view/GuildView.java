package com.github.lukoxyz.guilds.view;

import com.github.lukoxyz.guilds.GuildsConstants;
import com.github.lukoxyz.guilds.GuildsPlugin;
import com.github.lukoxyz.guilds.enums.PermissionType;
import com.github.lukoxyz.guilds.misc.ItemBuilder;
import com.github.lukoxyz.guilds.model.guild.Guild;
import com.github.lukoxyz.guilds.model.user.User;
import com.google.common.collect.ImmutableMap;
import me.saiintbrisson.minecraft.View;
import me.saiintbrisson.minecraft.ViewContext;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public class GuildView extends View {

    private final GuildsPlugin plugin;

    public GuildView(GuildsPlugin plugin) {

        super(6, "Menu da Guilda");

        this.plugin = plugin;
        setCancelOnClick(true);

    }

    @Override
    protected void onRender(@NotNull ViewContext context) {

        Player player = context.getPlayer();

        User user = plugin.getUserCache().get(player.getName());
        Guild guild = user.getGuild();

        for (int index = 9; index < 18 ; index++)
            context.slot(index, new ItemStack(Material.STAINED_GLASS_PANE, 1, (short) 1));

        context.slot(29, new ItemBuilder(Material.SKULL_ITEM).data(3)
                .texture("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvM2I5NDg0M2QzNDBhYmFkYmQ2NDAxZWY0ZWM3NGRjZWM0YjY2OTY2MTA2NWJkMWEwMWY5YTU5MDVhODkxOWM3MiJ9fX0=")
                .hideAttributes()
                .name("§aDiscord")
                .lore(
                        "§7Entre no discord da guilda e",
                        "§7interaja com outros membros.",
                        "",
                        "§e§lCLIQUE PARA VISUALIZAR!"
                ).make())
                .setClickHandler(clickContext -> {

                    clickContext.close();

                    ComponentBuilder componentBuilder = new ComponentBuilder(" \n");

                    if (guild.getDiscordLink() == null)
                        componentBuilder.append("Sua guilda não possui um discord configurado!").color(ChatColor.RED);

                    else componentBuilder
                            .append("O discord da guilda é:", ComponentBuilder.FormatRetention.FORMATTING).color(ChatColor.GREEN)
                            .append(" ", ComponentBuilder.FormatRetention.FORMATTING)
                            .append("§n")
                            .append(guild.getDiscordLink()).color(ChatColor.AQUA)
                            .event(new ClickEvent(ClickEvent.Action.OPEN_URL, guild.getDiscordLink()));

                    if (guild.getRolePermissions(user.getRole()).get(PermissionType.UPDATE_DISCORD))
                        componentBuilder
                                .append("\n \nPara alterar o link utilize:", ComponentBuilder.FormatRetention.FORMATTING).color(ChatColor.GRAY)
                                .append(" ", ComponentBuilder.FormatRetention.FORMATTING)
                                .append("/guilda discord (link do convite)").color(ChatColor.YELLOW)
                                .event(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/guilda discord "))
                                .event(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("Alterar link!").color(ChatColor.GRAY).create()))
                                .append(" ", ComponentBuilder.FormatRetention.FORMATTING)
                                .append("ou então").color(ChatColor.GRAY)
                                .append(" ", ComponentBuilder.FormatRetention.FORMATTING)
                                .append("/guilda discord reset").color(ChatColor.YELLOW)
                                .event(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/guilda discord reset"))
                                .event(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("Resetar link!").color(ChatColor.GRAY).create()))
                                .append(" ", ComponentBuilder.FormatRetention.FORMATTING)
                                .append("para o remove-ló.").color(ChatColor.GRAY);

                    player.spigot().sendMessage(componentBuilder.create());

                });

        User founderUser = guild.getFounder();

        context.slot(30, new ItemBuilder(Material.SKULL_ITEM).data(3).texture(player.getName())
                .hideAttributes()
                .name("§aPartcipantes da guilda")
                .lore(
                        "§7Visualize as estatíisticas de todos os",
                        "§7participantes da guilda individualmente.",
                        "",
                        " §f● Fundador: §7" + (founderUser == null ? "Ninguém" : founderUser.getName()),
                        "",
                        "§e§lCLIQUE PARA VISUALIZAR!"
                )
                .make())
                .setClickHandler(click -> click.open(MembersView.class, ImmutableMap.of("guild", guild)));

        ItemBuilder configurationItem = new ItemBuilder(Material.REDSTONE_COMPARATOR)
                .hideAttributes()
                .name("§aConfigurar Cargos")
                .lore(
                        "§7Configure as permissões ou",
                        "§7as prioridades dos cargos.",
                        "");

        if (guild.getRolePermissions(user.getRole()).values().stream().noneMatch(aBoolean -> aBoolean)) {

            configurationItem.addLore("§c§lSEM PERMISSÃO PARA GERENCIAR!");
            context.slot(32, configurationItem.make());

        }

        else {

            configurationItem.addLore("§e§lCLIQUE PARA GERENCIAR!");

            context.slot(32, configurationItem.make())
                    .setClickHandler(click -> click.open(ManageRolesView.class, ImmutableMap.of("guild", guild)));

        }

        String channelContext = user.isViewingGuildChannel() ? "desativar" : "ativar";

        context.slot(33, new ItemBuilder(user.isViewingGuildChannel() ? Material.REDSTONE_TORCH_ON : Material.LEVER)
                        .hideAttributes()
                        .name("§aCanal da guilda")
                        .lore(
                                String.format("§7Clique para %s o canal da guilda.", channelContext),
                                "§8§nEste é um sistema indivídual e afeta apenas você!",
                                "",
                                "§e§lCLIQUE PARA GERENCIAR!"
                        )
                        .make())
                .setClickHandler(clickContext -> {

                    boolean isViewingChannel = user.isViewingGuildChannel();

                    user.setViewingGuildChannel(!isViewingChannel);

                    if (!isViewingChannel)
                        player.sendMessage("§aVocê ativou o canal da guilda!");

                    else player.sendMessage("§cVocê desativou o canal da guilda!");

                    context.close();

                });

        if (user.getRoleId() == GuildsConstants.FOUNDER_ROLE.getId()) {

            context.slot(40, new ItemBuilder(Material.BARRIER)
                            .hideAttributes()
                            .name("§aDesfazer guilda")
                            .lore("§7Clique para desfazer a guilda.")
                            .make())
                    .setClickHandler(clickContext -> {

                        player.chat("/guilda desfazer");
                        context.close();

                    });

        }

        else {

            context.slot(40, new ItemBuilder(Material.BARRIER)
                            .hideAttributes()
                            .name("§aSair da guilda")
                            .lore("§7Clique para sair da guilda.")
                            .make())
                    .setClickHandler(clickContext -> {

                        player.chat("/guilda sair");
                        context.close();

                    });

        }

    }

}
