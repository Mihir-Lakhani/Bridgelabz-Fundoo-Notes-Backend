/*
 * Checks the main behavior of redis config.
 * JUnit checks the result for the given inputs.
 */
package com.bridgelabz.fundoonotes.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.cache.RedisCacheManager;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;

@SpringBootTest(properties = {
        "spring.profiles.active=redis",
        "spring.datasource.url=jdbc:h2:mem:redis_config_test;DB_CLOSE_DELAY=-1"
})
class RedisConfigTest {
    @Autowired CacheManager cacheManager;

    @Test
    void redisProfileUsesRedisCacheManager() {
        // Check that the result matches the expected behavior.
        assertInstanceOf(RedisCacheManager.class, cacheManager);
    }
}
