package org.springblade.plugin.message.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "VTS_PUSH_TEST_REDIS_PORT", matches = "\\d+")
class PushDeviceRegistryTest {
    @Test
    void rotationTransferAndStaleLogoutAreAtomic() {
        var factory = new LettuceConnectionFactory("127.0.0.1", Integer.parseInt(System.getenv("VTS_PUSH_TEST_REDIS_PORT")));
        factory.afterPropertiesSet();
        var redis = new StringRedisTemplate(factory);
        String installation = UUID.randomUUID().toString().replace("-", "");
        String device = "vts:{mobile-push}:device:" + installation;
        String first = "test:" + installation + ":1";
        String second = "test:" + installation + ":2";
        String index = "vts:{mobile-push}:user:";
        var registry = new PushDeviceRegistry(redis);
        try {
            registry.register(first, installation, "old-token", "android");
            registry.register(first, installation, "rotated-token", "android");
            registry.unregister(first, installation, "old-token");
            assertEquals("rotated-token", redis.opsForHash().get(device, "token"));
            assertEquals(1L, redis.opsForSet().size(index + first));
            registry.register(second, installation, "new-account-token", "android");
            assertFalse(Boolean.TRUE.equals(redis.opsForSet().isMember(index + first, device)));
            registry.unregister(first, installation, "new-account-token");
            assertEquals(second, redis.opsForHash().get(device, "owner"));
            assertTrue(redis.getExpire(device) > 0);
            registry.unregister(second, installation, "new-account-token");
            assertFalse(Boolean.TRUE.equals(redis.hasKey(device)));
            assertFalse(Boolean.TRUE.equals(redis.opsForSet().isMember(index + second, device)));
        } finally {
            redis.delete(java.util.List.of(device, index + first, index + second));
            factory.destroy();
        }
    }
}
