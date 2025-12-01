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
package org.trade.agent.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.trade.agent.entity.AgentAccountGroupSymbols;
import org.trade.agent.entity.AgentTradeSymbolGroupEntity;
import org.trade.agent.entity.AgentTradeSymbolsEntity;
import org.trade.agent.excel.TradeSymbolGroupExcel;
import org.trade.agent.mapper.AccountGroupSymbolsMapper;
import org.trade.agent.mapper.TradeSymbolGroupMapper;
import org.trade.agent.mapper.TradeSymbolsMapper;
import org.trade.agent.service.ITradeSymbolGroupService;
import org.trade.agent.vo.AgentTradeSymbolGroupVO;

import javax.annotation.Resource;
import java.util.*;

/**
 * 交易品种组 服务实现类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Service
@Slf4j
public class TradeSymbolGroupServiceImpl extends ServiceImpl<TradeSymbolGroupMapper, AgentTradeSymbolGroupEntity> implements ITradeSymbolGroupService {

	@Resource
	private TradeSymbolGroupMapper tradeSymbolGroupMapper;

	@Resource
	private TradeSymbolsMapper tradeSymbolsMapper;

	@Resource
	private AccountGroupSymbolsMapper accountGroupSymbolsMapper;

	@Override
	public IPage<AgentTradeSymbolGroupVO> selectTradeSymbolGroupPage(IPage<AgentTradeSymbolGroupVO> page, AgentTradeSymbolGroupVO tradeSymbolGroup) {
		return page.setRecords(baseMapper.selectTradeSymbolGroupPage(page, tradeSymbolGroup));
	}


	@Override
	public List<TradeSymbolGroupExcel> exportTradeSymbolGroup(Wrapper<AgentTradeSymbolGroupEntity> queryWrapper) {
		List<TradeSymbolGroupExcel> tradeSymbolGroupList = baseMapper.exportTradeSymbolGroup(queryWrapper);
		//tradeSymbolGroupList.forEach(tradeSymbolGroup -> {
		//	tradeSymbolGroup.setTypeName(DictCache.getValue(DictEnum.YES_NO, TradeSymbolGroup.getType()));
		//});
		return tradeSymbolGroupList;
	}

	public List<AgentTradeSymbolGroupVO> getSymbolGroupsWithSymbols(Long accountGroupId) {
		log.info("交易品种树查询");
		// 1. 获取账户组的通配符配置
		List<AgentAccountGroupSymbols> accountGroupSymbolsList = getAccountGroupSymbols(accountGroupId);
		if (CollectionUtils.isEmpty(accountGroupSymbolsList)) {
			return Collections.emptyList();
		}
		// 2. 解析通配符配置，提取交易品种组和特定交易品种
		SymbolConfigData symbolConfigData = parseSymbolConfigs(accountGroupSymbolsList);
		// 3. 查询交易品种组
		List<AgentTradeSymbolGroupEntity> groupEntityList = getTradeSymbolGroups(symbolConfigData.symbolKeys);
		// 4. 组装结果
		return assembleResult(groupEntityList, symbolConfigData.groupSpecificSymbols, symbolConfigData.allSymbolsInGroup);
	}

	// 获取账户组的通配符配置
	private List<AgentAccountGroupSymbols> getAccountGroupSymbols(Long accountGroupId) {
		QueryWrapper<AgentAccountGroupSymbols> symbolsQueryWrapper = new QueryWrapper<>();
		if (accountGroupId.intValue() != -1) {
			symbolsQueryWrapper.eq("account_group_id", accountGroupId);
		}
		symbolsQueryWrapper.eq("is_deleted", 0);
		return accountGroupSymbolsMapper.selectList(symbolsQueryWrapper);
	}

	// 解析通配符配置
	private SymbolConfigData parseSymbolConfigs(List<AgentAccountGroupSymbols> accountGroupSymbolsList) {
		Set<String> symbolKeys = new HashSet<>(); // 存储需要查询的交易品种组名称
		Map<String, List<String>> groupSpecificSymbols = new HashMap<>(); // 存储品种组对应的特定交易品种
		Set<String> allSymbolsInGroup = new HashSet<>(); // 存储需要查询所有交易品种的组名

		for (AgentAccountGroupSymbols accountGroupSymbols : accountGroupSymbolsList) {
			String symbolConfig = accountGroupSymbols.getSymbols();
			if ("*".equals(symbolConfig)) {
				// "*" 代表所有交易品种组
				List<AgentTradeSymbolGroupEntity> allGroups = tradeSymbolGroupMapper.selectList(null);
				if (!CollectionUtils.isEmpty(allGroups)) {
					allGroups.forEach(group -> symbolKeys.add(group.getGroupName()));
				}
			} else if (symbolConfig.contains("/")) {
				String[] parts = symbolConfig.split("/");
				if (parts.length == 2) {
					String groupName = parts[0];
					String specificSymbol = parts[1];
					if ("*".equals(specificSymbol)) {
						// "Forex/*"
						symbolKeys.add(groupName);
						allSymbolsInGroup.add(groupName); // 记录需要查询所有交易品种的组名
					} else {
						// "Forex/btc"
						symbolKeys.add(groupName);
						groupSpecificSymbols.computeIfAbsent(groupName, k -> new ArrayList<>()).add(specificSymbol);
					}
				}
			}
		}
		return new SymbolConfigData(symbolKeys, groupSpecificSymbols, allSymbolsInGroup);
	}

	// 查询交易品种组
	private List<AgentTradeSymbolGroupEntity> getTradeSymbolGroups(Set<String> symbolKeys) {
		if (CollectionUtils.isEmpty(symbolKeys)) {
			return Collections.emptyList();
		}
		QueryWrapper<AgentTradeSymbolGroupEntity> groupQueryWrapper = new QueryWrapper<>();
		groupQueryWrapper.in("group_name", symbolKeys);
		return tradeSymbolGroupMapper.selectList(groupQueryWrapper);
	}

	// 组装结果
	private List<AgentTradeSymbolGroupVO> assembleResult(List<AgentTradeSymbolGroupEntity> groupEntityList,
														 Map<String, List<String>> groupSpecificSymbols,
														 Set<String> allSymbolsInGroup) {
		List<AgentTradeSymbolGroupVO> result = new ArrayList<>();
		for (AgentTradeSymbolGroupEntity groupEntity : groupEntityList) {
			AgentTradeSymbolGroupVO agentTradeSymbolGroupVO = new AgentTradeSymbolGroupVO();
			agentTradeSymbolGroupVO.setParentId(0l);
			BeanUtils.copyProperties(groupEntity, agentTradeSymbolGroupVO);
			List<AgentTradeSymbolsEntity> symbols = getTradeSymbols(groupEntity, groupSpecificSymbols, allSymbolsInGroup);
			agentTradeSymbolGroupVO.setSymbolList(symbols);
			agentTradeSymbolGroupVO.setChildren(new ArrayList<>());
			result.add(agentTradeSymbolGroupVO);
		}
		return result;
	}

	// 获取交易品种
	private List<AgentTradeSymbolsEntity> getTradeSymbols(AgentTradeSymbolGroupEntity groupEntity,
														  Map<String, List<String>> groupSpecificSymbols,
														  Set<String> allSymbolsInGroup) {
		QueryWrapper<AgentTradeSymbolsEntity> symbolQueryWrapper = new QueryWrapper<>();

		if (allSymbolsInGroup.contains(groupEntity.getGroupName())) {
			// 需要查询所有交易品种，清空所有条件，只保留 symbol_group_id
			symbolQueryWrapper.clear();
			symbolQueryWrapper.eq("symbol_group_id", groupEntity.getId());
		} else if (groupSpecificSymbols.containsKey(groupEntity.getGroupName())) {
			symbolQueryWrapper.eq("symbol_group_id", groupEntity.getId()); // 确保有 symbol_group_id 条件
			List<String> specificSymbols = groupSpecificSymbols.get(groupEntity.getGroupName());
			if (!CollectionUtils.isEmpty(specificSymbols)) {
				symbolQueryWrapper.in("symbol", specificSymbols);
			} else {
				return Collections.emptyList(); // 没有指定特定交易品种，则返回空列表
			}
		} else {
			return Collections.emptyList(); // 没有匹配的配置，返回空列表
		}
		symbolQueryWrapper.eq("is_deleted",0);
		return tradeSymbolsMapper.selectList(symbolQueryWrapper);
	}

	// 辅助类，用于封装解析后的通配符数据
	private static class SymbolConfigData {
		Set<String> symbolKeys;
		Map<String, List<String>> groupSpecificSymbols;
		Set<String> allSymbolsInGroup; // 新增

		public SymbolConfigData(Set<String> symbolKeys, Map<String, List<String>> groupSpecificSymbols, Set<String> allSymbolsInGroup) {
			this.symbolKeys = symbolKeys;
			this.groupSpecificSymbols = groupSpecificSymbols;
			this.allSymbolsInGroup = allSymbolsInGroup;
		}
	}
}
