package com.github.lukoxyz.guilds.placeholder.registry;

import com.github.lukoxyz.guilds.GuildsPlugin;
import com.github.lukoxyz.guilds.placeholder.PlaceholderHook;
import org.bukkit.Bukkit;

public class PlaceholderRegistry {

    public PlaceholderRegistry(GuildsPlugin plugin) {

        if (!Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) return;

        PlaceholderHook.of(plugin).register();

    }

}
