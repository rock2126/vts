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
import org.trade.market.entity.DatasourceEntity;
import org.trade.market.enums.MarketDsEnum;
import org.trade.market.enums.UsableStatus;
import org.trade.market.service.IDsMarketService;
import org.trade.market.vo.DatasourceSubmitVO;
import org.trade.market.vo.DatasourceVO;
import org.trade.market.excel.DatasourceExcel;
import org.trade.market.mapper.DatasourceMapper;
import org.trade.market.service.IDatasourceService;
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
public class DatasourceServiceImpl extends ServiceImpl<DatasourceMapper, DatasourceEntity> implements IDatasourceService {

	@Autowired
	private ISysClient sysClient;
	@Autowired
	private BladeRedis bladeRedis;

	@Override
	public IPage<DatasourceVO> selectDatasourcePage(IPage<DatasourceVO> page, DatasourceVO datasource) {
		return page.setRecords(baseMapper.selectDatasourcePage(page, datasource));
	}


	@Override
	public List<DatasourceExcel> exportDatasource(Wrapper<DatasourceEntity> queryWrapper) {
		List<DatasourceExcel> datasourceList = baseMapper.exportDatasource(queryWrapper);
		//datasourceList.forEach(datasource -> {
		//	datasource.setTypeName(DictCache.getValue(DictEnum.YES_NO, Datasource.getType()));
		//});
		return datasourceList;
	}

	/**
	 * 删除行情源配置
	 * @param id
	 * @return
	 */
	@Override
	public Boolean removeDs(Long id) {
		DatasourceEntity datasource = super.getById(id);
		Assert.notNull(datasource, I18nUtil.language("validate.not_null", "datasource"));
		Assert.isTrue(datasource.getStatus() == UsableStatus.DISABLED, I18nUtil.language("core.market_remove_datasource_disabled"));
		return super.removeById(id);
	}

	/**
	 * 更新行情源配置
	 * @param datasourceSubmit
	 * @return
	 */
	@Override
	@Transactional
	public Boolean updateDsConf(DatasourceSubmitVO datasourceSubmit) {
		DatasourceEntity datasource = new DatasourceEntity();
		BeanUtils.copyProperties(datasourceSubmit, datasource);
		datasource.setSymbols(org.trade.market.util.DatasourceSymbolPaths.normalize(datasourceSubmit.getSymbols()));
		if (datasourceSubmit.getId() != null) {
			// 行情源code和类型不能修改
			datasource.setCode(null);
			datasource.setDsType(null);
		} else {
			// 默认
			datasource.setSort(((int) super.count()) + 1);
			datasource.setStatus(UsableStatus.DISABLED);
			// 查询最大的ID
			QueryWrapper<DatasourceEntity> maxIdQw = new QueryWrapper<>();
			maxIdQw.orderByDesc("id").last("LIMIT 1");
			DatasourceEntity datasourceMax = super.getOne(maxIdQw);
			datasource.setCode(datasourceSubmit.getDsType().getCode() + (datasourceMax == null ? 1 : datasourceMax.getId()+1));
		}
		boolean saveOrUpdate = super.saveOrUpdate(datasource);
		if (saveOrUpdate) {
			// 清理并更新缓存
			clearOrUpdateRedisDatasource();
			clearOrUpdateRedisDsSubSymbol();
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
		DatasourceEntity byId = super.getById(id);
		Assert.notNull(byId, I18nUtil.language("validate.not_null","Datasource"));
		boolean update = false;
		if (byId.getStatus() != status) {
			DatasourceEntity datasource = new DatasourceEntity();
			datasource.setId(id);
			datasource.setStatus(status);
			update = super.updateById(datasource);

			if (update) {
				DatasourceEntity ds = super.getById(id);

				// 禁用 切换行情源
				if (status == UsableStatus.DISABLED) {
					// 切换行情源
					Enumeration<String> subSymbolKeys = StaticCacheInfo.subscribeSymbolMap.keys();
					while (subSymbolKeys.hasMoreElements()) {
						String datasourceSymbol = subSymbolKeys.nextElement();
						if (datasourceSymbol.startsWith(ds.getCode() + "-")) {
							List<String> symbolList = StaticCacheInfo.subscribeSymbolMap.get(datasourceSymbol);
							for (String symbol : symbolList) {
								// 行情源优先级高的情况下关闭行情源需要重置行情，优先级低不需要切换
								if (StaticCacheInfo.symbolDsSortMap.get(symbol) != null && StaticCacheInfo.symbolDsSortMap.get(symbol) >= ds.getSort()) {
									StaticCacheInfo.symbolDsSortMap.remove(symbol);
									StaticCacheInfo.lastSymbolTimeMap.remove(symbol);
									log.info("{} 行情源关闭切换!", symbol);
								}
							}
						}
					}
				}
				// 清理并更新缓存 注意：要先更新并清理行情源再关闭行情源
				clearOrUpdateRedisDatasource();
				clearOrUpdateRedisDsSubSymbol();
				// 关闭行情源
				IDsMarketService dsMarketService = getDsMarketService(ds.getDsType());
				if (status == UsableStatus.ENABLE) {	// 启用 连接行情源
					dsMarketService.startConnect(ds.getCode());
				} else if (status == UsableStatus.DISABLED) {	// 禁用 关闭行情源
					dsMarketService.closeConnect(ds.getCode());
				}
			}
		}
		return update;
	}

	/**
	 * 获取行情源
	 * @param marketDs
	 * @return
	 */
	@Override
	public IDsMarketService getDsMarketService(MarketDsEnum marketDs) {
		IDsMarketService dsMarketService = null;
		if (marketDs == MarketDsEnum.PRIMEXM) dsMarketService = SpringUtil.getBean("PrimexmMarketServiceImpl");
		else if (marketDs == MarketDsEnum.MT5) dsMarketService = SpringUtil.getBean("Mt5MarketServiceImpl");
		else if (marketDs == MarketDsEnum.BINANCE) dsMarketService = SpringUtil.getBean("BinanceMarketServiceImpl");
		else if (marketDs == MarketDsEnum.ONEZERO) dsMarketService = SpringUtil.getBean("OnezeroMarketServiceImpl");
		Assert.notNull(dsMarketService, I18nUtil.language("validate.not_null","IDsMarketServiceBean"));
		return dsMarketService;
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
		List<DatasourceEntity> dsSort = new ArrayList<>();
		for (int i = 0; i < longList.size(); i++) {
			DatasourceEntity datasource = new DatasourceEntity();
			datasource.setId(longList.get(i));
			datasource.setSort(i+1);
			dsSort.add(datasource);
		}
		boolean update = super.updateBatchById(dsSort);
		if (update) {
			// 清理并更新缓存
			clearOrUpdateRedisDatasource();
			clearOrUpdateRedisDsSubSymbol();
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
		R<String> paramValue = sysClient.getParamValue("market.datasource.timeout");
		if (paramValue.isSuccess()) return Long.valueOf(paramValue.getData());
		return null;
	}

	/**
	 * 清理并更新 Redis 中的行情源
	 */
	@Override
	public void clearOrUpdateRedisDatasource() {
		// 清理
		bladeRedis.del(RedisKey.MARKET_DATASOURCE_CONF);

		// 保存
		/** 行情源配置信息 */
		ConcurrentHashMap<String, DatasourceEntity> dsConfMap = new ConcurrentHashMap<>();
		/** 行情源排序 */
		ConcurrentHashMap<String, Integer> dsSortMap = new ConcurrentHashMap<>();
		/** 行情源启用禁用开关 */
		ConcurrentHashMap<String, Boolean> dsOnOffMap = new ConcurrentHashMap<>();

//		List<DatasourceEntity> datasourceList = super.list(new QueryWrapper<DatasourceEntity>().eq("status", UsableStatus.ENABLE.getCode()));
		List<DatasourceEntity> datasourceList = super.list();
		for (DatasourceEntity datasource : datasourceList) {
			// 行情源配置信息
			dsConfMap.put(datasource.getCode(), datasource);
			// 行情源排序
			dsSortMap.put(datasource.getCode(), datasource.getSort());
			// 行情源启用禁用开关
			dsOnOffMap.put(datasource.getCode(), (datasource.getStatus() == UsableStatus.ENABLE ? true : false));

			// 保存 Redis
			bladeRedis.getHashOps().put(RedisKey.MARKET_DATASOURCE_CONF, datasource.getCode(), JSON.toJSONString(datasource));
		}

		// 行情源配置信息
		StaticCacheInfo.dsConfMap = dsConfMap;
		// 行情源排序
		StaticCacheInfo.dsSortMap = dsSortMap;
		// 行情源开关
		StaticCacheInfo.dsOnOffMap = dsOnOffMap;

		log.info("清理并更新行情源完成！");
	}

	/**
	 * 清理并更新 Redis 中的行情源订阅交易品种行情信息
	 */
	@Override
	public synchronized void clearOrUpdateRedisDsSubSymbol() {
		// 保存
		List<SubscribeSymbolVO> subscribeSymbolList = baseMapper.subscribeSymbol(null);
		ConcurrentHashMap<String, List<String>> subSymbolMap = new ConcurrentHashMap<>();
		for (SubscribeSymbolVO subscribeSymbol : subscribeSymbolList) {
			String actualSymbol = subscribeSymbol.getSubSymbol();
			DatasourceEntity source = StaticCacheInfo.dsConfMap.get(subscribeSymbol.getDatasource());
			if (source != null && source.getDsType() == MarketDsEnum.MT5) {
				actualSymbol = org.trade.market.util.Mt5SymbolResolver.resolve(subscribeSymbol.getSymbol(), actualSymbol,
					Boolean.TRUE.equals(subscribeSymbol.getExplicitMapping()), StaticCacheInfo.dsSymbolListMap.get(subscribeSymbol.getDatasource()));
				if (actualSymbol == null) {
					log.warn("MT5合约缺失或候选不唯一，请配置映射，datasource={}, symbol={}", subscribeSymbol.getDatasource(), subscribeSymbol.getSymbol());
					continue;
				}
			}
			String dsSymbol = subscribeSymbol.getDatasource() + "-" + actualSymbol;
			List<String> tradeSymbols = subSymbolMap.containsKey(dsSymbol) ? subSymbolMap.get(dsSymbol) : new ArrayList<>();
			tradeSymbols.add(subscribeSymbol.getSymbol());
			subSymbolMap.put(dsSymbol, tradeSymbols);
		}
		// 先构建完整订阅表，再原子替换，避免查询失败或重连时清空在线路由。
		if (subSymbolMap.isEmpty()) bladeRedis.del(RedisKey.MARKET_DATASOURCE_SUBSCRIBE);
		else {
			String stage = RedisKey.MARKET_DATASOURCE_SUBSCRIBE + ":stage:" + java.util.UUID.randomUUID();
			try {
				bladeRedis.getHashOps().putAll(stage, subSymbolMap);
				bladeRedis.getRedisTemplate().expire(stage, java.time.Duration.ofMinutes(2));
				String script = "if redis.call('HLEN',KEYS[1]) ~= tonumber(ARGV[1]) then return 0 end "
					+ "redis.call('RENAME',KEYS[1],KEYS[2]); redis.call('PERSIST',KEYS[2]); return 1";
				Long published = bladeRedis.getStringRedisTemplate().execute(
					new org.springframework.data.redis.core.script.DefaultRedisScript<>(script, Long.class),
					java.util.List.of(stage, RedisKey.MARKET_DATASOURCE_SUBSCRIBE), Integer.toString(subSymbolMap.size()));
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
