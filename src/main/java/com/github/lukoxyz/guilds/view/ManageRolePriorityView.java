package com.github.lukoxyz.guilds.view;

import com.github.lukoxyz.guilds.GuildsConstants;
import com.github.lukoxyz.guilds.GuildsPlugin;
import com.github.lukoxyz.guilds.misc.ItemBuilder;
import com.github.lukoxyz.guilds.misc.NumberUtil;
import com.github.lukoxyz.guilds.model.guild.Guild;
import com.github.lukoxyz.guilds.model.user.User;
import com.github.lukoxyz.guilds.redis.packet.impl.GuildUpdatePacket;
import com.github.lukoxyz.guilds.redis.packet.impl.UserUpdatePacket;
import com.google.common.collect.ImmutableMap;
import me.saiintbrisson.minecraft.View;
import me.saiintbrisson.minecraft.ViewContext;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ManageRolePriorityView extends View {

    private final GuildsPlugin plugin;

    public ManageRolePriorityView(GuildsPlugin plugin) {

        super(6, "Configurar Cargo");

        this.plugin = plugin;

        setCancelOnClick(true);

    }

    @Override
    protected void onRender(@NotNull ViewContext context) {

        Player player = context.getPlayer();

        User user = plugin.getUserCache().get(player.getName());

        if (user == null || !user.hasGuild()) {

            Bukkit.getScheduler().runTask(plugin, player::closeInventory);
            player.sendMessage("§cOcorreu um erro interno, tente novamente mais tarde!");

            return;

        }

        Guild.Role role = context.get("role");

        context.slot(13, role.getItemBuilder().make());

        for (int index = 18; index < 27 ; index++)
            context.slot(index, new ItemStack(Material.STAINED_GLASS_PANE, 1, (short) 7));

        context.slot(38, new ItemBuilder(Material.SULPHUR).name("§eAbaixar Prioridade")
                .lore("§7Abaixar prioridade do cargo?").make()).setClickHandler(clickContext -> {

            if (!user.hasGuild()) {

                clickContext.close();
                player.sendMessage("§cOcorreu um erro interno, tente novamente mais tarde!");

                return;

            }

            Guild guild = user.getGuild();

            if (guild.getRoleList().stream().anyMatch(guildRole -> guildRole.getId() == role.getId() - 1)) {

                player.sendMessage("§cJá existe um cargo com esta prioridade.");
                return;

            }

            if (role.getId() <= 0) {

                player.sendMessage("§cEste cargo já tem a prioridade mínima.");
                return;

            }

            guild.getMemberList().stream().filter(guildUser -> guildUser.getRoleId() == role.getId()).forEach(guildUser -> {

                guildUser.setRoleId(role.getId() - 1);

                plugin.getWorkStealingPool().execute(() -> plugin.getStorage().insertUser(guildUser));
                new UserUpdatePacket(guildUser).write(plugin.getRedis());

            });

            role.setId(role.getId() - 1);
            player.sendMessage(String.format("§aA prioridade do cargo %s foi diminuida para %s.", role.getName(), NumberUtil.numberFormat(role.getId())));

            context.update();

        });

        if (role.getId() > 0) {

            context.slot(40, new ItemBuilder(Material.BARRIER).name("§cApagar Cargo")
                    .lore("§7Excluir o cargo?").make()).setClickHandler(clickContext -> {

                if (!user.hasGuild()) {

                    clickContext.close();
                    player.sendMessage("§cOcorreu um erro interno, tente novamente mais tarde!");

                    return;

                }

                Guild guild = user.getGuild();

                guild.getMemberList().stream().filter(guildUser -> guildUser.getRoleId() == role.getId()).forEach(guildUser -> {

                    guildUser.setRoleId(GuildsConstants.MEMBER_ROLE.getId());

                    plugin.getWorkStealingPool().execute(() -> plugin.getStorage().insertUser(guildUser));
                    new UserUpdatePacket(guildUser).write(plugin.getRedis());

                });

                guild.getRoles().remove(role);
                clickContext.open(ManageRolesView.class, ImmutableMap.of("guild", guild));

            });

        }

        else context.slot(40, new ItemStack(Material.AIR));

        context.slot(42, new ItemBuilder(Material.REDSTONE).name("§eAumentar Prioridade")
                .lore("§7Aumentar prioridade do cargo?").make()).setClickHandler(clickContext -> {

            if (!user.hasGuild()) {

                clickContext.close();
                player.sendMessage("§cOcorreu um erro interno, tente novamente mais tarde!");

                return;

            }

            Guild guild = user.getGuild();

            if (guild.getRoleList().stream().anyMatch(guildRole -> guildRole.getId() == role.getId() + 1)) {

                player.sendMessage("§cJá existe um cargo com esta prioridade.");
                return;

            }

            guild.getMemberList().stream().filter(guildUser -> guildUser.getRoleId() == role.getId()).forEach(guildUser -> {

                guildUser.setRoleId(role.getId() + 1);

                plugin.getWorkStealingPool().execute(() -> plugin.getStorage().insertUser(guildUser));
                new UserUpdatePacket(guildUser).write(plugin.getRedis());

            });

            role.setId(role.getId() + 1);
            player.sendMessage(String.format("§aA prioridade do cargo %s foi aumentada para %s.", role.getName(), NumberUtil.numberFormat(role.getId())));

            context.update();

        });

        context.slot(49, new ItemBuilder(Material.ARROW).name("§aVoltar").make())
                .setClickHandler(click -> click.open(ManageRoleView.class, ImmutableMap.of("role", role)));

    }

    @Override
    protected void onUpdate(@NotNull ViewContext context) { onRender(context); }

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
