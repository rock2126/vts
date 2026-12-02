package org.trade.market.job;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson2.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RedisKey;
import org.springblade.core.redis.cache.BladeRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.trade.core.entity.HolidayEntity;
import org.trade.core.utils.TradeValidateUtils;
import org.trade.market.conf.StaticCacheInfo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 同步品种交易时间与假期
 */
@Slf4j
@Component
public class SyncInfoCron {

	@Autowired
	private BladeRedis bladeRedis;

	/**
	 * 同步订阅品种信息
	 */
	@Scheduled(cron = "0/5 * * * * ? ")	// 从0秒开始，每隔5秒运行一次
	public void syncSubscribeSymbol(){
		try {
			ConcurrentHashMap<String, List<String>> newSubscribeSymbolMap = new ConcurrentHashMap<>();
			// 品种配置信息
			Map<Object, Object> quoteSourceSubscriptions = bladeRedis.getHashOps().entries(RedisKey.MARKET_QUOTE_SOURCE_SUBSCRIBE);
			for (Object obj : quoteSourceSubscriptions.keySet()) {
				List<String> symbols = (List<String>) quoteSourceSubscriptions.get(obj);
				newSubscribeSymbolMap.put(obj.toString(), symbols);
			}
			StaticCacheInfo.subscribeSymbolMap = newSubscribeSymbolMap;
		} catch (Exception e) {
			log.error("同步产品配置异常 Exception: ", e);
		}
	}

	/**
	 * 同步交易品种配置
	 */
	@Scheduled(cron = "0/5 * * * * ? ")	// 从0秒开始，每隔5秒运行一次
	public void syncTradeSymbolConf(){
		try {
			// 品种配置信息
			Map<Object, Object> entries = bladeRedis.getHashOps().entries(RedisKey.MARKET_SYMBOL_CONF);
			ConcurrentHashMap<Object, Object> newTradeSymbolConfMap = new ConcurrentHashMap<>(entries);
			StaticCacheInfo.tradeSymbolConfMap = newTradeSymbolConfMap;
		} catch (Exception e) {
			log.error("同步产品配置异常 Exception: ", e);
		}
	}

	/**
	 * 同步交易账户组配置
	 */
	@Scheduled(cron = "0/5 * * * * ? ")	// 从0秒开始，每隔5秒运行一次
	public void syncTradeAccountGroupConf(){
		try {
			// 品种配置信息
			Map<Object, Object> entries = bladeRedis.getHashOps().entries(RedisKey.TRADE_GROUP_SYMBOL_CONF);
			ConcurrentHashMap<Object, Object> newTradeAccountGroupConfMap = new ConcurrentHashMap<>(entries);
			StaticCacheInfo.tradeAccountGroupConfMap = newTradeAccountGroupConfMap;
		} catch (Exception e) {
			log.error("同步交易账户组配置异常 Exception: ", e);
		}
	}

	/**
	 * 同步品种交易时间与假期开关
	 */
	@Scheduled(cron = "0/3 * * * * ? ")	// 从0秒开始，每隔5秒运行一次
	public void syncPriceTimeOnOff(){
		try {
			ConcurrentHashMap<String, Boolean> priceTimeOnOffNew = new ConcurrentHashMap<>();
			Map<Object, Object> confEntries = bladeRedis.getHashOps().entries(RedisKey.MARKET_SYMBOL_CONF);
			for (Object key : confEntries.keySet()) {
				try {
					String symbol = (String) key;
					// 品种交易时间
					String symbolConfStr = (String) confEntries.get(key);
					JSONObject symbolConfJson = JSONObject.parseObject(symbolConfStr);
					JSONObject tradeTimeConf = symbolConfJson.getJSONObject("tradeTimeConf");
					Boolean tradingTimeValidate = TradeValidateUtils.sessionOpen(tradeTimeConf, true, java.time.Instant.now());

					// 假期（查询假期缓存信息，判断是否在假期内）
					Boolean holidayValidate = true;
					Map<Object, Object> holidayMap = bladeRedis.getHashOps().entries(RedisKey.TRADE_SYMBOL_HOLIDAY + ":" + symbol);
					for (Object holidayId : holidayMap.keySet()) {
						// 判断假期是否在指定范围 TODO 注意时区问题
						String holidayStr = (String) holidayMap.get(holidayId);
						HolidayEntity holiday = JSON.parseObject(holidayStr, HolidayEntity.class);
						LocalDateTime nowTime = LocalDateTime.now();
						LocalDateTime startTime = holiday.getStartTime();
						LocalDateTime endTime = holiday.getEndTime();
						if (holiday.getRepeatYear()) {
							startTime = startTime.withYear(nowTime.getYear());
							endTime = endTime.withYear(nowTime.getYear());
						}
						boolean isWithinRange = nowTime.isAfter(startTime) && nowTime.isBefore(endTime); // 判断当前时间是否在时间段内
						if (isWithinRange) { holidayValidate = false; break; }
					}
					priceTimeOnOffNew.put(symbol, tradingTimeValidate && holidayValidate);
				} catch (Exception e) {
					log.error("品种交易时间与假期异常 Exception: ", e);
				}
			}
			// 清理，重新更新
			StaticCacheInfo.priceTimeOnOffMap = priceTimeOnOffNew;
		} catch (Exception e) {
			log.error("同步品种交易时间与假期异常 Exception: ", e);
		}
	}

}
