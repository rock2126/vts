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

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.util.CollectionUtils;
import org.trade.agent.entity.CommonMultiLevelConfigEntity;
import org.trade.agent.entity.MultiLevelConfigEntity;
import org.trade.agent.entity.UsersEntity;
import org.trade.agent.service.ICommissionRecordsService;
import org.trade.agent.service.ICommonMultiLevelConfigService;
import org.trade.agent.service.IUsersService;
import org.trade.agent.vo.CommonMultiLevelConfigVO;
import org.trade.agent.vo.MultiLevelConfigVO;
import org.trade.agent.excel.MultiLevelConfigExcel;
import org.trade.agent.mapper.MultiLevelConfigMapper;
import org.trade.agent.service.IMultiLevelConfigService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.base.BaseServiceImpl;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 代理商多层级配置表 服务实现类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Service
public class MultiLevelConfigServiceImpl extends ServiceImpl<MultiLevelConfigMapper, MultiLevelConfigEntity> implements IMultiLevelConfigService {

	@Resource
	private ICommonMultiLevelConfigService commonMultiLevelConfigService;

	@Resource
	@Lazy
	private IUsersService usersService;

	@Override
	public IPage<MultiLevelConfigVO> selectMultiLevelConfigPage(IPage<MultiLevelConfigVO> page, MultiLevelConfigVO multiLevelConfig) {
		return page.setRecords(baseMapper.selectMultiLevelConfigPage(page, multiLevelConfig));
	}


	@Override
	public List<MultiLevelConfigExcel> exportMultiLevelConfig(Wrapper<MultiLevelConfigEntity> queryWrapper) {
		List<MultiLevelConfigExcel> multiLevelConfigList = baseMapper.exportMultiLevelConfig(queryWrapper);
		//multiLevelConfigList.forEach(multiLevelConfig -> {
		//	multiLevelConfig.setTypeName(DictCache.getValue(DictEnum.YES_NO, MultiLevelConfig.getType()));
		//});
		return multiLevelConfigList;
	}

	@Override
	public List<CommonMultiLevelConfigVO> multiLevelConfigList(Long agentId) {
		List<CommonMultiLevelConfigVO> voList = new ArrayList<>();
		if (null != agentId) {
			//代理商的返佣配置
			List<MultiLevelConfigEntity> multiLevelConfigEntityList = super.getBaseMapper().selectList(Wrappers.<MultiLevelConfigEntity>lambdaQuery().eq(MultiLevelConfigEntity::getAgentId, agentId));
			//如果多层级列表为空，说明是刚邀请的代理商，还没有设置返佣配置
			if (CollectionUtils.isEmpty(multiLevelConfigEntityList)) {
				//这里取它上级的返佣配置
				UsersEntity usersEntity = usersService.getById(agentId);
				multiLevelConfigEntityList = super.getBaseMapper().selectList(Wrappers.<MultiLevelConfigEntity>lambdaQuery().eq(MultiLevelConfigEntity::getAgentId, usersEntity.getAgentId()));
			}
			if (!CollectionUtils.isEmpty(multiLevelConfigEntityList)) {
				multiLevelConfigEntityList.forEach(commonMultiLevelConfigEntity -> {
					CommonMultiLevelConfigVO commonMultiLevelConfigVO = new CommonMultiLevelConfigVO();
					BeanUtils.copyProperties(commonMultiLevelConfigEntity, commonMultiLevelConfigVO);
					voList.add(commonMultiLevelConfigVO);
				});
				return voList;
			}
		}
		//基础数据返佣配置
		List<CommonMultiLevelConfigEntity> commonMultiLevelConfigEntityList = commonMultiLevelConfigService.list();
		if (CollectionUtils.isEmpty(commonMultiLevelConfigEntityList)) {
			return voList;
		}
		commonMultiLevelConfigEntityList.forEach(commonMultiLevelConfigEntity -> {
			CommonMultiLevelConfigVO commonMultiLevelConfigVO = new CommonMultiLevelConfigVO();
			BeanUtils.copyProperties(commonMultiLevelConfigEntity, commonMultiLevelConfigVO);
			voList.add(commonMultiLevelConfigVO);
		});
		// 按 sortIndex 从小到大排序
		voList.sort(Comparator.comparingInt(CommonMultiLevelConfigVO::getSortIndex));
		return voList;
	}

}
