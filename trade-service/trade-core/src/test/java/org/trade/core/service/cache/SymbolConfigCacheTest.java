package org.trade.core.service.cache;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springblade.common.constant.RedisKey;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.redis.serializer.ProtoStuffSerializer;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

/** Run against an isolated Redis, never the development or production database. */
@EnabledIfEnvironmentVariable(named="VTS_SYMBOL_CACHE_TEST_PORT", matches="\\d+")
class SymbolConfigCacheTest {
    LettuceConnectionFactory factory;
    RedisTemplate<String,Object> template;
    StringRedisTemplate strings;
    BladeRedis redis;
    SymbolConfigCache cache;

    @BeforeEach void setup() {
        factory=new LettuceConnectionFactory("127.0.0.1",Integer.parseInt(System.getenv("VTS_SYMBOL_CACHE_TEST_PORT")));
        factory.afterPropertiesSet(); factory.start();
        template=new RedisTemplate<>(); template.setConnectionFactory(factory);
        template.setKeySerializer(new StringRedisSerializer()); template.setHashKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new ProtoStuffSerializer()); template.setHashValueSerializer(new ProtoStuffSerializer());
        template.afterPropertiesSet(); strings=new StringRedisTemplate(factory);
        redis=new BladeRedis(template,strings); cache=new SymbolConfigCache(redis);
        template.delete(List.of(RedisKey.MARKET_SYMBOL_CONF,RedisKey.TRADE_GROUP_SYMBOL_CONF,SymbolConfigCache.MANIFEST));
    }
    @AfterEach void cleanup() { if(factory!=null)factory.destroy(); }
    SymbolConfigSnapshot snapshot(int symbols,int groups) {
        Map<String,String> s=new HashMap<>(),g=new HashMap<>();
        for(int i=0;i<symbols;i++)s.put("symbol"+i,"{\"accountGroupIds\":[1,6]}");
        for(int i=0;i<groups;i++)g.put("group"+i,"{\"spreadConf\":\"synthetic\"}");
        return new SymbolConfigSnapshot(s,g);
    }

    @Test void platformSerializationSurvivesAtomicReplacementAndRemovesStageTtl() {
        cache.publish(snapshot(36,144)); assertTrue(cache.complete());
        assertEquals("{\"spreadConf\":\"synthetic\"}",redis.getHashOps().get(RedisKey.TRADE_GROUP_SYMBOL_CONF,"group0"));
        assertEquals(-1L,template.getExpire(RedisKey.TRADE_GROUP_SYMBOL_CONF));
        assertEquals(-1L,template.getExpire(SymbolConfigCache.MANIFEST));
        template.opsForHash().delete(RedisKey.TRADE_GROUP_SYMBOL_CONF,"group100");
        assertFalse(cache.complete()); cache.publish(snapshot(36,144)); assertTrue(cache.complete());
        template.delete(RedisKey.TRADE_GROUP_SYMBOL_CONF);
        for (int i=0;i<6;i++) redis.getHashOps().put(RedisKey.TRADE_GROUP_SYMBOL_CONF,"group"+i,"lazy-value");
        assertFalse(cache.complete()); cache.publish(snapshot(36,144));
        assertTrue(cache.complete()); assertEquals(144L,redis.getHashOps().size(RedisKey.TRADE_GROUP_SYMBOL_CONF));
    }

    @Test void incompleteStagingSnapshotNeverReplacesLiveData() {
        cache.publish(snapshot(36,144));
        strings.opsForHash().put("incomplete-symbols","one","value");
        strings.opsForValue().set("stage-manifest","synthetic");
        Long result=strings.execute(new DefaultRedisScript<>(SymbolConfigCache.SWAP,Long.class),
            List.of("incomplete-symbols","missing-groups","stage-manifest",RedisKey.MARKET_SYMBOL_CONF,
                RedisKey.TRADE_GROUP_SYMBOL_CONF,SymbolConfigCache.MANIFEST),"36","144");
        assertEquals(0L,result); assertTrue(cache.complete());
        assertEquals(144L,redis.getHashOps().size(RedisKey.TRADE_GROUP_SYMBOL_CONF));
    }

    @Test void concurrentReadersNeverObserveHalfPublishedHashes() throws Exception {
        cache.publish(snapshot(36,144));
        var pair=new DefaultRedisScript<List>("return {redis.call('HLEN',KEYS[1]),redis.call('HLEN',KEYS[2])}",List.class);
        var pool=Executors.newSingleThreadExecutor();
        var reader=pool.submit(()->{
            for(int i=0;i<100;i++) {
                List<?> sizes=strings.execute(pair,List.of(RedisKey.MARKET_SYMBOL_CONF,RedisKey.TRADE_GROUP_SYMBOL_CONF));
                assertTrue(sizes.equals(List.of(36L,144L))||sizes.equals(List.of(2L,8L)),sizes.toString());
            }
        });
        try {for(int i=0;i<10;i++)cache.publish(i%2==0?snapshot(2,8):snapshot(36,144));reader.get();}
        finally {pool.shutdownNow();}
    }

    @Test void publishingLegitimatelyEmptyConfigurationRemovesStaleEntries() {
        cache.publish(snapshot(36,144));cache.publish(snapshot(0,0));
        assertTrue(cache.complete());assertEquals(0L,redis.getHashOps().size(RedisKey.TRADE_GROUP_SYMBOL_CONF));
    }
}
