package com.github.lukoxyz.guilds.misc;

import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import net.minecraft.server.v1_8_R3.NBTTagCompound;
import net.minecraft.server.v1_8_R3.NBTTagList;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

public class ItemBuilder {

    private ItemStack itemStack;

    public ItemBuilder(Material material) { itemStack = new ItemStack(material); }

    public ItemBuilder(ItemStack itemStack) { this.itemStack = itemStack; }

    public ItemBuilder type(Material material) {

        itemStack.setType(material);
        return this;

    }

    public ItemBuilder amount(int amount) {

        itemStack.setAmount(amount);
        return this;

    }

    public ItemBuilder data(int data) {

        itemStack.setDurability((short) data);
        return this;

    }

    public ItemBuilder name(String name) {

        ItemMeta itemMeta = itemStack.getItemMeta();

        itemMeta.setDisplayName(name);
        itemStack.setItemMeta(itemMeta);

        return this;

    }

    public ItemBuilder lore(String... lore) {

        ItemMeta itemMeta = itemStack.getItemMeta();

        itemMeta.setLore(Arrays.asList(lore));
        itemStack.setItemMeta(itemMeta);

        return this;

    }

    public ItemBuilder lore(List<String> lore) {

        ItemMeta itemMeta = itemStack.getItemMeta();

        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);

        return this;

    }

    public ItemBuilder addLore(String... lore) {

        ItemMeta itemMeta = itemStack.getItemMeta();
        List<String> oldLore = itemMeta.getLore();

        if (oldLore == null) oldLore = Lists.newArrayList();

        oldLore.addAll(Arrays.asList(lore));

        itemMeta.setLore(oldLore);
        itemStack.setItemMeta(itemMeta);

        return this;

    }

    public ItemBuilder enchant(Enchantment enchantment, int level, boolean aBoolean) {

        ItemMeta itemMeta = itemStack.getItemMeta();

        itemMeta.addEnchant(enchantment, level, aBoolean);
        itemStack.setItemMeta(itemMeta);

        return this;

    }

    public ItemBuilder texture(String texture) {

        SkullMeta skullMeta = (SkullMeta) itemStack.getItemMeta();

        if (texture.length() <= 16) skullMeta.setOwner(texture);

        else {

            GameProfile gameProfile = new GameProfile(UUID.randomUUID(), null);

            gameProfile.getProperties().put("textures", new Property("textures", texture));

            try {

                Field profileField = skullMeta.getClass().getDeclaredField("profile");

                profileField.setAccessible(true);
                profileField.set(skullMeta, gameProfile);

            }

            catch (Exception exception) { exception.printStackTrace(); }

        }

        itemStack.setItemMeta(skullMeta);

        return this;

    }

    public ItemBuilder hideAttributes() {

        ItemMeta itemMeta = itemStack.getItemMeta();

        itemMeta.addItemFlags(ItemFlag.values());
        itemStack.setItemMeta(itemMeta);

        return this;

    }

    public ItemBuilder consumerMeta(Consumer<ItemMeta> consumer) {

        consumer.accept(itemStack.getItemMeta());
        return this;

    }

    public ItemBuilder nbt(String key, Object object) {

        net.minecraft.server.v1_8_R3.ItemStack nmsItemStack = CraftItemStack.asNMSCopy(itemStack);
        NBTTagCompound nbtTagCompound = nmsItemStack.getTag();

        if (nbtTagCompound == null) nbtTagCompound = new NBTTagCompound();

        if (object instanceof String)
            nbtTagCompound.setString(key, (String) object);

        else if (object instanceof Byte)
            nbtTagCompound.setByte(key, (Byte) object);

        else if (object instanceof Short)
            nbtTagCompound.setShort(key, (Short) object);

        else if (object instanceof Long)
            nbtTagCompound.setLong(key, (Long) object);

        else if (object instanceof Float)
            nbtTagCompound.setFloat(key, (Float) object);

        else if (object instanceof Integer)
            nbtTagCompound.setInt(key, (Integer) object);

        else if (object instanceof Double)
            nbtTagCompound.setDouble(key, (Double) object);

        else if (object instanceof Boolean)
            nbtTagCompound.setBoolean(key, (Boolean) object);

        nmsItemStack.setTag(nbtTagCompound);

        itemStack = CraftItemStack.asBukkitCopy(nmsItemStack);
        return this;

    }

    public ItemBuilder glow() {

        net.minecraft.server.v1_8_R3.ItemStack nmsItemStack = CraftItemStack.asNMSCopy(itemStack);
        NBTTagCompound nbtTagCompound = nmsItemStack.getTag();

        if (nbtTagCompound == null) nbtTagCompound = new NBTTagCompound();

        nbtTagCompound.set("ench", new NBTTagList());
        nmsItemStack.setTag(nbtTagCompound);

        itemStack = CraftItemStack.asBukkitCopy(nmsItemStack);
        return this;

    }

    public ItemStack make() { return itemStack; }

}
