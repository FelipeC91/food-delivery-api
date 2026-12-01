package com.mypersonalportifolio.food_delivery_api.infrastructure.rest.security.authorization_server;

import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;

public interface RedisConfig {

    RedisConnectionFactory redisConnectionFactory();

    RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory);
}
