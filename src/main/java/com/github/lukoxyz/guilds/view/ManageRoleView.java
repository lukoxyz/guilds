package com.github.lukoxyz.guilds.view;

import com.github.lukoxyz.guilds.GuildsPlugin;
import com.github.lukoxyz.guilds.enums.PermissionType;
import com.github.lukoxyz.guilds.misc.ItemBuilder;
import com.github.lukoxyz.guilds.model.guild.Guild;
import com.github.lukoxyz.guilds.model.user.User;
import com.github.lukoxyz.guilds.redis.packet.impl.GuildUpdatePacket;
import com.google.common.collect.ImmutableMap;
import me.saiintbrisson.minecraft.PaginatedView;
import me.saiintbrisson.minecraft.PaginatedViewSlotContext;
import me.saiintbrisson.minecraft.ViewContext;
import me.saiintbrisson.minecraft.ViewItem;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.stream.Collectors;

public class ManageRoleView extends PaginatedView<PermissionType> {

    private final GuildsPlugin plugin;

    public ManageRoleView(GuildsPlugin plugin) {

        super(6, "Configurar Cargo");

        this.plugin = plugin;


        setCancelOnClick(true);

        setSource(context -> Arrays.stream(PermissionType.values()).collect(Collectors.toList()));

        setLayout(
                "XXXXXXXXX",
                "XXOOOOOXX",
                "XXOOOOOXX",
                "XXOOOOOXX",
                "XXXXXXXXX",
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

        Player player = context.getPlayer();
        Guild guild = plugin.getUserCache().get(player.getName()).getGuild();

        if (guild == null) return;

        Guild.Role role = context.get("role");

        if (role.getId() != 0) {

            context.slot(40, new ItemBuilder(Material.CHEST).name("§aAlterar Prioridade")
                            .lore("§7Clique para alterar a prioridade do cargo.").make())
                    .setClickHandler(click -> click.open(ManageRolePriorityView.class, ImmutableMap.of("role", role)));

        }

        context.slot(49, new ItemBuilder(Material.ARROW).name("§aVoltar").make())
                .setClickHandler(click -> click.open(ManageRolesView.class, ImmutableMap.of("guild", guild)));

    }

    @Override
    protected void onItemRender(@NotNull PaginatedViewSlotContext<PermissionType> context, @NotNull ViewItem viewItem, @NotNull PermissionType permissionType) {


        Player player = context.getPlayer();
        User user = plugin.getUserCache().get(player.getName());

        if (user == null || !user.hasGuild()) {

            context.close();
            player.sendMessage("§cOcorreu um erro interno, tente novamente mais tarde!");

            return;

        }

        Guild guild = user.getGuild();
        Guild.Role role = context.get("role");

        boolean isTrue = guild.getRolePermissions(role).get(permissionType);
        String statusString = isTrue ? "§aAtivado" : "§cDesativado";

        viewItem.withItem(new ItemBuilder(permissionType.getMaterial()).hideAttributes()
                .name(permissionType.getName()).lore(permissionType.getLore()).addLore("", "§fStatus: " + statusString).make())
                .setClickHandler(clickContext -> {

                    if (!user.hasGuild()) {

                        context.close();
                        player.sendMessage("§cOcorreu um erro interno, tente novamente mais tarde!");

                        return;

                    }

                    guild.getRolePermissions(role).put(permissionType, !isTrue);
                    context.update();

                });

    }

    @Override
    protected void onClose(@NotNull ViewContext context) {

        Player player = context.getPlayer();
        User user = plugin.getUserCache().get(player.getName());

        if (user == null || !user.hasGuild()) return;

        Guild guild = user.getGuild();

        new GuildUpdatePacket(guild).write(plugin.getRedis());
        plugin.getWorkStealingPool().execute(() -> plugin.getStorage().insertGuild(guild));

    }

}
