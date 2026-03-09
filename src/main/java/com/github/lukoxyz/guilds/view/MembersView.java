package com.github.lukoxyz.guilds.view;

import com.github.lukoxyz.guilds.GuildsPlugin;
import com.github.lukoxyz.guilds.enums.PermissionType;
import com.github.lukoxyz.guilds.misc.ItemBuilder;
import com.github.lukoxyz.guilds.model.guild.Guild;
import com.github.lukoxyz.guilds.model.user.User;
import com.google.common.collect.ImmutableMap;
import me.saiintbrisson.minecraft.PaginatedView;
import me.saiintbrisson.minecraft.PaginatedViewSlotContext;
import me.saiintbrisson.minecraft.ViewContext;
import me.saiintbrisson.minecraft.ViewItem;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class MembersView extends PaginatedView<User> {

    private final GuildsPlugin plugin;

    public MembersView(GuildsPlugin plugin) {

        super(6, "Membros da Guilda");

        this.plugin = plugin;

        setCancelOnClick(true);
        setSource(context -> ((Guild) context.get("guild")).getMemberList());

        setLayout(
                "XXXXXXXXX",
                "XXOOOOOXX",
                "XXOOOOOXX",
                "XXOOOOOXX",
                "XXOOOOOXX",
                "<XXXXXXX>"
        );

        setNextPageItem((context, item) -> {

            if (!context.hasNextPage()) return;

            item.setItem(new ItemBuilder(Material.ARROW).name("§aPróxima página").make());

        });

        setPreviousPageItem((context, item) -> {

            if (!context.hasPreviousPage()) return;

            item.setItem(new ItemBuilder(Material.ARROW).name("§aVoltar página").make());

        });

    }

    @Override
    protected void onRender(@NotNull ViewContext context) {

        context.slot(49, new ItemBuilder(Material.ARROW).name("§aVoltar").make())
                .setClickHandler(click -> click.open(GuildView.class));

    }

    @Override
    protected void onItemRender(@NotNull PaginatedViewSlotContext<User> context, @NotNull ViewItem viewItem, @NotNull User user) {

        Player player = context.getPlayer();
        User playerUser = plugin.getUserCache().get(player.getName());

        if (playerUser == null) {

            viewItem.withItem(user.getItem().addLore("", "§c§lSEM PERMISSÃO PARA GERENCIAR!").make());
            return;

        }

        Guild guild = playerUser.getGuild();

        if (guild == null || playerUser.getRoleId() <= user.getRoleId()
                || !guild.getRolePermissions(playerUser.getRole()).get(PermissionType.PROMOTE)
                || !guild.getRolePermissions(playerUser.getRole()).get(PermissionType.DEMOTE)
                || !guild.getRolePermissions(playerUser.getRole()).get(PermissionType.KICK)) {

            viewItem.withItem(user.getItem().addLore("", "§c§lSEM PERMISSÃO PARA GERENCIAR!").make());
            return;

        }

        viewItem.withItem(user.getItem().addLore("", "§e§lCLIQUE PARA GERENCIAR!").make())
                .setClickHandler(clickContext -> clickContext.open(ManageUserView.class, ImmutableMap.of("target", user.getName())));

    }

}
