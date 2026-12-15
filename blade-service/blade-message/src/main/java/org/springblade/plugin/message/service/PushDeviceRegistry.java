package org.springblade.plugin.message.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.List;

/** Atomic account transfer/rotation and compare-and-delete protect newer registrations.
 * All keys use a common Redis cluster slot. Raw FCM tokens never appear in keys or logs.
 */
@Service
@RequiredArgsConstructor
public class PushDeviceRegistry {
    private static final String PREFIX = "vts:{mobile-push}:";
    private static final String TTL = "7776000"; // 90 days; refreshed on authenticated startup
    private final StringRedisTemplate redis;

    private static final DefaultRedisScript<Long> REGISTER = new DefaultRedisScript<>("""
        local previous = redis.call('HGET', KEYS[1], 'owner')
        if previous then redis.call('SREM', ARGV[1] .. previous, KEYS[1]) end
        redis.call('HSET', KEYS[1], 'owner', ARGV[2], 'token', ARGV[3],
          'platform', ARGV[4], 'updatedAt', ARGV[5])
        redis.call('EXPIRE', KEYS[1], ARGV[6])
        redis.call('SADD', KEYS[2], KEYS[1])
        redis.call('EXPIRE', KEYS[2], ARGV[6])
        return 1
        """, Long.class);
    private static final DefaultRedisScript<Long> UNREGISTER = new DefaultRedisScript<>("""
        if redis.call('HGET', KEYS[1], 'owner') == ARGV[1]
          and redis.call('HGET', KEYS[1], 'token') == ARGV[2] then
          redis.call('DEL', KEYS[1])
          redis.call('SREM', KEYS[2], KEYS[1])
          return 1
        end
        return 0
        """, Long.class);

    public void register(String owner, String installation, String token, String platform) {
        redis.execute(REGISTER, keys(owner, installation), PREFIX + "user:", owner, token,
            platform, Instant.now().toString(), TTL);
    }

    public void unregister(String owner, String installation, String token) {
        redis.execute(UNREGISTER, keys(owner, installation), owner, token);
    }

    private List<String> keys(String owner, String installation) {
        return List.of(PREFIX + "device:" + installation, PREFIX + "user:" + owner);
    }
}
