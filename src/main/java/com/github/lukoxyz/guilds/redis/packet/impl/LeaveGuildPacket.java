package com.github.lukoxyz.guilds.redis.packet.impl;

import com.github.lukoxyz.guilds.GuildsConstants;
import com.github.lukoxyz.guilds.GuildsPlugin;
import com.github.lukoxyz.guilds.misc.Compressor;
import com.github.lukoxyz.guilds.model.guild.Guild;
import com.github.lukoxyz.guilds.model.user.User;
import com.github.lukoxyz.guilds.redis.Redis;
import com.github.lukoxyz.guilds.redis.packet.RedisPacket;
import com.google.gson.JsonArray;
import com.google.gson.JsonPrimitive;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;

import java.util.Objects;

@Getter
public class LeaveGuildPacket extends RedisPacket {

    @Getter @Setter private static int id = -1;

    private final String serverId = GuildsPlugin.getInstance().getServerId();

    private final User user;

    public LeaveGuildPacket(User user) { this.user = user; }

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

            jedis.set(String.format("LEAVE-%s", user.getName()), finalJson);
            jedis.publish(GuildsConstants.REDIS_CHANNEL, finalJson);

        });

    }

    @Override
    public void handle() {

        GuildsPlugin plugin = GuildsPlugin.getInstance();

        if (serverId.equals(plugin.getServerId())) return;

        Guild guild = user.getGuild();

        if (guild == null) return;

        guild.getMembers().stream().map(Bukkit::getPlayerExact)
                .filter(Objects::nonNull).forEach(guildPlayer -> guildPlayer.sendMessage(String.format(GuildsConstants.LEAVE_GUILD, user.getName())));

        user.setGuildColorlessTag(null);
        guild.changeRole(user, GuildsConstants.NONE_ROLE.getId());

    }

}
