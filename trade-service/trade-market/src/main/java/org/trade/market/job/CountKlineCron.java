package org.trade.market.job;

import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RedisKey;
import org.springblade.core.redis.cache.BladeRedis;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.trade.market.service.IKlineService;
import org.trade.market.util.MinuteBars;
import org.trade.market.vo.SaveKlineVO;
import java.util.*;
import java.util.concurrent.TimeUnit;
import org.springblade.core.redis.lock.RedisLockClient;
import org.springblade.core.redis.lock.LockType;

/** 分钟落库失败时保留原始报价，下一轮自动重试。 */
@Slf4j
@Component
public class CountKlineCron {
    private final BladeRedis redis;
    private final IKlineService service;
    private final RedisLockClient locks;
    private static final DefaultRedisScript<Long> DELETE_UNCHANGED = new DefaultRedisScript<>(
        "if redis.call('LLEN',KEYS[1]) == tonumber(ARGV[1]) then return redis.call('DEL',KEYS[1]) else return 0 end", Long.class);

    public CountKlineCron(BladeRedis redis, IKlineService service, RedisLockClient locks) {
        this.redis = redis; this.service = service; this.locks = locks;
    }

    @Scheduled(cron = "5 * * * * ?")
    public void countMinKline() {
        long end = System.currentTimeMillis() / 60_000 * 60_000;
        String prefix = RedisKey.MARKET_PRICE_1MIN + ":";
        Set<String> keys = redis.keys(prefix + "*");
        if (keys == null) return;
        // 重算按时间查询 DB，不依赖 key 的处理顺序。
        for (String key : new TreeSet<>(keys)) {
            String lock = "market:kline:consume:" + key;
            boolean acquired = false;
            try {
                acquired = locks.tryLock(lock, LockType.REENTRANT, 0, -1, TimeUnit.SECONDS);
                if (!acquired) continue;
                int delimiter = key.lastIndexOf(':');
                if (delimiter < prefix.length()) continue;
                String symbol = key.substring(prefix.length(), delimiter);
                long minute = Long.parseLong(key.substring(delimiter + 1));
                if (minute >= end) continue;
                List<Object> prices = redis.getListOps().range(key, 0, -1);
                if (prices == null || prices.isEmpty()) continue;
                SaveKlineVO bar = MinuteBars.aggregate(minute, prices);
                service.updateAllKline(symbol, minute, bar.getHigh(), bar.getOpen(), bar.getLow(), bar.getClose());
                // 读取后有迟到追加时保留整个列表重算，不能先保存快照再直接 DEL 丢掉尾部。
                redis.getStringRedisTemplate().execute(DELETE_UNCHANGED, List.of(key), Integer.toString(prices.size()));
            } catch (Exception failure) {
                log.error("分钟K线保存失败，保留报价重试 key={}", key, failure);
                if (failure instanceof InterruptedException) Thread.currentThread().interrupt();
            } finally {
                if (acquired) locks.unLock(lock, LockType.REENTRANT);
            }
        }
    }
}
