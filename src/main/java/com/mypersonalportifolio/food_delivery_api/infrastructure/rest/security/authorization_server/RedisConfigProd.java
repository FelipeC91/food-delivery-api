package com.mypersonalportifolio.food_delivery_api.infrastructure.rest.security.authorization_server;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisPassword;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.JdkSerializationRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.util.StringUtils;

import java.time.Duration;

@Profile("prod")
@Configuration
public class RedisConfigProd implements RedisConfig {

    @Value("${spring.data.redis.host:127.0.0.1}")
    private String host;

    @Value("${spring.data.redis.port:6379}")
    private int port;

    @Value("${spring.data.redis.database:0}")
    private int database;

    @Value("${spring.data.redis.username:}")
    private String username;

    @Value("${spring.data.redis.password}")
    private String password;

    @Value("${spring.data.redis.timeout:30s}")
    Duration timeout;


    @Bean
    public RedisConnectionFactory redisConnectionFactory() {
        var redisConfiguration = new RedisStandaloneConfiguration(host.trim(), port);
        redisConfiguration.setDatabase(database);

        if (StringUtils.hasText(username)) {
            redisConfiguration.setUsername(username);
        }
        if (StringUtils.hasText(password)) {
            redisConfiguration.setPassword(RedisPassword.of(password));
        }

        var clientConfiguration = LettuceClientConfiguration.builder()
                .commandTimeout(timeout)
                .useSsl()
                .build();

        return new LettuceConnectionFactory(redisConfiguration, clientConfiguration);

    }


    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new JdkSerializationRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(new JdkSerializationRedisSerializer());
        return template;
    }

}
