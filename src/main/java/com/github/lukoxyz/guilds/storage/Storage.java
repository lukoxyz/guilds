package com.github.lukoxyz.guilds.storage;

import com.github.lukoxyz.guilds.model.guild.Guild;
import com.github.lukoxyz.guilds.model.user.User;

import java.util.Set;

public interface Storage {

    void init();

    void shutdown();

    User selectUser(String name);

    Set<User> selectUsers();

    Set<Guild> selectGuilds();

    void insertUser(User user);

    void insertGuild(Guild guild);

    void deleteGuild(String colorlessTag);

}
