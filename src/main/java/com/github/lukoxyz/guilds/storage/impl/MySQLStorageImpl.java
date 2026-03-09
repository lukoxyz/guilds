package com.github.lukoxyz.guilds.storage.impl;

import com.github.lukoxyz.guilds.GuildsConstants;
import com.github.lukoxyz.guilds.GuildsPlugin;
import com.github.lukoxyz.guilds.model.guild.Guild;
import com.github.lukoxyz.guilds.model.user.User;
import com.github.lukoxyz.guilds.storage.Storage;
import com.google.common.collect.Sets;
import com.google.gson.Gson;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;

import java.sql.*;
import java.util.Set;

public class MySQLStorageImpl implements Storage {

    private Connection connection;

    public MySQLStorageImpl(GuildsPlugin plugin) {

        ConfigurationSection configurationSection = plugin.getConfig().getConfigurationSection("storage");

        String host = configurationSection.getString("host");
        String database = configurationSection.getString("database");
        String user = configurationSection.getString("username");
        String password = configurationSection.getString("password");

        String url = String.format("jdbc:mysql://%s/%s", host, database);

        try {

            Class.forName("com.mysql.jdbc.Driver");
            Class.forName("com.mysql.jdbc.Connection");
            connection = DriverManager.getConnection(url, user, password);

            init();

        }

        catch (Exception exception) { exception.printStackTrace(); }

        //KEEP ALIVE PACKET
        Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, () -> selectUser("lukoxyz"), 20L * 60, 20L * 60);

    }

    @Override
    public void init() {

        try (PreparedStatement statement = connection.prepareStatement(GuildsConstants.CREATE_GUILDS_TABLE_QUERY)) {

            statement.execute();

        }

        catch (SQLException exception) { exception.printStackTrace(); }

        try (PreparedStatement statement = connection.prepareStatement(GuildsConstants.CREATE_USERS_TABLE_QUERY)) {

            statement.execute();

        }

        catch (SQLException exception) { exception.printStackTrace(); }

    }

    @Override
    public void shutdown() {

        try {

            if (connection == null || connection.isClosed()) return;

            connection.close();

        }

        catch (SQLException exception) { exception.printStackTrace(); }

    }

    @Override
    public User selectUser(String name) {

        try (PreparedStatement statement = connection.prepareStatement(GuildsConstants.SELECT_USER_QUERY)) {

            statement.setString(1, name);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next())
                    return GuildsPlugin.getInstance().getGson().fromJson(resultSet.getString("jsonString"), User.class);

            }

        }

        catch (SQLException exception) { exception.printStackTrace(); }

        return null;

    }

    @Override
    public Set<User> selectUsers() {

        Set<User> users = Sets.newHashSet();
        Gson gson = GuildsPlugin.getInstance().getGson();

        try (PreparedStatement statement = connection.prepareStatement(GuildsConstants.SELECT_USERS_QUERY)) {

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    User user = gson.fromJson(resultSet.getString("jsonString"), User.class);

                    if (user == null) continue;

                    users.add(user);

                }

            }

        }

        catch (SQLException exception) { exception.printStackTrace(); }

        return users;

    }

    @Override
    public Set<Guild> selectGuilds() {

        Set<Guild> guilds = Sets.newHashSet();
        Gson gson = GuildsPlugin.getInstance().getGson();

        try (PreparedStatement statement = connection.prepareStatement(GuildsConstants.SELECT_GUILDS_QUERY)) {

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    Guild guild = gson.fromJson(resultSet.getString("jsonString"), Guild.class);

                    if (guild == null) continue;

                    guilds.add(guild);

                }

            }

        }

        catch (SQLException exception) { exception.printStackTrace(); }

        return guilds;

    }

    @Override
    public void insertUser(User user) {

        try (PreparedStatement statement = connection.prepareStatement(String.format("insert into %s (name, jsonString) values (?,?) on duplicate key update " +
                "jsonString=values(jsonString);", GuildsConstants.USERS_TABLE))) {

            statement.setString(1, user.getName());
            statement.setString(2, user.toJson());

            statement.execute();
        }

        catch (SQLException exception) { exception.printStackTrace(); }

    }

    @Override
    public void insertGuild(Guild guild) {

        try (PreparedStatement statement = connection.prepareStatement(String.format("insert into %s (colorlessTag, jsonString) values (?,?) on duplicate key update " +
                "jsonString=values(jsonString);", GuildsConstants.GUILDS_TABLE))) {

            statement.setString(1, guild.getColorlessTag());
            statement.setString(2, guild.toJson());

            statement.executeUpdate();

        }

        catch (SQLException exception) { exception.printStackTrace(); }

    }

    @Override
    public void deleteGuild(String colorlessTag) {

        try (PreparedStatement statement = connection.prepareStatement(GuildsConstants.DELETE_GUILD_QUERY)) {

            statement.setString(1, colorlessTag);
            statement.executeUpdate();

        }

        catch (SQLException exception) { exception.printStackTrace(); }

    }

}
