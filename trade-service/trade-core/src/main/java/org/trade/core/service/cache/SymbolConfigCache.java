package org.trade.core.service.cache;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RedisKey;
import org.springblade.core.redis.cache.BladeRedis;
import org.springframework.data.redis.connection.ReturnType;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;

@Component
@RequiredArgsConstructor
@Slf4j
public class SymbolConfigCache {
    static final String MANIFEST = "market:symbol:config:manifest";
    static final String SWAP = """
        if redis.call('HLEN', KEYS[1]) ~= tonumber(ARGV[1])
          or redis.call('HLEN', KEYS[2]) ~= tonumber(ARGV[2])
          or redis.call('EXISTS', KEYS[3]) ~= 1 then return 0 end
        for i = 1, 3 do
          if redis.call('EXISTS', KEYS[i]) == 1 then
            redis.call('RENAME', KEYS[i], KEYS[i+3])
            redis.call('PERSIST', KEYS[i+3])
          else redis.call('DEL', KEYS[i+3]) end
        end
        return 1
        """;
    private final BladeRedis redis;

    public void publish(SymbolConfigSnapshot snapshot) {
        String suffix = ":stage:" + UUID.randomUUID();
        List<String> stage = List.of(RedisKey.MARKET_SYMBOL_CONF + suffix, RedisKey.TRADE_GROUP_SYMBOL_CONF + suffix, MANIFEST + suffix);
        JSONObject manifest = new JSONObject();
        manifest.put("symbols", snapshot.symbols().keySet());
        manifest.put("groups", snapshot.groups().keySet());
        manifest.put("publishedAt", System.currentTimeMillis());
        try {
            if (!snapshot.symbols().isEmpty()) {
                redis.getHashOps().putAll(stage.get(0), snapshot.symbols());
                redis.getRedisTemplate().expire(stage.get(0), Duration.ofMinutes(2));
            }
            if (!snapshot.groups().isEmpty()) {
                redis.getHashOps().putAll(stage.get(1), snapshot.groups());
                redis.getRedisTemplate().expire(stage.get(1), Duration.ofMinutes(2));
            }
            redis.setEx(stage.get(2), manifest.toJSONString(), Duration.ofMinutes(2));
            List<String> keys = new ArrayList<>(stage);
            keys.addAll(List.of(RedisKey.MARKET_SYMBOL_CONF, RedisKey.TRADE_GROUP_SYMBOL_CONF, MANIFEST));
            List<byte[]> args = new ArrayList<>();
            for (String key : keys) args.add(redis.getRedisTemplate().getStringSerializer().serialize(key));
            args.add(Integer.toString(snapshot.symbols().size()).getBytes(StandardCharsets.US_ASCII));
            args.add(Integer.toString(snapshot.groups().size()).getBytes(StandardCharsets.US_ASCII));
            Long swapped = redis.getRedisTemplate().execute((RedisCallback<Long>) connection ->
                connection.scriptingCommands().eval(SWAP.getBytes(StandardCharsets.UTF_8), ReturnType.INTEGER, 6, args.toArray(byte[][]::new)));
            Assert.isTrue(Long.valueOf(1).equals(swapped), "交易品种配置快照发布失败，已保留原缓存");
        } finally {
            try { redis.getRedisTemplate().delete(stage); }
            catch (RuntimeException e) { log.warn("交易品种配置临时缓存清理失败，将由TTL清理"); }
        }
    }

    public boolean complete() {
        String value = redis.get(MANIFEST);
        if (value == null || !JSON.isValidObject(value)) return false;
        JSONObject manifest = JSON.parseObject(value);
        if (manifest.getJSONArray("symbols") == null || manifest.getJSONArray("groups") == null) return false;
        return new HashSet<>(manifest.getList("symbols", String.class)).equals(redis.getHashOps().keys(RedisKey.MARKET_SYMBOL_CONF))
            && new HashSet<>(manifest.getList("groups", String.class)).equals(redis.getHashOps().keys(RedisKey.TRADE_GROUP_SYMBOL_CONF));
    }
}
