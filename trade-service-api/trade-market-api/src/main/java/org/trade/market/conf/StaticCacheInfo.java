package org.trade.market.conf;

import io.swagger.models.auth.In;
import org.trade.market.entity.DatasourceEntity;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 静态缓存信息
 */
public class StaticCacheInfo {

	/** TODO trade-market 行情中心配置同步 */
	/** 行情源配置信息 */
	public static ConcurrentHashMap<String, DatasourceEntity> dsConfMap = new ConcurrentHashMap<>();
	/** 行情源排序 */
	public static ConcurrentHashMap<String, Integer> dsSortMap = new ConcurrentHashMap<>();
	/** 行情源启用禁用开关 */
	public static ConcurrentHashMap<String, Boolean> dsOnOffMap = new ConcurrentHashMap<>();


	/** TODO trade-core 交易核心配置同步 */
	/** 订阅品种信息 */
	public static ConcurrentHashMap<String, List<String>> subscribeSymbolMap = new ConcurrentHashMap<>();
	/** 交易品种配置信息 */
	public static ConcurrentHashMap<Object, Object> tradeSymbolConfMap = new ConcurrentHashMap<>();
	/** 交易账户组配置信息 */
	public static ConcurrentHashMap<Object, Object> tradeAccountGroupConfMap = new ConcurrentHashMap<>();
	/** 品种交易时间与假期开关 */
	public static ConcurrentHashMap<String, Boolean> priceTimeOnOffMap = new ConcurrentHashMap<>();


	/** TODO trade-market 行情中心推送价格监听 */
	/** 行情源品种上一次接收的报价 */
	public static ConcurrentHashMap<String, String> lastDsPriceMap = new ConcurrentHashMap<>();
	/** 交易品种上一次推送价格的时间 */
	public static ConcurrentHashMap<String, Long> lastSymbolTimeMap = new ConcurrentHashMap<>();
	/** 交易品种上一次存储价格的数据 */
	public static ConcurrentHashMap<String, Object[]> lastSymbolSaveMap = new ConcurrentHashMap<>();
	/** 交易品种当前使用行情源序号 */
	public static ConcurrentHashMap<String, Integer> symbolDsSortMap = new ConcurrentHashMap<>();


	/** TODO trade-market 行情中心报价过滤 */
	/** 交易品种报价过滤上一次存储Bid价格的数据 */
	public static ConcurrentHashMap<String, BigDecimal> filterLastSymbolBidMap = new ConcurrentHashMap<>();
	/** 交易品种报价过滤次数 */
	public static ConcurrentHashMap<String, Integer> filterSymbolBidNumMap = new ConcurrentHashMap<>();

}
