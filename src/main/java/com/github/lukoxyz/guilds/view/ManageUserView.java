package com.github.lukoxyz.guilds.view;

import com.github.lukoxyz.guilds.GuildsPlugin;
import com.github.lukoxyz.guilds.misc.ItemBuilder;
import com.github.lukoxyz.guilds.model.user.User;
import com.google.common.collect.ImmutableMap;
import me.saiintbrisson.minecraft.View;
import me.saiintbrisson.minecraft.ViewContext;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ManageUserView extends View {

    private final GuildsPlugin plugin;

    public ManageUserView(GuildsPlugin plugin) {

        super(6, "Configurar Membro");

        this.plugin = plugin;

        setCancelOnClick(true);

    }

    @Override
    protected void onRender(@NotNull ViewContext context) {

        Player player = context.getPlayer();
        String targetName = context.get("target");

        User targetUser = plugin.getUserCache().get(targetName);

        if (targetUser == null || !targetUser.hasGuild()) {

            Bukkit.getScheduler().runTask(plugin, player::closeInventory);
            player.sendMessage("§cOcorreu um erro interno, tente novamente mais tarde!");

            return;

        }

        context.slot(13, targetUser.getItem().make());

        for (int index = 18; index < 27 ; index++)
            context.slot(index, new ItemStack(Material.STAINED_GLASS_PANE, 1, (short) 7));

        context.slot(38, new ItemBuilder(Material.SULPHUR).name("§eRebaixar")
                .lore(String.format("§7Rebaixar %s de cargo?", targetName)).make()).setClickHandler(clickContext -> {

            if (!targetUser.hasGuild()) {

                clickContext.close();
                player.sendMessage("§cOcorreu um erro interno, tente novamente mais tarde!");

                return;

            }

            player.chat(String.format("/guilda rebaixar %s", targetUser.getName()));

        });

        context.slot(40, new ItemBuilder(Material.BARRIER).name("§cExpulsar")
                .lore(String.format("§7Expulsar %s da guilda?", targetName)).make()).setClickHandler(clickContext -> {

            if (!targetUser.hasGuild()) {

                clickContext.close();
                player.sendMessage("§cOcorreu um erro interno, tente novamente mais tarde!");

                return;

            }

            clickContext.close();
            player.chat(String.format("/guilda expulsar %s", targetUser.getName()));

        });

        context.slot(42, new ItemBuilder(Material.REDSTONE).name("§aPromover")
                .lore(String.format("§7Promover %s de cargo?", targetName)).make()).setClickHandler(clickContext -> {

            if (!targetUser.hasGuild()) {

                clickContext.close();
                player.sendMessage("§cOcorreu um erro interno, tente novamente mais tarde!");

                return;

            }

            player.chat(String.format("/guilda promover %s", targetUser.getName()));

        });

        context.slot(49, new ItemBuilder(Material.ARROW).name("§aVoltar").make())
                .setClickHandler(click -> click.open(MembersView.class, ImmutableMap.of("guild", targetUser.getGuild())));

    }

}
