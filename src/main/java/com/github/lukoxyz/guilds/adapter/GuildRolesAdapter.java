package com.github.lukoxyz.guilds.adapter;

import com.github.lukoxyz.guilds.enums.PermissionType;
import com.github.lukoxyz.guilds.model.guild.Guild;
import com.google.common.collect.Maps;
import com.google.gson.*;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.Map;

public class GuildRolesAdapter implements JsonDeserializer<Map<Guild.Role, Map<PermissionType, Boolean>>>, JsonSerializer<Map<Guild.Role, Map<PermissionType, Boolean>>> {

    @Override
    public Map<Guild.Role, Map<PermissionType, Boolean>> deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {

        JsonObject jsonObject = json.getAsJsonObject();
        Map<Guild.Role, Map<PermissionType, Boolean>> roles = Maps.newHashMap();

        for (Map.Entry<String, JsonElement> entry : jsonObject.entrySet()) {

            JsonObject roleObject = new JsonParser().parse(entry.getKey()).getAsJsonObject();

            int roleId = Integer.parseInt(roleObject.get("id").getAsString());
            String roleName = roleObject.get("name").getAsString();

            Guild.Role role = Guild.Role.of(roleId, roleName);

            roles.put(role, context.deserialize(entry.getValue(), new TypeToken<Map<PermissionType, Boolean>>() {}.getType()));

        }

        return roles;

    }

    @Override
    public JsonElement serialize(Map<Guild.Role, Map<PermissionType, Boolean>> source, Type typeOfSource, JsonSerializationContext context) {

        JsonObject jsonObject = new JsonObject();

        for (Map.Entry<Guild.Role, Map<PermissionType, Boolean>> entry : source.entrySet()) {

            JsonObject roleObject = new JsonObject();

            roleObject.addProperty("id", String.valueOf(entry.getKey().getId()));
            roleObject.addProperty("name", entry.getKey().getName());

             jsonObject.add(roleObject.toString(), context.serialize(entry.getValue(), new TypeToken<Map<PermissionType, Boolean>>() {}.getType()));

        }

        return jsonObject;

    }

}
