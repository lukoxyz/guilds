package com.github.lukoxyz.guilds;

import com.github.lukoxyz.guilds.adapter.GuildRolesAdapter;
import com.github.lukoxyz.guilds.cache.GuildCache;
import com.github.lukoxyz.guilds.cache.UserCache;
import com.github.lukoxyz.guilds.command.GuildCustomCommand;
import com.github.lukoxyz.guilds.listener.ConnectionListener;
import com.github.lukoxyz.guilds.placeholder.registry.PlaceholderRegistry;
import com.github.lukoxyz.guilds.redis.Redis;
import com.github.lukoxyz.guilds.redis.packet.factory.PacketFactory;
import com.github.lukoxyz.guilds.redis.packet.impl.*;
import com.github.lukoxyz.guilds.storage.Storage;
import com.github.lukoxyz.guilds.storage.impl.MySQLStorageImpl;
import com.github.lukoxyz.guilds.storage.impl.SQLiteStorageImpl;
import com.github.lukoxyz.guilds.view.*;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import lombok.Getter;
import me.saiintbrisson.minecraft.ViewFrame;
import net.minecraft.server.v1_8_R3.EnumDirection;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Getter
public class GuildsPlugin extends JavaPlugin {

    @Getter private static GuildsPlugin instance;

    private final String serverId = UUID.randomUUID().toString();

    private Gson gson;
    private ExecutorService workStealingPool;

    private Storage storage;

    private PacketFactory packetFactory;
    private Redis redis;

    private ViewFrame viewFrame;

    private GuildCache guildCache;
    private UserCache userCache;

    @Override
    public void onEnable() {

        saveDefaultConfig();

        instance = this;

        gson = new GsonBuilder()
                .registerTypeAdapter(new TypeToken<Map<EnumDirection, Map<EnumDirection.EnumAxis, Boolean>>>() {}.getType(), new GuildRolesAdapter())
                .create();

        workStealingPool = Executors.newWorkStealingPool();

        storage = instatiateStorage();

        packetFactory = new PacketFactory();
        redis = new Redis(this);

        viewFrame = ViewFrame.of(this,

                new GuildView(this), new MembersView(this),
                new ManageUserView(this), new ManageRolesView(this), new ManageRoleView(this),
                new ManageRolePriorityView(this)

        ).register();

        guildCache = new GuildCache();
        userCache = new UserCache();

        packetFactory.registerPackets(

                CreateGuildPacket.class, DeleteGuildPacket.class,
                GuildMessagePacket.class, LeaveGuildPacket.class,
                GuildUpdatePacket.class, UserUpdatePacket.class

        );

        storage.selectGuilds().forEach(guildCache::add);
        storage.selectUsers().forEach(userCache::add);

        new GuildCustomCommand(this);

        Bukkit.getPluginManager().registerEvents(new ConnectionListener(this), this);

        new PlaceholderRegistry(this);

    }

    @Override
    public void onDisable() {

        HandlerList.unregisterAll(instance);
        Bukkit.getScheduler().cancelTasks(instance);

        Bukkit.getOnlinePlayers().stream().map(Player::getName).map(userCache::get)
                .filter(Objects::nonNull).forEach(user -> user.setOnline(false));

        guildCache.values().forEach(storage::insertGuild);
        userCache.values().forEach(storage::insertUser);

        storage.shutdown();
        redis.shutdown();

        workStealingPool.shutdown();

    }

    private Storage instatiateStorage() {

        String storageType = getConfig().getConfigurationSection("storage").getString("type");

        if (storageType.equalsIgnoreCase("MYSQL")) return new MySQLStorageImpl(this);

        return new SQLiteStorageImpl(this);

    }

}
