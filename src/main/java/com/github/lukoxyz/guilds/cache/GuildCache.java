package com.github.lukoxyz.guilds.cache;

import com.github.lukoxyz.guilds.GuildsConstants;
import com.github.lukoxyz.guilds.model.guild.Guild;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import org.bukkit.ChatColor;

import java.util.Map;
import java.util.Set;

public class GuildCache {

    private final Map<String, Guild> cache = Maps.newHashMap();

    public void add(Guild guild) { cache.put(guild.getColorlessTag(), guild); }

    public void remove(String colorlessTag) { cache.remove(colorlessTag); }

    public Guild get(String guild) {

        if (guild == null) return null;

        String fixedGuild = GuildsConstants.FORCE_UPPERCASE_TAG ?
                ChatColor.stripColor(guild.toUpperCase()) : ChatColor.stripColor(guild);

        Guild currentGuild = cache.get(guild);

        if (currentGuild == null) {

            currentGuild = cache.values().stream()
                    .filter(cachedGuild -> cachedGuild.getName().equalsIgnoreCase(fixedGuild)).findFirst().orElse(null);

        }

        return currentGuild;

    }

    public Set<Guild> values() { return Sets.newHashSet(cache.values()); }

}
