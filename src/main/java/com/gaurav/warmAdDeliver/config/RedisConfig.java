// src/main/java/.../config/RedisConfig.java
package com.gaurav.warmAdDeliver.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.redisson.config.Config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RedisConfig {

    @Bean(destroyMethod = "shutdown")
    public RedissonClient redissonClient(
            @Value("${spring.data.redis.host}") String host,
            @Value("${spring.data.redis.port}") int port,
            @Value("${spring.data.redis.password:}") String password,
            @Value("${spring.data.redis.ssl.enabled:false}") boolean ssl
    ) {
        var cfg = new Config();
        cfg.setThreads(2);
        cfg.setNettyThreads(4);
        cfg.setCodec(StringCodec.INSTANCE); // <<< IMPORTANT

        var single = cfg.useSingleServer()
                .setAddress((ssl ? "rediss://" : "redis://") + host + ":" + port)
                .setConnectionPoolSize(1000)
                .setConnectionMinimumIdleSize(64);

        if (password != null && !password.isBlank()) {
            single.setPassword(password);
        }
        return Redisson.create(cfg);
    }
}