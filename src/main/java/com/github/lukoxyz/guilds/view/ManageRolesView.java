package com.github.lukoxyz.guilds.view;

import com.github.lukoxyz.guilds.GuildsConstants;
import com.github.lukoxyz.guilds.GuildsPlugin;
import com.github.lukoxyz.guilds.enums.PermissionType;
import com.github.lukoxyz.guilds.misc.ItemBuilder;
import com.github.lukoxyz.guilds.model.guild.Guild;
import com.github.lukoxyz.guilds.model.user.User;
import com.github.lukoxyz.guilds.redis.packet.impl.GuildUpdatePacket;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import me.saiintbrisson.minecraft.PaginatedView;
import me.saiintbrisson.minecraft.PaginatedViewSlotContext;
import me.saiintbrisson.minecraft.ViewContext;
import me.saiintbrisson.minecraft.ViewItem;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ManageRolesView extends PaginatedView<Guild.Role> implements Listener {

    private final GuildsPlugin plugin;

    public ManageRolesView(GuildsPlugin plugin) {

        super(6, "Configurar Cargos");

        this.plugin = plugin;


        setCancelOnClick(true);

        setSource(context -> {

            List<Guild.Role> roleList = ((Guild) context.get("guild")).getRoleList();

            roleList.removeIf(role -> role.getId() == GuildsConstants.FOUNDER_ROLE.getId());

            return roleList;

        });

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

        Bukkit.getPluginManager().registerEvents(this, plugin);

    }

    @Override
    protected void onRender(@NotNull ViewContext context) {

        context.slot(40, new ItemBuilder(Material.REDSTONE_COMPARATOR)
                .name("§aCriar cargo").lore("§7Clique para iniciar o processo", "§7de criação de um novo cargo.").make())
                .setClickHandler(clickContext -> {

                    Player player = context.getPlayer();
                    User user = plugin.getUserCache().get(player.getName());

                    if (user == null || !user.hasGuild()) {

                        context.close();
                        player.sendMessage("§cOcorreu um erro interno, tente novamente mais tarde!");

                        return;

                    }

                    if (!user.getGuild().getRolePermissions(user.getRole()).get(PermissionType.CREATE_ROLES)) {

                        player.sendMessage(GuildsConstants.INSUFFICIENT_ROLE);
                        return;

                    }

                    player.sendMessage(" \n§aDigite o nome do cargo que deseja criar!\n§7Utilize §ccancelar§7 para cancelar a ação.\n ");
                    player.setMetadata(GuildsConstants.CREATING_ROLE_DATA, new FixedMetadataValue(plugin, new byte[] {}));

                    context.close();

                });

        context.slot(49, new ItemBuilder(Material.ARROW).name("§aVoltar").make())
                .setClickHandler(click -> click.open(GuildView.class));

    }

    @Override
    protected void onItemRender(@NotNull PaginatedViewSlotContext<Guild.Role> context, @NotNull ViewItem viewItem, Guild.@NotNull Role role) {

        Player player = context.getPlayer();
        User playerUser = plugin.getUserCache().get(player.getName());

        if (playerUser == null || !playerUser.hasGuild()) {

            viewItem.withItem(role.getItemBuilder().addLore("", "§c§lSEM PERMISSÃO PARA CONFIGURAR!").make());
            return;

        }

        Guild guild = playerUser.getGuild();
        int indexOf = guild.getRoleList().indexOf(playerUser.getRole());

        if (indexOf <= guild.getRoleList().indexOf(role)) {

            viewItem.withItem(role.getItemBuilder().addLore("", "§c§lSEM PERMISSÃO PARA CONFIGURAR!").make());
            return;

        }

        viewItem.withItem(role.getItemBuilder().hideAttributes().enchant(Enchantment.ARROW_DAMAGE, 0, true)
                        .addLore("", "§e§lCLIQUE PARA CONFIGURAR!").make())
                .setClickHandler(clickContext -> {

                    if (!playerUser.hasGuild()) {

                        context.close();
                        player.sendMessage("§cOcorreu um erro interno, tente novamente mais tarde!");

                        return;

                    }

                    clickContext.open(ManageRoleView.class, ImmutableMap.of("role", role));

                });

    }

    @EventHandler(priority = EventPriority.LOWEST)
    void on(AsyncPlayerChatEvent event) {

        Player player = event.getPlayer();

        if (!player.hasMetadata(GuildsConstants.CREATING_ROLE_DATA)) return;

        event.setCancelled(true);
        player.removeMetadata(GuildsConstants.CREATING_ROLE_DATA, plugin);

        User user = plugin.getUserCache().get(player.getName());

        if (!user.hasGuild()) {

            player.sendMessage("§cOcorreu um erro interno, tente novamente mais tarde!");
            return;

        }

        Guild guild = user.getGuild();

        plugin.getViewFrame().open(ManageRolesView.class, player, ImmutableMap.of("guild", guild));

        if (event.getMessage().equalsIgnoreCase("cancelar")) {

            player.sendMessage("§cAção cancelada!");
            return;

        }

        List<Guild.Role> roles = guild.getRoleList();

        roles.removeIf(guildRole -> guildRole.getId() == GuildsConstants.FOUNDER_ROLE.getId());

        if (roles.stream().anyMatch(guildRole -> guildRole.getName().equals(event.getMessage()))) {

            player.sendMessage("§cJá existe outra cargo com este nome.");
            return;

        }

        Guild.Role newRole = Guild.Role.of(1, event.getMessage());

        while (roles.stream().anyMatch(guildRole -> guildRole.getId() == newRole.getId()))
            newRole.setId(newRole.getId() + 1);

        if (newRole.getId() == Integer.MAX_VALUE) {

            player.sendMessage("§cExistem muitos cargos com prioridades elevadas, abaixe um pouco suas prioridades e tente novamente.");
            return;

        }

        guild.getRoles().put(newRole, Maps.newHashMap());

        for (PermissionType permissionType : PermissionType.values())
            guild.getRolePermissions(newRole).put(permissionType, false);

        player.sendMessage(String.format("§aO cargo %s foi criado!", event.getMessage()));

        new GuildUpdatePacket(guild).write(plugin.getRedis());
        plugin.getWorkStealingPool().execute(() -> plugin.getStorage().insertGuild(guild));

    }

}
