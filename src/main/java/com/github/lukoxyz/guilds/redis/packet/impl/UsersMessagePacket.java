package com.github.lukoxyz.guilds.redis.packet.impl;

import com.github.lukoxyz.guilds.GuildsConstants;
import com.github.lukoxyz.guilds.GuildsPlugin;
import com.github.lukoxyz.guilds.misc.Compressor;
import com.github.lukoxyz.guilds.model.user.User;
import com.github.lukoxyz.guilds.redis.Redis;
import com.github.lukoxyz.guilds.redis.packet.RedisPacket;
import com.google.gson.JsonArray;
import com.google.gson.JsonPrimitive;
import lombok.Getter;
import lombok.Setter;
import net.md_5.bungee.api.chat.BaseComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.concurrent.ThreadLocalRandom;

@Getter
public class UsersMessagePacket extends RedisPacket {

    @Getter @Setter private static int id = -1;

    private final String serverId = GuildsPlugin.getInstance().getServerId();

    private final BaseComponent[] message;
    private final User[] users;

    public UsersMessagePacket(BaseComponent[] message, User... users) {

        this.message = message;
        this.users = users;

    }

    @Override
    public void write(Redis redis) {

        redis.consume(jedis -> {

            String json = GuildsPlugin.getInstance().getGson().toJson(this);

            byte[] compressedJson = Compressor.compress(json);

            if (compressedJson == null)
                throw new IllegalArgumentException("Compression failed or JSON is null");

            JsonArray jsonArray = new JsonArray();

            jsonArray.add(new JsonPrimitive(id));

            JsonArray byteArray = new JsonArray();

            for (byte aByte : compressedJson)
                byteArray.add(new JsonPrimitive(aByte));

            jsonArray.add(byteArray);

            String finalJson = GuildsPlugin.getInstance().getGson().toJson(jsonArray);

            jedis.set(String.format("MESSAGE-%s", ThreadLocalRandom.current().nextInt()), finalJson);
            jedis.publish(GuildsConstants.REDIS_CHANNEL, finalJson);

        });

    }

    @Override
    public void handle() {

        GuildsPlugin plugin = GuildsPlugin.getInstance();

        if (serverId.equals(plugin.getServerId())) return;

        for (User user : users) {

            Player targetPlayer = Bukkit.getPlayerExact(user.getName());

            if (targetPlayer == null) return;

            targetPlayer.spigot().sendMessage(message);

        }

    }

}
