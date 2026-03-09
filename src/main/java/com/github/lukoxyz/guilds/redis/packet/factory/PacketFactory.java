package com.github.lukoxyz.guilds.redis.packet.factory;

import com.github.lukoxyz.guilds.GuildsPlugin;
import com.github.lukoxyz.guilds.misc.Compressor;
import com.github.lukoxyz.guilds.redis.packet.RedisPacket;
import com.google.common.collect.Maps;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import org.apache.commons.lang.reflect.FieldUtils;

import java.io.StringReader;
import java.lang.reflect.Field;
import java.util.Map;

public class PacketFactory {

    private final Map<Integer, Class<? extends RedisPacket>> packetTypes = Maps.newHashMap();

    public void registerPackets(Class<? extends RedisPacket>... packetClasses) {

        for (Class<? extends RedisPacket> packetClass : packetClasses) {

            try {

                Field idField = FieldUtils.getDeclaredField(packetClass, "id", true);
                int packetId = packetTypes.size() + 1;

                idField.set(null, packetId);

                packetTypes.put(packetId, packetClass);

            }

            catch (Exception exception) { exception.printStackTrace(); }

        }

    }

    public RedisPacket fromMessage(String message) {

        JsonElement jsonElement;

        try { jsonElement = new JsonParser().parse(new StringReader(message)); }

        catch (JsonSyntaxException exception) { throw new IllegalArgumentException("Failed to parse JSON", exception); }

        JsonArray jsonArray = jsonElement.getAsJsonArray();

        int packetId = jsonArray.get(0).getAsInt();
        Class<? extends RedisPacket> packetClass = packetTypes.get(packetId);

        if (packetClass == null)
            throw new IllegalArgumentException("Unknown packet id: " + packetId);

        JsonArray byteArray = jsonArray.get(1).getAsJsonArray();
        byte[] compressedJson = new byte[byteArray.size()];

        for (int index = 0; index < byteArray.size(); index++)
            compressedJson[index] = byteArray.get(index).getAsByte();

        String decompressedJson = Compressor.decompress(compressedJson);

        if (decompressedJson == null)
            throw new IllegalArgumentException("Decompression failed or JSON is null");

        return GuildsPlugin.getInstance().getGson().fromJson(decompressedJson, packetClass);

    }

}
