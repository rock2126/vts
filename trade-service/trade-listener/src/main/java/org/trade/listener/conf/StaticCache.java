package org.trade.listener.conf;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springblade.common.constant.RedisKey;
import org.trade.core.entity.AccountEntity;
import org.trade.core.entity.AccountGroupEntity;
import org.trade.core.entity.BagOrderEntity;
import org.trade.core.enums.MarginType;
import org.trade.listener.service.IOrderService;

import java.math.BigDecimal;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 静态资源缓存
 */
@Slf4j
@Configuration
public class StaticCache {

	@Autowired
	private IOrderService orderService;

	/** 持仓订单 */
	public static ConcurrentHashMap<String, ConcurrentHashMap<Object, Object>> bagOrderMap = new ConcurrentHashMap<>();
	/** 交易账号订单盈亏 [全仓] */
	public static ConcurrentHashMap<String, ConcurrentHashMap<Object, Object>> accountCrossProfitMap = new ConcurrentHashMap<>();
	/** 交易账号订单盈亏 [逐仓] */
	public static ConcurrentHashMap<String, ConcurrentHashMap<Object, Object>> accountIsolatedProfitMap = new ConcurrentHashMap<>();
	/** 交易账号高风险 [全仓] */
	public static ConcurrentHashMap<Long, BigDecimal> accountCrossHighMap = new ConcurrentHashMap<>();
	/** 交易账号订单高风险 [逐仓] */
	public static ConcurrentHashMap<Long, BigDecimal> accountIsolatedHighMap = new ConcurrentHashMap<>();
	/** 交易账号 */
	public static ConcurrentHashMap<Long, AccountEntity> accountMap = new ConcurrentHashMap<>();
	/** 交易账号组 */
	public static ConcurrentHashMap<Long, AccountGroupEntity> accountGroupMap = new ConcurrentHashMap<>();

	/** 启动初始化数据 */
	@EventListener(ApplicationReadyEvent.class)
 	private void initStaticCache () {
		orderService.bagOrderStaticInit();
	}

	/** 更新交易账号订单盈亏 [全仓] */
	public static void updateCrossValue(String outerKey, String innerKey, BigDecimal increment) {
		accountCrossProfitMap.computeIfPresent(outerKey, (key, innerMap) -> {
			innerMap.compute(innerKey, (keyInner, count) -> {
				if (count == null) {
					return null; // 如果不存在，则不更新，返回null即可
				}
				return increment; // 存在则更新
			});
			return innerMap; // 返回更新后的内层Map
		});
	}

	/** 更新交易账号订单盈亏 [逐仓] */
	public static void updateIsolatedValue(String outerKey, String innerKey, BigDecimal increment) {
		accountIsolatedProfitMap.computeIfPresent(outerKey, (key, innerMap) -> {
			innerMap.compute(innerKey, (keyInner, count) -> {
				if (count == null) {
					return null; // 如果不存在，则不更新，返回null即可
				}
				return increment; // 存在则更新
			});
			return innerMap; // 返回更新后的内层Map
		});
	}

	/** 获取全仓持仓订单盈亏 */
	public static BigDecimal getBagOrderCrossProfit(String redisKey, String hashKey) {
		if (accountCrossProfitMap.containsKey(redisKey)) {
			ConcurrentHashMap<Object, Object> accountBagOrderMap = accountCrossProfitMap.get(redisKey);
			if (accountBagOrderMap.containsKey(hashKey) && accountBagOrderMap.get(hashKey) instanceof BigDecimal)
				return (BigDecimal) accountBagOrderMap.get(hashKey);
		}
		return null;
	}

	/** 获取逐仓持仓订单盈亏 */
	public static BigDecimal getBagOrderIsolatedProfit(String redisKey, String hashKey) {
		if (accountIsolatedProfitMap.containsKey(redisKey)) {
			ConcurrentHashMap<Object, Object> accountBagOrderMap = accountIsolatedProfitMap.get(redisKey);
			if (accountBagOrderMap.containsKey(hashKey) && accountBagOrderMap.get(hashKey) instanceof BigDecimal)
				return (BigDecimal) accountBagOrderMap.get(hashKey);
		}
		return null;
	}

	/** 获取持仓订单 */
	public static BagOrderEntity getBagOrder(String redisKey, String hashKey) {
		if (bagOrderMap.containsKey(redisKey)) {
			ConcurrentHashMap<Object, Object> symbolBagOrderMap = bagOrderMap.get(redisKey);
			if (symbolBagOrderMap.containsKey(hashKey) && symbolBagOrderMap.get(hashKey) instanceof BagOrderEntity)
				return (BagOrderEntity) symbolBagOrderMap.get(hashKey);
		}
		return null;
	}

	/** 新增(更新)持仓订单 TODO 线程安全 */
	public static void updateBagOrder(String redisKey, String hashKey, String bagOrder) {
		BagOrderEntity bagOrderEntity = JSONObject.parseObject(bagOrder, BagOrderEntity.class);
		// 1、更新 bagOrderMap
		bagOrderMap.compute(redisKey, (key, innerMap) -> {
			if (innerMap == null) innerMap = new ConcurrentHashMap<>();
			innerMap.put(hashKey, bagOrderEntity);
			return innerMap; // 返回更新后的内层Map
		});
		// 2、更新 accountCrossProfitMap 或 accountIsolatedProfitMap
		String bagOrderKey = bagOrderEntity.getSymbol() + ":" + bagOrderEntity.getAccountGroupId() + ":" + bagOrderEntity.getId();
		if (bagOrderEntity.getMarginType() == MarginType.CROSS_MARGIN) {
			String crossKey = RedisKey.BAG_ORDER_CROSS + ":" + bagOrderEntity.getTradeAccountId();
			accountCrossProfitMap.compute(crossKey, (key, innerMap) -> {
				if (innerMap == null) innerMap = new ConcurrentHashMap<>();
				if (!innerMap.containsKey(bagOrderKey)) innerMap.put(bagOrderKey, BigDecimal.ZERO);
				return innerMap; // 返回更新后的内层Map
			});
		} else if(bagOrderEntity.getMarginType() == MarginType.ISOLATED_MARGIN) {
			String isolatedKey = RedisKey.BAG_ORDER_ISOLATED + ":" + bagOrderEntity.getTradeAccountId();
			accountIsolatedProfitMap.compute(isolatedKey, (key, innerMap) -> {
				if (innerMap == null) innerMap = new ConcurrentHashMap<>();
				if (!innerMap.containsKey(bagOrderKey)) innerMap.put(bagOrderKey, BigDecimal.ZERO);
				return innerMap; // 返回更新后的内层Map
			});
		}
	}

	/** 移除持仓订单 TODO 线程安全 */
	public static void removeBagOrder(String redisKey, String hashKey, MarginType marginType, Long tradeAccountId) {
		// 1、移除 bagOrderMap
		bagOrderMap.computeIfPresent(redisKey, (key, innerMap) -> {
			innerMap.computeIfPresent(hashKey, (keyInner, count) -> {
				return null; // 存在则返回null进行删除
			});
			return innerMap.isEmpty() ? null : innerMap; // 返回更新后的内层Map
		});
		// 2、移除 accountCrossProfitMap 或 accountIsolatedProfitMap
		String[] keySplit = redisKey.split(":");
		String profitKey = "";
		String bagOrderKey = keySplit[keySplit.length-2] + ":" + keySplit[keySplit.length-1] + ":" + hashKey;
		if (marginType == MarginType.CROSS_MARGIN) {
			profitKey = RedisKey.BAG_ORDER_CROSS + ":" + tradeAccountId;
			accountCrossProfitMap.computeIfPresent(profitKey, (key, innerMap) -> {
				innerMap.computeIfPresent(bagOrderKey, (keyInner, count) -> {
					return null; // 存在则返回null进行删除
				});
				return innerMap.isEmpty() ? null : innerMap; // 返回更新后的内层Map
			});
			// 3、移除逐仓高风险用户
			accountCrossHighMap.remove(tradeAccountId);
		} else if(marginType == MarginType.ISOLATED_MARGIN) {
			profitKey = RedisKey.BAG_ORDER_ISOLATED + ":" + tradeAccountId;
			accountIsolatedProfitMap.compute(profitKey, (key, innerMap) -> {
				innerMap.computeIfPresent(bagOrderKey, (keyInner, count) -> {
					return null; // 存在则返回null进行删除
				});
				return innerMap.isEmpty() ? null : innerMap; // 返回更新后的内层Map
			});
			// 3、移除逐仓高风险订单
			accountIsolatedHighMap.remove(Long.valueOf(hashKey));
		}
		log.info("移除 bagOrderMap：{}, {}. accountProfitMap：{}, {}.", redisKey, hashKey, profitKey, bagOrderKey);
	}

	/** 移除交易账户 */
	public static void removeAccount(Long accountId) {
		accountMap.remove(accountId);
	}

	/** 移除交易账户组 */
	public static void removeAccountGroup(Long accountGroupId) {
		accountGroupMap.remove(accountGroupId);
	}
}
