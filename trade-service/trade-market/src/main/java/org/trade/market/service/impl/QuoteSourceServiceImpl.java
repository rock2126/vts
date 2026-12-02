/*
 *      Copyright (c) 2018-2028, Chill Zhuang All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the dreamlu.net developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: Chill 庄骞 (smallchill@163.com)
 */
package org.trade.market.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.jsonwebtoken.lang.Assert;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springblade.common.constant.RedisKey;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.SpringUtil;
import org.springblade.system.feign.ISysClient;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.trade.market.conf.StaticCacheInfo;
import org.trade.market.entity.QuoteSourceEntity;
import org.trade.market.enums.QuoteSourceType;
import org.trade.market.enums.UsableStatus;
import org.trade.market.service.IQuoteSourceMarketService;
import org.trade.market.vo.QuoteSourceSubmitVO;
import org.trade.market.vo.QuoteSourceVO;
import org.trade.market.excel.QuoteSourceExcel;
import org.trade.market.mapper.QuoteSourceMapper;
import org.trade.market.service.IQuoteSourceService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.trade.market.vo.SubscribeSymbolVO;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 行情源配置 服务实现类
 *
 * @author BladeX
 * @since 2025-03-31
 */
@Slf4j
@Service
public class QuoteSourceServiceImpl extends ServiceImpl<QuoteSourceMapper, QuoteSourceEntity> implements IQuoteSourceService {

	@Autowired
	private ISysClient sysClient;
	@Autowired
	private BladeRedis bladeRedis;

	@Override
	public IPage<QuoteSourceVO> selectQuoteSourcePage(IPage<QuoteSourceVO> page, QuoteSourceVO quoteSource) {
		return page.setRecords(baseMapper.selectQuoteSourcePage(page, quoteSource));
	}


	@Override
	public List<QuoteSourceExcel> exportQuoteSource(Wrapper<QuoteSourceEntity> queryWrapper) {
		List<QuoteSourceExcel> quoteSourceList = baseMapper.exportQuoteSource(queryWrapper);
		//quoteSourceList.forEach(quoteSource -> {
		//	quoteSource.setTypeName(DictCache.getValue(DictEnum.YES_NO, QuoteSource.getType()));
		//});
		return quoteSourceList;
	}

	/**
	 * 删除行情源配置
	 * @param id
	 * @return
	 */
	@Override
	public Boolean removeDs(Long id) {
		QuoteSourceEntity quoteSource = super.getById(id);
		Assert.notNull(quoteSource, I18nUtil.language("validate.not_null", "quoteSource"));
		Assert.isTrue(quoteSource.getStatus() == UsableStatus.DISABLED, I18nUtil.language("core.market_remove_quote_source_disabled"));
		return super.removeById(id);
	}

	/**
	 * 更新行情源配置
	 * @param quoteSourceSubmit
	 * @return
	 */
	@Override
	@Transactional
	public Boolean updateQuoteSourceConfig(QuoteSourceSubmitVO quoteSourceSubmit) {
		QuoteSourceEntity quoteSource = new QuoteSourceEntity();
		BeanUtils.copyProperties(quoteSourceSubmit, quoteSource);
		quoteSource.setSymbols(org.trade.market.util.QuoteSourceSymbolPaths.normalize(quoteSourceSubmit.getSymbols()));
		if (quoteSourceSubmit.getId() != null) {
			// 行情源code和类型不能修改
			quoteSource.setCode(null);
			quoteSource.setQuoteSourceType(null);
		} else {
			// 默认
			quoteSource.setSort(((int) super.count()) + 1);
			quoteSource.setStatus(UsableStatus.DISABLED);
			// 查询最大的ID
			QueryWrapper<QuoteSourceEntity> maxIdQw = new QueryWrapper<>();
			maxIdQw.orderByDesc("id").last("LIMIT 1");
			QuoteSourceEntity quoteSourceMax = super.getOne(maxIdQw);
			quoteSource.setCode(quoteSourceSubmit.getQuoteSourceType().getCode() + (quoteSourceMax == null ? 1 : quoteSourceMax.getId()+1));
		}
		boolean saveOrUpdate = super.saveOrUpdate(quoteSource);
		if (saveOrUpdate) {
			// 清理并更新缓存
			clearOrUpdateRedisQuoteSource();
			refreshQuoteSourceSubscriptions();
			return true;
		}
		return false;
	}

	/**
	 * 更新状态
	 * @param id
	 * @param status
	 * @return
	 */
	@Override
	@Transactional
	public Boolean updateStatus(Long id, UsableStatus status) {
		QuoteSourceEntity byId = super.getById(id);
		Assert.notNull(byId, I18nUtil.language("validate.not_null","QuoteSource"));
		boolean update = false;
		if (byId.getStatus() != status) {
			QuoteSourceEntity statusUpdate = new QuoteSourceEntity();
			statusUpdate.setId(id);
			statusUpdate.setStatus(status);
			update = super.updateById(statusUpdate);

			if (update) {
				QuoteSourceEntity quoteSource = super.getById(id);

				// 禁用 切换行情源
				if (status == UsableStatus.DISABLED) {
					// 切换行情源
					Enumeration<String> subSymbolKeys = StaticCacheInfo.subscribeSymbolMap.keys();
					while (subSymbolKeys.hasMoreElements()) {
						String quoteSourceSymbol = subSymbolKeys.nextElement();
						if (quoteSourceSymbol.startsWith(quoteSource.getCode() + "-")) {
							List<String> symbolList = StaticCacheInfo.subscribeSymbolMap.get(quoteSourceSymbol);
							for (String symbol : symbolList) {
								// 行情源优先级高的情况下关闭行情源需要重置行情，优先级低不需要切换
								if (StaticCacheInfo.symbolQuoteSourcePriorityMap.get(symbol) != null && StaticCacheInfo.symbolQuoteSourcePriorityMap.get(symbol) >= quoteSource.getSort()) {
									StaticCacheInfo.symbolQuoteSourcePriorityMap.remove(symbol);
									StaticCacheInfo.lastSymbolTimeMap.remove(symbol);
									log.info("{} 行情源关闭切换!", symbol);
								}
							}
						}
					}
				}
				// 清理并更新缓存 注意：要先更新并清理行情源再关闭行情源
				clearOrUpdateRedisQuoteSource();
				refreshQuoteSourceSubscriptions();
				// 关闭行情源
				IQuoteSourceMarketService quoteSourceMarketService = getQuoteSourceMarketService(quoteSource.getQuoteSourceType());
				if (status == UsableStatus.ENABLE) {	// 启用 连接行情源
					quoteSourceMarketService.startConnect(quoteSource.getCode());
				} else if (status == UsableStatus.DISABLED) {	// 禁用 关闭行情源
					quoteSourceMarketService.closeConnect(quoteSource.getCode());
				}
			}
		}
		return update;
	}

	/**
	 * 获取行情源
	 * @param quoteSourceType
	 * @return
	 */
	@Override
	public IQuoteSourceMarketService getQuoteSourceMarketService(QuoteSourceType quoteSourceType) {
		IQuoteSourceMarketService quoteSourceMarketService = null;
		if (quoteSourceType == QuoteSourceType.PRIMEXM) quoteSourceMarketService = SpringUtil.getBean("PrimexmMarketServiceImpl");
		else if (quoteSourceType == QuoteSourceType.MT5) quoteSourceMarketService = SpringUtil.getBean("Mt5MarketServiceImpl");
		else if (quoteSourceType == QuoteSourceType.BINANCE) quoteSourceMarketService = SpringUtil.getBean("BinanceMarketServiceImpl");
		else if (quoteSourceType == QuoteSourceType.ONEZERO) quoteSourceMarketService = SpringUtil.getBean("OnezeroMarketServiceImpl");
		Assert.notNull(quoteSourceMarketService, I18nUtil.language("validate.not_null","IQuoteSourceMarketServiceBean"));
		return quoteSourceMarketService;
	}

	/**
	 * 排序
	 * @param ids
	 * @return
	 */
	@Override
	@Transactional
	public Boolean updateSort(String ids) {
		List<Long> longList = Func.toLongList(ids);
		List<QuoteSourceEntity> quoteSourcePriority = new ArrayList<>();
		for (int i = 0; i < longList.size(); i++) {
			QuoteSourceEntity quoteSource = new QuoteSourceEntity();
			quoteSource.setId(longList.get(i));
			quoteSource.setSort(i+1);
			quoteSourcePriority.add(quoteSource);
		}
		boolean update = super.updateBatchById(quoteSourcePriority);
		if (update) {
			// 清理并更新缓存
			clearOrUpdateRedisQuoteSource();
			refreshQuoteSourceSubscriptions();
			return true;
		}
		return false;
	}

	/**
	 * 查询超时时间
	 * @return
	 */
	@Override
	public Long getTimeout() {
		R<String> paramValue = sysClient.getParamValue("market.quote-source.timeout");
		if (paramValue.isSuccess()) return Long.valueOf(paramValue.getData());
		return null;
	}

	/**
	 * 清理并更新 Redis 中的行情源
	 */
	@Override
	public void clearOrUpdateRedisQuoteSource() {
		// 清理
		bladeRedis.del(RedisKey.MARKET_QUOTE_SOURCE_CONF);

		// 保存
		/** 行情源配置信息 */
		ConcurrentHashMap<String, QuoteSourceEntity> quoteSourceConfigMap = new ConcurrentHashMap<>();
		/** 行情源排序 */
		ConcurrentHashMap<String, Integer> quoteSourcePriorityMap = new ConcurrentHashMap<>();
		/** 行情源启用禁用开关 */
		ConcurrentHashMap<String, Boolean> quoteSourceEnabledMap = new ConcurrentHashMap<>();

//		List<QuoteSourceEntity> quoteSourceList = super.list(new QueryWrapper<QuoteSourceEntity>().eq("status", UsableStatus.ENABLE.getCode()));
		List<QuoteSourceEntity> quoteSourceList = super.list();
		for (QuoteSourceEntity quoteSource : quoteSourceList) {
			// 行情源配置信息
			quoteSourceConfigMap.put(quoteSource.getCode(), quoteSource);
			// 行情源排序
			quoteSourcePriorityMap.put(quoteSource.getCode(), quoteSource.getSort());
			// 行情源启用禁用开关
			quoteSourceEnabledMap.put(quoteSource.getCode(), (quoteSource.getStatus() == UsableStatus.ENABLE ? true : false));

			// 保存 Redis
			bladeRedis.getHashOps().put(RedisKey.MARKET_QUOTE_SOURCE_CONF, quoteSource.getCode(), JSON.toJSONString(quoteSource));
		}

		// 行情源配置信息
		StaticCacheInfo.quoteSourceConfigMap = quoteSourceConfigMap;
		// 行情源排序
		StaticCacheInfo.quoteSourcePriorityMap = quoteSourcePriorityMap;
		// 行情源开关
		StaticCacheInfo.quoteSourceEnabledMap = quoteSourceEnabledMap;

		log.info("清理并更新行情源完成！");
	}

	/**
	 * 清理并更新 Redis 中的行情源订阅交易品种行情信息
	 */
	@Override
	public synchronized void refreshQuoteSourceSubscriptions() {
		// 保存
		List<SubscribeSymbolVO> subscribeSymbolList = baseMapper.subscribeSymbol(null);
		ConcurrentHashMap<String, List<String>> subSymbolMap = new ConcurrentHashMap<>();
		for (SubscribeSymbolVO subscribeSymbol : subscribeSymbolList) {
			String actualSymbol = subscribeSymbol.getSubSymbol();
			QuoteSourceEntity source = StaticCacheInfo.quoteSourceConfigMap.get(subscribeSymbol.getQuoteSourceCode());
			if (source != null && source.getQuoteSourceType() == QuoteSourceType.MT5) {
				actualSymbol = org.trade.market.util.Mt5SymbolResolver.resolve(subscribeSymbol.getSymbol(), actualSymbol,
					Boolean.TRUE.equals(subscribeSymbol.getExplicitMapping()), StaticCacheInfo.quoteSourceSymbolsMap.get(subscribeSymbol.getQuoteSourceCode()));
				if (actualSymbol == null) {
					log.warn("MT5合约缺失或候选不唯一，请配置映射，quoteSource={}, symbol={}", subscribeSymbol.getQuoteSourceCode(), subscribeSymbol.getSymbol());
					continue;
				}
			}
			String quoteSourceSymbol = subscribeSymbol.getQuoteSourceCode() + "-" + actualSymbol;
			List<String> tradeSymbols = subSymbolMap.containsKey(quoteSourceSymbol) ? subSymbolMap.get(quoteSourceSymbol) : new ArrayList<>();
			tradeSymbols.add(subscribeSymbol.getSymbol());
			subSymbolMap.put(quoteSourceSymbol, tradeSymbols);
		}
		// 先构建完整订阅表，再原子替换，避免查询失败或重连时清空在线路由。
		if (subSymbolMap.isEmpty()) bladeRedis.del(RedisKey.MARKET_QUOTE_SOURCE_SUBSCRIBE);
		else {
			String stage = RedisKey.MARKET_QUOTE_SOURCE_SUBSCRIBE + ":stage:" + java.util.UUID.randomUUID();
			try {
				bladeRedis.getHashOps().putAll(stage, subSymbolMap);
				bladeRedis.getRedisTemplate().expire(stage, java.time.Duration.ofMinutes(2));
				String script = "if redis.call('HLEN',KEYS[1]) ~= tonumber(ARGV[1]) then return 0 end "
					+ "redis.call('RENAME',KEYS[1],KEYS[2]); redis.call('PERSIST',KEYS[2]); return 1";
				Long published = bladeRedis.getStringRedisTemplate().execute(
					new org.springframework.data.redis.core.script.DefaultRedisScript<>(script, Long.class),
					java.util.List.of(stage, RedisKey.MARKET_QUOTE_SOURCE_SUBSCRIBE), Integer.toString(subSymbolMap.size()));
				org.springframework.util.Assert.isTrue(Long.valueOf(1).equals(published), "订阅映射发布失败，保留原缓存");
			} finally {
				try { bladeRedis.del(stage); } catch (RuntimeException e) { log.warn("订阅映射临时缓存清理失败，将由TTL清理"); }
			}
		}
		// 订阅品种信息
		StaticCacheInfo.subscribeSymbolMap = subSymbolMap;

		log.info("清理并更新行情源订阅交易品种行情信息完成！");
	}

}
