package org.trade.market.service.impl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springblade.common.constant.RedisKey;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.redis.serializer.ProtoStuffSerializer;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.trade.market.conf.StaticCacheInfo;
import org.trade.market.entity.DatasourceEntity;
import org.trade.market.enums.MarketDsEnum;
import org.trade.market.mapper.DatasourceMapper;
import org.trade.market.vo.SubscribeSymbolVO;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** 仅连接显式指定的隔离Redis，验证不同MT5服务器的映射、序列化和原子替换。 */
@EnabledIfEnvironmentVariable(named="VTS_MT5_ROUTING_TEST_PORT", matches="\\d+")
class Mt5SubscriptionRefreshTest {
    private LettuceConnectionFactory factory;
    private BladeRedis redis;
    private DatasourceServiceImpl service;
    private DatasourceMapper mapper;
    private ConcurrentHashMap<String,List<String>> previousRoutes;

    @BeforeEach void setup() throws Exception {
        factory = new LettuceConnectionFactory("127.0.0.1", Integer.parseInt(System.getenv("VTS_MT5_ROUTING_TEST_PORT")));
        factory.afterPropertiesSet(); factory.start();
        RedisTemplate<String,Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);
        template.setKeySerializer(new StringRedisSerializer()); template.setHashKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new ProtoStuffSerializer()); template.setHashValueSerializer(new ProtoStuffSerializer());
        template.afterPropertiesSet();
        redis = new BladeRedis(template, new StringRedisTemplate(factory));
        redis.del(RedisKey.MARKET_DATASOURCE_SUBSCRIBE);
        service = new DatasourceServiceImpl(); mapper = mock(DatasourceMapper.class);
        field(service,"bladeRedis",redis); field(service,"baseMapper",mapper);
        previousRoutes = StaticCacheInfo.subscribeSymbolMap;
        for (String code : List.of("test-mt5-one","test-mt5-two")) {
            DatasourceEntity source = new DatasourceEntity(); source.setDsType(MarketDsEnum.MT5);
            StaticCacheInfo.dsConfMap.put(code,source);
        }
        StaticCacheInfo.dsSymbolListMap.put("test-mt5-one",List.of("BTCUSD","ETHUSD","ETHUSD.pro"));
        StaticCacheInfo.dsSymbolListMap.put("test-mt5-two",List.of("BTCUSD.a","ETHUSD.a"));
    }

    @AfterEach void cleanup() {
        StaticCacheInfo.subscribeSymbolMap = previousRoutes;
        for (String code : List.of("test-mt5-one","test-mt5-two")) {
            StaticCacheInfo.dsConfMap.remove(code); StaticCacheInfo.dsSymbolListMap.remove(code);
        }
        if (factory != null) factory.destroy();
    }

    @Test void eachServerUsesItsOwnCatalogAndManualMappingWins() {
        when(mapper.subscribeSymbol(null)).thenReturn(List.of(
            row("test-mt5-one","BTC","BTC",false), row("test-mt5-one","ETH","ETHUSD.pro",true),
            row("test-mt5-two","BTC","BTC",false), row("test-mt5-two","ETH","ETH",false)));
        service.clearOrUpdateRedisDsSubSymbol();
        assertEquals(4L, redis.getHashOps().size(RedisKey.MARKET_DATASOURCE_SUBSCRIBE));
        assertEquals(List.of("BTC"),redis.getHashOps().get(RedisKey.MARKET_DATASOURCE_SUBSCRIBE,"test-mt5-one-BTCUSD"));
        assertEquals(List.of("ETH"),redis.getHashOps().get(RedisKey.MARKET_DATASOURCE_SUBSCRIBE,"test-mt5-one-ETHUSD.pro"));
        assertEquals(List.of("BTC"),redis.getHashOps().get(RedisKey.MARKET_DATASOURCE_SUBSCRIBE,"test-mt5-two-BTCUSD.a"));
        assertEquals(List.of("ETH"),StaticCacheInfo.subscribeSymbolMap.get("test-mt5-two-ETHUSD.a"));
        assertEquals(-1L,redis.ttl(RedisKey.MARKET_DATASOURCE_SUBSCRIBE));
        StaticCacheInfo.dsSymbolListMap.put("test-mt5-two",List.of("BTCUSDm","ETHUSDm"));
        service.clearOrUpdateRedisDsSubSymbol();
        assertNull(redis.getHashOps().get(RedisKey.MARKET_DATASOURCE_SUBSCRIBE,"test-mt5-two-BTCUSD.a"));
        assertEquals(List.of("BTC"),redis.getHashOps().get(RedisKey.MARKET_DATASOURCE_SUBSCRIBE,"test-mt5-two-BTCUSDm"));
    }

    @Test void queryFailurePreservesLiveRoutes() {
        redis.getHashOps().put(RedisKey.MARKET_DATASOURCE_SUBSCRIBE,"previous",new ArrayList<>(List.of("synthetic")));
        when(mapper.subscribeSymbol(null)).thenThrow(new IllegalStateException("synthetic query failure"));
        assertThrows(IllegalStateException.class,service::clearOrUpdateRedisDsSubSymbol);
        assertEquals(List.of("synthetic"),redis.getHashOps().get(RedisKey.MARKET_DATASOURCE_SUBSCRIBE,"previous"));
    }

    private SubscribeSymbolVO row(String source, String platform, String configured, boolean explicit) {
        SubscribeSymbolVO row = new SubscribeSymbolVO(); row.setDatasource(source); row.setSymbol(platform);
        row.setSubSymbol(configured); row.setExplicitMapping(explicit); return row;
    }

    private void field(Object target, String name, Object value) throws Exception {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try { var field=type.getDeclaredField(name); field.setAccessible(true); field.set(target,value); return; }
            catch (NoSuchFieldException ignored) { }
        }
        throw new NoSuchFieldException(name);
    }
}
