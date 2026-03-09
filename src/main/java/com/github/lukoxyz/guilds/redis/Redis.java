
package com.github.lukoxyz.guilds.redis;

import com.github.lukoxyz.guilds.GuildsConstants;
import com.github.lukoxyz.guilds.GuildsPlugin;
import com.github.lukoxyz.guilds.redis.packet.RedisPacket;
import com.github.lukoxyz.guilds.redis.runnable.RedisRunnable;
import lombok.Getter;
import org.bukkit.configuration.ConfigurationSection;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;
import redis.clients.jedis.JedisPubSub;

import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.function.Consumer;

@Getter
public class Redis extends JedisPubSub {

    private final GuildsPlugin plugin;

    private JedisPool jedisPool;

    private final String[] hostAddress;
    private final String password;
    
    public Redis(GuildsPlugin plugin) {

        this.plugin = plugin;

        ConfigurationSection configurationSection = plugin.getConfig().getConfigurationSection("redis");

        hostAddress = configurationSection.getString("host").split(":");
        password = configurationSection.getString("password");

        openConnection();

    }

    public void openConnection() {

        if (jedisPool != null && !jedisPool.isClosed()) return;

        JedisPoolConfig jedisPoolConfig = new JedisPoolConfig();

        jedisPoolConfig.setTestOnBorrow(true);
        jedisPoolConfig.setTestOnReturn(true);
        jedisPoolConfig.setTestWhileIdle(true);

        jedisPoolConfig.setMinEvictableIdleTime(Duration.ofMillis(5000L));
        jedisPoolConfig.setTimeBetweenEvictionRuns(Duration.ofMillis(2500L));
        jedisPoolConfig.setNumTestsPerEvictionRun(-1);

        jedisPoolConfig.setMaxTotal(256);
        jedisPoolConfig.setMaxIdle(128);
        jedisPoolConfig.setMinIdle(32);

        jedisPool = (password.isEmpty() ? new JedisPool(jedisPoolConfig, hostAddress[0], Integer.parseInt(hostAddress[1], 0)) : new JedisPool(jedisPoolConfig, hostAddress[0], Integer.parseInt(hostAddress[1]), 0, password));
        plugin.getWorkStealingPool().execute(() -> RedisRunnable.of(this));

    }

    public void shutdown() { jedisPool.destroy(); }
    
    public void consume(Consumer<Jedis> consumer) {

        ExecutorService workStealingPool = plugin.getWorkStealingPool();

        workStealingPool.execute(() -> {

            if (jedisPool.isClosed()) {

                openConnection();
                workStealingPool.execute(() -> RedisRunnable.of(this));

                consume(consumer);

                return;

            }

            try (Jedis jedis = jedisPool.getResource()) { consumer.accept(jedis); }

            catch (Exception exception) { exception.printStackTrace(); }

        });

    }

    @Override
    public void onMessage(String channel, String message) {

        if (channel.equals(GuildsConstants.REDIS_CHANNEL)) {

            RedisPacket redisPacket = plugin.getPacketFactory().fromMessage(message);

            if (redisPacket == null)
                throw new NullPointerException("Failed to parse MESSAGE to PACKET");

            redisPacket.handle();

        }

        super.onMessage(channel, message);

    }

}
