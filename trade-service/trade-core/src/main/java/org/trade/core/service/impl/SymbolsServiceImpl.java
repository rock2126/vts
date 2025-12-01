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
package org.trade.core.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.jsonwebtoken.lang.Assert;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.redis.cache.BladeRedis;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springblade.common.constant.RedisKey;
import org.trade.core.entity.*;
import org.trade.core.mapper.BagOrderMapper;
import org.trade.core.mapper.OrdersMapper;
import org.trade.core.mapper.SymbolsMapper;
import org.trade.core.service.ISymbolConfService;
import org.trade.core.service.ISymbolGroupService;
import org.trade.core.service.ISymbolsService;
import org.trade.core.serviceUtils.ICacheService;
import org.trade.core.vo.page.SymbolsPageVO;
import org.trade.core.vo.save.SymbolAndConfAddVO;
import org.trade.core.vo.save.SymbolAndConfUpdateVO;
import org.trade.core.vo.search.SymbolsSearchVO;

import java.util.List;

/**
 * 交易品种 服务实现类
 *
 * @author trade
 * @since 2024-04-24
 */
@Slf4j
@Service
public class SymbolsServiceImpl extends ServiceImpl<SymbolsMapper, SymbolsEntity> implements ISymbolsService {

	@Autowired
	private BladeRedis bladeRedis;
	@Autowired
	private ICacheService cacheService;
	@Autowired
	private ISymbolConfService symbolConfService;
	@Autowired
	private ISymbolGroupService symbolGroupService;
	@Autowired
	private OrdersMapper ordersMapper;
	@Autowired
	private BagOrderMapper bagOrderMapper;

	@Override
	public SymbolsEntity getSymbol(String symbol) {
		String symbolStr = cacheService.cacheSymbol(symbol);
		SymbolsEntity symbols = JSON.parseObject(symbolStr, SymbolsEntity.class);
		return symbols;
	}

	@Transactional
	@Override
	public Boolean addSymbolAndConf(SymbolAndConfAddVO symbolAndConfAdd) {
		// 判断品种名称是否重复添加
		QueryWrapper<SymbolsEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("symbol", symbolAndConfAdd.getSymbol());
		queryWrapper.eq("is_deleted", 0);
		long count = super.count(queryWrapper);
		Assert.isTrue(count == 0, I18nUtil.language("core.symbol_repeat_add"));

		// 保存配置
		SymbolConfEntity symbolConf = new SymbolConfEntity();
		BeanUtils.copyProperties(symbolAndConfAdd, symbolConf);
		Assert.isTrue(symbolConfService.saveOrUpdate(symbolConf), I18nUtil.language("return.save_fail"));

		// 保存品种
		SymbolsEntity symbols = new SymbolsEntity();
		BeanUtils.copyProperties(symbolAndConfAdd, symbols);
		if (symbols.getSubSymbol().equals("")) symbols.setSubSymbol(null);
		symbols.setSymbolConfId(symbolConf.getId());
		return super.saveOrUpdate(symbols);
	}

	@Transactional
	@Override
	public Boolean updateSymbolAndConf(SymbolAndConfUpdateVO symbolAndConfUpdate) {
		SymbolsEntity symbols = super.getById(symbolAndConfUpdate.getId());
		Assert.notNull(symbols, I18nUtil.language("validate.not_null", "symbols"));

		// 交易品种重复校验
		QueryWrapper<SymbolsEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.ne("id", symbolAndConfUpdate.getId());
		queryWrapper.eq("symbol", symbolAndConfUpdate.getSymbol());
		queryWrapper.eq("is_deleted", 0);
		long count = super.count(queryWrapper);
		Assert.isTrue(count == 0, I18nUtil.language("core.symbol_already_exists"));

		// 判断品种是否存在订单，存在订单则交易品种名称不可以修改
		QueryWrapper<OrdersEntity> ordersQueryWrapper = new QueryWrapper<>();
		ordersQueryWrapper.eq("symbol", symbols.getSymbol());
		long ordersCount = ordersMapper.selectCount(ordersQueryWrapper);
		QueryWrapper<BagOrderEntity> bagOrderQueryWrapper = new QueryWrapper<>();
		bagOrderQueryWrapper.eq("symbol", symbols.getSymbol());
		long bagOrderCount = bagOrderMapper.selectCount(bagOrderQueryWrapper);
		Assert.isTrue((!symbolAndConfUpdate.getSymbol().equals(symbols.getSymbol()) && ordersCount == 0 && bagOrderCount == 0)
			|| symbolAndConfUpdate.getSymbol().equals(symbols.getSymbol()), I18nUtil.language("core.order_cannot_update_symbol"));

		// 保存品种
		Long symbolConfId = symbols.getSymbolConfId();
		BeanUtils.copyProperties(symbolAndConfUpdate, symbols);
		if (symbols.getSubSymbol() == null || symbols.getSubSymbol().equals("")) {
			baseMapper.updateSubSymbolNull(symbols.getId());
			symbols.setSubSymbol(null);
		}
		Assert.isTrue(super.saveOrUpdate(symbols), I18nUtil.language("return.save_fail"));

		// 保存配置
		SymbolConfEntity symbolConf = symbolConfService.getById(symbolConfId);
		Assert.notNull(symbolConf, I18nUtil.language("validate.not_null", "symbolConf"));
		BeanUtils.copyProperties(symbolAndConfUpdate, symbolConf);
		symbolConf.setId(symbolConfId);
		Assert.isTrue(symbolConfService.saveOrUpdate(symbolConf), I18nUtil.language("return.save_fail"));

		return true;
	}

	@Transactional
	@Override
	public Boolean removeSymbolAndConf(Long id) {
		SymbolsEntity symbols = super.getById(id);
		Assert.notNull(symbols, I18nUtil.language("validate.not_null", "symbols"));

		// 判断品种是否存在订单，存在订单则交易品种名称不可以修改
		QueryWrapper<OrdersEntity> ordersQueryWrapper = new QueryWrapper<>();
		ordersQueryWrapper.eq("symbol", symbols.getSymbol());
		long ordersCount = ordersMapper.selectCount(ordersQueryWrapper);
		QueryWrapper<BagOrderEntity> bagOrderQueryWrapper = new QueryWrapper<>();
		bagOrderQueryWrapper.eq("symbol", symbols.getSymbol());
		long bagOrderCount = bagOrderMapper.selectCount(bagOrderQueryWrapper);
		Assert.isTrue(ordersCount == 0 && bagOrderCount == 0, I18nUtil.language("core.order_cannot_delete_symbol"));

		// 物理删除
		SymbolConfEntity symbolConf = symbolConfService.getById(symbols.getSymbolConfId());
		if (symbolConf != null) {
			boolean removeConf = symbolConfService.removeById(symbols.getSymbolConfId());
			Assert.isTrue(removeConf, I18nUtil.language("return.delete_fail"));
		}
		boolean remove = super.removeById(symbols.getId());
		Assert.isTrue(remove, I18nUtil.language("return.delete_fail"));
		if (remove) bladeRedis.del(RedisKey.SYMBOL_INFO + "::" + symbols.getSymbol());
		return remove;
	}

	@Override
	public IPage<SymbolsPageVO> selectSymbolsPage(IPage<SymbolsPageVO> page, SymbolsSearchVO symbolsSearchVO) {
		return page.setRecords(baseMapper.selectSymbolsPage(page, symbolsSearchVO));
	}

	/**
	 * 交易品种树
	 * @return
	 */
	@Override
	public JSONArray symbolTree() {
		// 交易品种组
		List<SymbolGroupEntity> symbolGroupList = symbolGroupService.list();
		// 交易品种
		QueryWrapper<SymbolsEntity> symbolsQW = new QueryWrapper<>();
		symbolsQW.select("id", "symbol", "alias", "symbol_group_id", "img_url");
		symbolsQW.eq("is_deleted", 0);
		List<SymbolsEntity> symbolList = super.list(symbolsQW);

		return getTreeList(symbolGroupList, symbolList, 0L, "");
	}

	// 交易品种树
	public JSONArray getTreeList(List<SymbolGroupEntity> symbolGroupListSource, List<SymbolsEntity> symbolListSource, Long parentId, String parentPath) {
		List<SymbolGroupEntity> symbolGroupList = JSONArray.parseArray(JSON.toJSONString(symbolGroupListSource), SymbolGroupEntity.class);
		List<SymbolsEntity> symbolList = JSONArray.parseArray(JSON.toJSONString(symbolListSource), SymbolsEntity.class);

		JSONArray addChild = new JSONArray();
		if (symbolGroupList != null) {
			for (SymbolGroupEntity symbolGroup : symbolGroupList) {
				if (parentId.equals(symbolGroup.getParentId())) {
					JSONObject jsonNode = new JSONObject();
					jsonNode.put("id", String.valueOf(symbolGroup.getId()));
					jsonNode.put("title", symbolGroup.getGroupName());
					jsonNode.put("parentId", String.valueOf(parentId));
					jsonNode.put("path", parentPath + "/" + symbolGroup.getGroupName());
					jsonNode.put("isSymbol", false);
					// 子集
					JSONArray nextChilds = getTreeList(symbolGroupList, symbolList, symbolGroup.getId(), jsonNode.getString("path"));
					jsonNode.put("children", nextChilds);
					// 加入列表
					addChild.add(jsonNode);
				}
			}
		}
		// 交易品种集
		if (symbolList != null) {
			for (SymbolsEntity symbol: symbolList) {
				if (parentId.equals(symbol.getSymbolGroupId())) {
					JSONObject symbolNode = new JSONObject();
					symbolNode.put("id", String.valueOf(symbol.getId()));
					symbolNode.put("title", symbol.getSymbol());
					symbolNode.put("parentId", String.valueOf(parentId));
					symbolNode.put("path", parentPath + "/" + symbol.getSymbol());
					symbolNode.put("iconUrl", symbol.getImgUrl());
					symbolNode.put("isSymbol", true);
					addChild.add(symbolNode);
				}
			}
		}
		return addChild;
	}

}
