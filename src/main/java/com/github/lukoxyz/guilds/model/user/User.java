package com.github.lukoxyz.guilds.model.user;

import com.github.lukoxyz.guilds.GuildsConstants;
import com.github.lukoxyz.guilds.GuildsPlugin;
import com.github.lukoxyz.guilds.misc.ItemBuilder;
import com.github.lukoxyz.guilds.model.guild.Guild;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.bukkit.Material;

import java.text.SimpleDateFormat;

@RequiredArgsConstructor(staticName = "of")

@Getter
@Setter

@ToString

public class User {

    private final String name;

    private String guildColorlessTag = null;
    private int roleId = 0;

    private long lastLoginMillis = 0L;
    private boolean online = false;

    private boolean viewingGuildChannel = true;

    public Guild getGuild() { return GuildsPlugin.getInstance().getGuildCache().get(guildColorlessTag); }

    public boolean hasGuild() { return getGuild() != null; }

    public Guild.Role getRole() {

        Guild guild = getGuild();

        if (guild == null) return GuildsConstants.NONE_ROLE;

        Guild.Role role = guild.getRoleList().stream().filter(guildRole -> guildRole.getId() == roleId).findFirst().orElse(null);

        if (role != null) return role;

        return GuildsConstants.MEMBER_ROLE;

    }

    public ItemBuilder getItem() {

        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd/MM/yyyy @@ HH:mm");
        String onlineString = online ? "§aSim" : "§cNão";

        return new ItemBuilder(Material.SKULL_ITEM).hideAttributes().data(3).texture(name)
                .name("§7" + name)
                .lore(
                        "§fCargo atual: §7" + getRole().getName(),
                        "",
                        "§fOnline: " + onlineString,
                        String.format("§fÚltimo login: §7%s", simpleDateFormat.format(lastLoginMillis).replace("@@", "às")));

    }

    public String toJson() { return GuildsPlugin.getInstance().getGson().toJson(this, User.class); }

}
