package com.github.lukoxyz.guilds.listener;

import com.github.lukoxyz.guilds.GuildsPlugin;
import com.github.lukoxyz.guilds.model.user.User;
import com.github.lukoxyz.guilds.redis.packet.impl.UserUpdatePacket;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class ConnectionListener implements Listener {

    private final GuildsPlugin plugin;

    public ConnectionListener(GuildsPlugin plugin) { this.plugin = plugin; }

    @EventHandler
    void on(PlayerJoinEvent event) {

        Player player = event.getPlayer();

        plugin.getWorkStealingPool().execute(() -> {

            User user = plugin.getUserCache().get(player.getName());

            if (user == null) {

                User storedUser = plugin.getStorage().selectUser(player.getName());

                if (storedUser != null) user = storedUser;

                else user = User.of(player.getName());

                plugin.getUserCache().add(user);
                new UserUpdatePacket(user).write(plugin.getRedis());

            }

            if (user.isOnline()) return;

            user.setLastLoginMillis(System.currentTimeMillis());
            user.setOnline(true);

            plugin.getStorage().insertUser(user);
            new UserUpdatePacket(user).write(plugin.getRedis());

        });

    }

    @EventHandler
    void on(PlayerQuitEvent event) {

        Player player = event.getPlayer();
        User user = plugin.getUserCache().get(player.getName());

        if (user == null) return;

        user.setOnline(false);

        plugin.getWorkStealingPool().execute(() -> plugin.getStorage().insertUser(user));
        new UserUpdatePacket(user).write(plugin.getRedis());

    }

}
