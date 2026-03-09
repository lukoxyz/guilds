package com.github.lukoxyz.guilds.redis.packet.impl;

import com.github.lukoxyz.guilds.GuildsConstants;
import com.github.lukoxyz.guilds.GuildsPlugin;
import com.github.lukoxyz.guilds.misc.Compressor;
import com.github.lukoxyz.guilds.model.guild.Guild;
import com.github.lukoxyz.guilds.redis.Redis;
import com.github.lukoxyz.guilds.redis.packet.RedisPacket;
import com.google.gson.JsonArray;
import com.google.gson.JsonPrimitive;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

@Getter
public class DeleteGuildPacket extends RedisPacket {

    @Getter @Setter private static int id = -1;

    private final String serverId = GuildsPlugin.getInstance().getServerId();
    private final Guild guild;

    public DeleteGuildPacket(Guild guild) { this.guild = guild; }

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

            jedis.set(String.format("DELETE-%s", guild.getColorlessTag()), finalJson);
            jedis.publish(GuildsConstants.REDIS_CHANNEL, finalJson);

        });

    }

    @Override
    public void handle() {

        GuildsPlugin plugin = GuildsPlugin.getInstance();

        if (serverId.equals(plugin.getServerId())) return;

        guild.getMemberList().forEach(guildUser -> {

            guildUser.setGuildColorlessTag(null);
            guildUser.setRoleId(GuildsConstants.NONE_ROLE.getId());

            Player guildPlayer = Bukkit.getPlayerExact(guildUser.getName());

            if (guildPlayer != null)
                guildPlayer.sendMessage(GuildsConstants.DELETE_GUILD);

        });

        plugin.getGuildCache().remove(guild.getColorlessTag());

    }

}
