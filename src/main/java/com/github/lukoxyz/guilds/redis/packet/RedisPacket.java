    package com.github.lukoxyz.guilds.redis.packet;

    import com.github.lukoxyz.guilds.redis.Redis;
    import lombok.AllArgsConstructor;

    @AllArgsConstructor
    public abstract class RedisPacket {

        public abstract void write(Redis redis);

        public abstract void handle();

    }
