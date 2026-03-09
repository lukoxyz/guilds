package com.github.lukoxyz.guilds.enums;

import com.google.common.collect.Lists;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;

import java.util.List;

@Getter @RequiredArgsConstructor
public enum PermissionType {

    PROMOTE(Material.REDSTONE, "§aPromover Membros", Lists.newArrayList("§7Permite que este cargo promova membros.")),
    DEMOTE(Material.SULPHUR, "§aRebaixar Membros", Lists.newArrayList("§7Permite que este cargo rebaixe membros.")),
    KICK(Material.BARRIER, "§aExpuulsar Membros", Lists.newArrayList("§7Permite que este cargo expulse membros.")),
    INVITE(Material.DIAMOND, "§aConvidar Membros", Lists.newArrayList("§7Permite que este cargo convide membros.")),

    UPDATE_TAG(Material.NAME_TAG, "§aAtualizar Tag", Lists.newArrayList("§7Permite que este cargo atualize a tag da guilda.")),
    UPDATE_DISCORD(Material.WATCH, "§aAtualizar Discord", Lists.newArrayList("§7Permite que este cargo atualize o discord da guilda.")),

    CREATE_ROLES(Material.WORKBENCH, "§aCriar Cargos", Lists.newArrayList("§7Permite que este cargo crie outros cargos na guilda."));

    private final Material material;

    private final String name;
    private final List<String> lore;

}