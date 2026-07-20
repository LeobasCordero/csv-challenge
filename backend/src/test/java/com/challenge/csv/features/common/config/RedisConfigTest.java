package com.challenge.csv.features.common.config;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class RedisConfigTest {

    @Test
    void shouldCreateRedisTemplateBean() {
        RedisConnectionFactory factory = Mockito.mock(RedisConnectionFactory.class);
        RedisConfig redisConfig = new RedisConfig();

        RedisTemplate<String, String> template = redisConfig.redisTemplate(factory);

        assertNotNull(template);
        assertNotNull(template.getKeySerializer());
        assertNotNull(template.getValueSerializer());
    }
}
