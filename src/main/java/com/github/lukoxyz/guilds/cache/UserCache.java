package com.github.lukoxyz.guilds.cache;

import com.github.lukoxyz.guilds.model.user.User;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.Map;
import java.util.Set;

public class UserCache {

    private final Map<String, User> cache = Maps.newHashMap();

    public void add(User user) { cache.put(user.getName(), user); }

    public void remove(String username) { cache.remove(username); }

    public User get(String username) { return cache.get(username); }

    public Set<User> values() { return Sets.newHashSet(cache.values()); }

}
