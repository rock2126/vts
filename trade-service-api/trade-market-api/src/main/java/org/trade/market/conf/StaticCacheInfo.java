package org.trade.market.conf;

import org.trade.market.entity.QuoteSourceEntity;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 静态缓存信息
 */
public class StaticCacheInfo {

	/** 行情源配置信息 */
	public static ConcurrentHashMap<String, QuoteSourceEntity> quoteSourceConfigMap = new ConcurrentHashMap<>();
	/** 行情源排序 */
	public static ConcurrentHashMap<String, Integer> quoteSourcePriorityMap = new ConcurrentHashMap<>();
	/** 行情源启用禁用开关 */
	public static ConcurrentHashMap<String, Boolean> quoteSourceEnabledMap = new ConcurrentHashMap<>();


	/** 订阅品种信息 */
	public static ConcurrentHashMap<String, List<String>> subscribeSymbolMap = new ConcurrentHashMap<>();
	/** 交易品种配置信息 */
	public static ConcurrentHashMap<Object, Object> tradeSymbolConfMap = new ConcurrentHashMap<>();
	/** 交易账户组配置信息 */
	public static ConcurrentHashMap<Object, Object> tradeAccountGroupConfMap = new ConcurrentHashMap<>();
	/** 品种交易时间与假期开关 */
	public static ConcurrentHashMap<String, Boolean> priceTimeOnOffMap = new ConcurrentHashMap<>();


	/** 各行情源（quoteSource）从 LP 查询到的可交易品种列表 */
	public static ConcurrentHashMap<String, List<String>> quoteSourceSymbolsMap = new ConcurrentHashMap<>();


	/** 行情源品种上一次通过过滤的报价，用于缓存和推送去重 */
	public static ConcurrentHashMap<String, String> latestQuoteSourcePriceMap = new ConcurrentHashMap<>();
	/** 交易品种上一次推送价格的时间 */
	public static ConcurrentHashMap<String, Long> lastSymbolTimeMap = new ConcurrentHashMap<>();
	/** 交易品种上一次存储价格的数据 */
	public static ConcurrentHashMap<String, Object[]> lastSymbolSaveMap = new ConcurrentHashMap<>();
	/** 交易品种当前使用行情源序号 */
	public static ConcurrentHashMap<String, Integer> symbolQuoteSourcePriorityMap = new ConcurrentHashMap<>();


	/** 交易品种报价过滤上一次存储Bid价格的数据 */
	public static ConcurrentHashMap<String, BigDecimal> filterLastSymbolBidMap = new ConcurrentHashMap<>();
	/** 交易品种报价过滤次数 */
	public static ConcurrentHashMap<String, Integer> filterSymbolBidNumMap = new ConcurrentHashMap<>();

}
