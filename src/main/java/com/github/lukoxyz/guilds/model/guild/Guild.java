package com.github.lukoxyz.guilds.model.guild;

import com.github.lukoxyz.guilds.GuildsConstants;
import com.github.lukoxyz.guilds.GuildsPlugin;
import com.github.lukoxyz.guilds.enums.PermissionType;
import com.github.lukoxyz.guilds.misc.ItemBuilder;
import com.github.lukoxyz.guilds.misc.NumberUtil;
import com.github.lukoxyz.guilds.model.user.User;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.bukkit.Material;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@AllArgsConstructor(staticName = "of")

@Getter
@Setter

@ToString

public class Guild {

    private String tag, colorlessTag, name, description, discordLink;

    private final Map<Role, Map<PermissionType, Boolean>> roles = Maps.newHashMap();

    private final List<String> members = Lists.newLinkedList();
    private final Map<String, Long> invites = Maps.newConcurrentMap();

    public List<Role> getRoleList() { return roles.keySet().stream().sorted(Comparator.comparingInt(Role::getId)).collect(Collectors.toList()); }

    public Map<PermissionType, Boolean> getRolePermissions(Role role) { return roles.get(role); }

    public User getFounder() {

        return members.stream().map(GuildsPlugin.getInstance().getUserCache()::get)
                .filter(Objects::nonNull).filter(user -> user.getRoleId() == GuildsConstants.FOUNDER_ROLE.getId()).findFirst().orElse(null);

    }

    public List<User> getMemberList() {

        return members.stream().map(GuildsPlugin.getInstance().getUserCache()::get)
                .filter(Objects::nonNull).collect(Collectors.toList());

    }

    public void changeRole(User user, int newRoleId) {

        int oldRoleId = user.getRoleId();

        if (oldRoleId == newRoleId
                || getRoleList().stream().noneMatch(role -> role.getId() == newRoleId)) return;

        user.setRoleId(newRoleId);

    }

    public String toJson() { return GuildsPlugin.getInstance().getGson().toJson(this, Guild.class); }

    @AllArgsConstructor(staticName = "of")

    @Getter
    @Setter

    @ToString

    public static class Role {

        private int id;
        private String name;

        public String getPriority() {

            if (id <= 0) return "Mínima";

            if (id == Integer.MAX_VALUE) return "Máxima";

            return NumberUtil.numberFormat(id);

        }

        public ItemBuilder getItemBuilder() {

            return new ItemBuilder(Material.PAPER)
                    .name("§a" + name).hideAttributes().lore("§fPrioridade atual: §7" + getPriority());

        }

    }

}
