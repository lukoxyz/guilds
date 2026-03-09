package com.github.lukoxyz.guilds.placeholder;

import com.github.lukoxyz.guilds.GuildsPlugin;
import com.github.lukoxyz.guilds.model.guild.Guild;
import com.github.lukoxyz.guilds.model.user.User;
import lombok.RequiredArgsConstructor;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor(staticName = "of")
public final class PlaceholderHook extends PlaceholderExpansion {

    private final GuildsPlugin plugin;

    @Override
    public @NotNull String getIdentifier() { return "guilds"; }

    @Override
    public @NotNull String getAuthor() { return ""; }

    @Override
    public @NotNull String getVersion() { return plugin.getDescription().getVersion(); }

    @Override
    public String onPlaceholderRequest(Player player, @NotNull String params) {

        User user = plugin.getUserCache().get(player.getName());
        Guild guild = user.getGuild();

        switch (params) {

            case "role_name": return user.getRole().getName();

            case "guild_tag": {

                if (guild == null) return "null";

                return guild.getTag();

            }

            case "guild_colorless_tag": {

                if (guild == null) return "null";

                return guild.getColorlessTag();

            }

            case "guild_name": {

                if (guild == null) return "null";

                return guild.getName();

            }

            case "guild_total_members": {

                if (guild == null) return "null";

                return String.valueOf(guild.getMembers().size());

            }

            case "guild_online_members": {

                if (guild == null) return "null";

                return String.valueOf(guild.getMemberList().stream().filter(User::isOnline).count());

            }

        }

        return "null";

    }

}
