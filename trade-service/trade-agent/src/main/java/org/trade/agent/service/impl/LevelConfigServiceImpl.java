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
import org.springblade.core.mp.base.BaseServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.trade.agent.context.BaseRecordVO;
import org.trade.agent.entity.LevelConfigEntity;
import org.trade.agent.entity.UsersEntity;
import org.trade.agent.enums.UserTypeEnum;
import org.trade.agent.excel.LevelConfigExcel;
import org.trade.agent.mapper.LevelConfigMapper;
import org.trade.agent.mapper.TradeRecordsMapper;
import org.trade.agent.service.ILevelConfigService;
import org.trade.agent.service.IRebateConfigService;
import org.trade.agent.service.IUsersService;
import org.trade.agent.util.LevelPeriod;
import org.trade.agent.util.LevelPeriodHelper;
import org.trade.agent.vo.LevelConfigListVO;
import org.trade.agent.vo.LevelConfigPageVO;
import org.trade.agent.vo.LevelConfigVO;
import org.trade.agent.vo.RebateConfigVO;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 代理商等级配置表 服务实现类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Service
@Slf4j
public class LevelConfigServiceImpl extends ServiceImpl<LevelConfigMapper, LevelConfigEntity> implements ILevelConfigService {

	@Resource
	private IRebateConfigService rebateConfigService;

	@Resource
	private TradeRecordsMapper agentTradeRecordMapper;

	@Resource
	private IUsersService usersService;

	@Override
	public IPage<LevelConfigVO> selectLevelConfigPage(IPage<LevelConfigVO> page, LevelConfigVO levelConfig) {
		return page.setRecords(baseMapper.selectLevelConfigPage(page, levelConfig));
	}


	@Override
	public List<LevelConfigExcel> exportLevelConfig(Wrapper<LevelConfigEntity> queryWrapper) {
		List<LevelConfigExcel> levelConfigList = baseMapper.exportLevelConfig(queryWrapper);
		//levelConfigList.forEach(levelConfig -> {
		//	levelConfig.setTypeName(DictCache.getValue(DictEnum.YES_NO, LevelConfig.getType()));
		//});
		return levelConfigList;
	}

	@Override
	public List<LevelConfigPageVO> levelConfigList(Map<String, Object> paramMap) {
		List<LevelConfigEntity> levelConfigEntityList = super.list();
		List<LevelConfigPageVO> levelConfigVOList = new ArrayList<>();
		if (CollectionUtils.isEmpty(levelConfigEntityList)) {
			return Collections.emptyList();
		}
		// 转换 LevelConfigEntity 为 LevelConfigVO
		levelConfigEntityList.forEach(levelConfigEntity -> {
			LevelConfigPageVO levelConfigPageVO = new LevelConfigPageVO();
			BeanUtils.copyProperties(levelConfigEntity, levelConfigPageVO);
			levelConfigVOList.add(levelConfigPageVO);
		});
		// 获取所有对应的 ID
		List<Long> ids = levelConfigVOList.stream().map(LevelConfigPageVO::getId).collect(Collectors.toList());
		Map<Long, List<RebateConfigVO>> dataMap = new HashMap<>();

		// 获取返佣配置列表
		List<RebateConfigVO> rebateConfigVOList = rebateConfigService.rebateConfigList(ids);
		// 使用 Lambda 表达式将返佣配置按 levelId 分类
		rebateConfigVOList.forEach(rebateConfigVO -> {
			dataMap.computeIfAbsent(rebateConfigVO.getLevelId(), k -> new ArrayList<>()).add(rebateConfigVO);
		});
		// 将对应的 RebateConfigVO 列表设置到 LevelConfigVO 中
		levelConfigVOList.forEach(levelConfigVO -> {
			List<RebateConfigVO> associatedRebateConfigVOs = dataMap.get(levelConfigVO.getId());
			levelConfigVO.setRebateConfigVOList(associatedRebateConfigVOs != null ? associatedRebateConfigVOs : new ArrayList<>());
		});
		return levelConfigVOList;
	}

	@Override
	public List<LevelConfigListVO> levelConfigList() {
		List<LevelConfigEntity> levelConfigEntityList = super.list();
		List<LevelConfigListVO> voList = new ArrayList<>();
		if (CollectionUtils.isEmpty(levelConfigEntityList)) {
			return voList;
		}
		levelConfigEntityList.forEach(levelConfigEntity -> {
			LevelConfigListVO levelConfigVO = new LevelConfigListVO();
			BeanUtils.copyProperties(levelConfigEntity, levelConfigVO);
			voList.add(levelConfigVO);
		});
		return voList;
	}

	@Override
	public Boolean levelPromotionDemotion() {
		QueryWrapper<LevelConfigEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.orderByAsc("level_index");
		List<LevelConfigEntity> levelConfigEntityList = super.getBaseMapper().selectList(queryWrapper);
		if (CollectionUtils.isEmpty(levelConfigEntityList)) {
			return Boolean.FALSE;
		}
		//循环代理商每个等级根据自然统计周期统计代理商交易数据,升降级只能降一等级，最小的不能降，最大的不能升,等级模式只算自己还有直接下级的交易数据
		levelConfigEntityList.forEach(levelConfigEntity -> {
			// 获取所有需要处理的时间周期
			List<LevelPeriod> periods = LevelPeriodHelper.getActivePeriods();
			// 批量处理每个周期
			periods.forEach(period -> {
				if (levelConfigEntity.getEvaluationPeriod().equals(period)) {
					//查询所有该等级的代理商
					QueryWrapper<UsersEntity> userQueryWrapper = new QueryWrapper<>();
					userQueryWrapper.eq("level_id", levelConfigEntity.getId());
					userQueryWrapper.eq("user_type", UserTypeEnum.AGENT);
					List<UsersEntity> usersEntityList = usersService.getBaseMapper().selectList(userQueryWrapper);
					if (CollectionUtils.isEmpty(usersEntityList)) {
						return;
					}
					//遍历等级代理商
					usersEntityList.forEach(usersEntity -> {
						//拼装自己和下一级的代理商ID，去查找交易数据
						QueryWrapper<UsersEntity> agentQueryWrapper = new QueryWrapper<>();
						agentQueryWrapper.eq("agent_id", usersEntity.getId());
						List<UsersEntity> usersEntities = usersService.getBaseMapper().selectList(agentQueryWrapper);
						List<Long> userIds = usersEntities.stream().map(UsersEntity::getId).collect(Collectors.toList());
						userIds.add(usersEntity.getId());
						QueryWrapper<LevelConfigEntity> levelConfigEntityQueryWrapper = new QueryWrapper<>();
						//根据自己和下级的用户ID查找交易数据
						BaseRecordVO baseRecord = agentTradeRecordMapper.selectTradeRecordsCount(userIds, period.getStartTime(), period.getEndTime());
						LevelConfigEntity levelConfigQry = super.getById(usersEntity.getLevelId());
						if (baseRecord.getTradeVolume().compareTo(levelConfigEntity.getTradeVolume()) < 0) {
							if (levelConfigQry.getLevelIndex() > 1) {
								//降级
								levelConfigEntityQueryWrapper.eq("level_index", levelConfigQry.getLevelIndex() - 1);
								LevelConfigEntity levelConfigUpdate = super.getBaseMapper().selectOne(levelConfigEntityQueryWrapper);
								super.updateById(levelConfigUpdate);
							}
						} else if (baseRecord.getTradeVolume().compareTo(levelConfigEntity.getTradeVolume()) > 0) {
							//最大等级不能升
							if (levelConfigQry.getLevelIndex() != levelConfigEntityList.size()) {
								//升级
								levelConfigEntityQueryWrapper.eq("level_index", levelConfigQry.getLevelIndex() + 1);
								LevelConfigEntity levelConfigUpdate = super.getBaseMapper().selectOne(levelConfigEntityQueryWrapper);
								super.updateById(levelConfigUpdate);
							}
						}
					});
				}
			});
		});
		return Boolean.TRUE;
	}

}
