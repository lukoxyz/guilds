package com.github.lukoxyz.guilds.redis.runnable;

import com.github.lukoxyz.guilds.GuildsConstants;
import com.github.lukoxyz.guilds.GuildsPlugin;
import com.github.lukoxyz.guilds.redis.Redis;
import com.google.common.collect.Sets;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import redis.clients.jedis.Jedis;

import java.util.Collections;
import java.util.Set;
import java.util.logging.Level;

@RequiredArgsConstructor(staticName = "of")
public class RedisRunnable implements Runnable {

    private final Redis redis;
    private String[] channels = new String[] { GuildsConstants.REDIS_CHANNEL };

    @Override
    public void run() {

        try (Jedis jedis = redis.getJedisPool().getResource()) {

            try { jedis.subscribe(redis, channels); }

            catch (Exception exception) {

                GuildsPlugin.getInstance().getLogger().log(Level.WARNING, "Redis error, attempting to recover...", exception);

                try { redis.unsubscribe(); }

                catch (Exception internalException) { internalException.printStackTrace(); }

                Bukkit.getScheduler().runTaskAsynchronously(GuildsPlugin.getInstance(), this);

            }

        }

    }

    public void addChannel(String... channel) {

        redis.subscribe(channel);

        Set<String> subscribedChannels = Sets.newHashSet(channel);

        Collections.addAll(subscribedChannels, channels);

        channels = subscribedChannels.toArray(new String[0]);

    }

    public void removeChannel(String... channel) {

        redis.unsubscribe(channel);

        Set<String> subscribedChannels = Sets.newHashSet(channel);

        for (String currentChannel : channel) { subscribedChannels.remove(currentChannel); }

        channels = subscribedChannels.toArray(new String[0]);

    }

}
