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

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.utils.StringUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.trade.agent.dto.*;
import org.trade.agent.entity.*;
import org.trade.agent.enums.LevelTypeEnum;
import org.trade.agent.enums.RebateTypeEnum;
import org.trade.agent.enums.WithdrawAuditModeEnum;
import org.trade.agent.excel.SettingsExcel;
import org.trade.agent.mapper.SettingsMapper;
import org.trade.agent.service.*;
import org.trade.agent.vo.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 代理商设置表 服务实现类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Service
@Slf4j
public class SettingsServiceImpl extends ServiceImpl<SettingsMapper, SettingsEntity> implements ISettingsService {


	@Resource
	private ILevelConfigService levelConfigService;

	@Resource
	private IRebateConfigService rebateConfigService;

	@Resource
	private IAccountGroupService accountGroupService;

	@Resource
	private IUsersService usersService;

	@Resource
	private ITradeSymbolsService tradeSymbolsService;

	@Resource
	private ITradeSymbolGroupService tradeSymbolGroupService;

	@Resource
	private ICommonMultiLevelConfigService commonMultiLevelConfigService;

	@Resource
	private IInvitationService invitationService;

	@Override
	public IPage<SettingsVO> selectSettingsPage(IPage<SettingsVO> page, SettingsVO settings) {
		return page.setRecords(baseMapper.selectSettingsPage(page, settings));
	}


	@Override
	public List<SettingsExcel> exportSettings(Wrapper<SettingsEntity> queryWrapper) {
		List<SettingsExcel> settingsList = baseMapper.exportSettings(queryWrapper);
		//settingsList.forEach(settings -> {
		//	settings.setTypeName(DictCache.getValue(DictEnum.YES_NO, Settings.getType()));
		//});
		return settingsList;
	}

	@Override
	public SettingsVO settingsQuery() {
		log.info("返佣设置查询");
		List<SettingsEntity> settingsList = super.list();
		if (CollectionUtils.isEmpty(settingsList)) {
			SettingsVO settingsVO = new SettingsVO();
			return settingsVO;
		}
		SettingsEntity settingsEntity = settingsList.get(0);
		SettingsVO settingsVO = new SettingsVO();
		BeanUtils.copyProperties(settingsEntity, settingsVO);
		List<LevelConfigEntity> levelConfigEntityList = levelConfigService.list();
		List<LevelConfigQueryVO> levelConfigVOList = new ArrayList<>();
		// 转换 LevelConfigEntity 为 LevelConfigVO
		levelConfigEntityList.forEach(levelConfigEntity -> {
			LevelConfigQueryVO levelConfigVO = new LevelConfigQueryVO();
			BeanUtils.copyProperties(levelConfigEntity, levelConfigVO);
			levelConfigVOList.add(levelConfigVO);
		});
		settingsVO.setLevelConfigVoList(levelConfigVOList);
		//设置多层级模式
		List<CommonMultiLevelConfigEntity> commonMultiLevelConfigEntityList = commonMultiLevelConfigService.list();
		List<CommonMultiLevelConfigVO> commonMultiLevelConfigVOList = new ArrayList<>();
		commonMultiLevelConfigEntityList.forEach(commonMultiLevelConfigEntity -> {
			CommonMultiLevelConfigVO commonMultiLevelConfigVO = new CommonMultiLevelConfigVO();
			BeanUtils.copyProperties(commonMultiLevelConfigEntity, commonMultiLevelConfigVO);
			commonMultiLevelConfigVOList.add(commonMultiLevelConfigVO);
		});
		settingsVO.setCommonMultiLevelConfigVOList(commonMultiLevelConfigVOList);
		// 获取所有对应的 ID
		List<Long> ids = levelConfigVOList.stream().map(LevelConfigQueryVO::getId).collect(Collectors.toList());
		Map<Long, List<RebateConfigVO>> dataMap = new HashMap<>();
		// 获取返佣配置列表
		List<RebateConfigVO> rebateConfigVOList = rebateConfigService.rebateConfigList(ids);
		if (!CollectionUtils.isEmpty(rebateConfigVOList)) {
			// 使用 Lambda 表达式将返佣配置按 levelId 分类
			rebateConfigVOList.forEach(rebateConfigVO -> {
				dataMap.computeIfAbsent(rebateConfigVO.getLevelId(), k -> new ArrayList<>())
					.add(rebateConfigVO);
			});
		}
		// 将对应的 RebateConfigVO 列表设置到 LevelConfigVO
		if (!CollectionUtils.isEmpty(levelConfigVOList)) {
			levelConfigVOList.forEach(levelConfigVO -> {
				List<RebateConfigVO> associatedRebateConfigVOs = dataMap.get(levelConfigVO.getId());
				levelConfigVO.setRebateConfigVOList(!CollectionUtils.isEmpty(associatedRebateConfigVOs) ? associatedRebateConfigVOs : new ArrayList<>());
			});
			sortRebateConfigLists(settingsVO.getLevelConfigVoList());
			settingsVO.setLevelConfigVoList(settingsVO.getLevelConfigVoList());
		}
		return settingsVO;
	}

	public void sortRebateConfigLists(List<LevelConfigQueryVO> levelConfigVoList) {
		if (levelConfigVoList != null) {
			levelConfigVoList.forEach(levelConfigVO -> {
				List<RebateConfigVO> rebateConfigVOList = levelConfigVO.getRebateConfigVOList();
				if (rebateConfigVOList != null) {
					try {
						rebateConfigVOList.sort(Comparator.comparingInt(RebateConfigVO::getSortIndex));
					} catch (Exception e) {
						log.info("查询配置失败={}", e.getMessage());
					}
				}
			});
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Boolean saveOrUpdateSettings(SettingsDTO settingsDTO) {
		log.info("返佣设置更新入参={}", JSON.toJSON(settingsDTO));
		// 1.校验数据
		checkData(settingsDTO);
		// 2.保存基础配置
		super.saveOrUpdate(settingsDTO);
		// 3.处理公共多层级配置（全量替换）
		handleCommonMultiLevelConfigs(settingsDTO);
		// 4.处理等级配置（全量替换）
		handleLevelConfigs(settingsDTO);
		// 5.生成顶级代理邀请链接
		QueryWrapper<InvitationEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("agent_id", 0);
		InvitationEntity invitationEntityQry = invitationService.getOne(queryWrapper);
		InvitationEntity invitationEntity = new InvitationEntity();
		if (invitationEntityQry != null) {
			invitationEntity.setId(invitationEntityQry.getId());
		}
		invitationEntity.setInvitationCode("topAgent");
		invitationEntity.setAgentId(0l);
		invitationEntity.setRemark("顶级代理邀请链接");
		invitationEntity.setCreateTime(new Date());
		invitationService.saveOrUpdate(invitationEntity);
		log.info("返佣设置更新结果={}", Boolean.TRUE);
		return Boolean.TRUE;
	}

	private void checkData(SettingsDTO settingsDTO) {
		settingsDTO.getCommonMultiLevelConfigDTOList().forEach(multiLevelConfigDTO -> {
			if (multiLevelConfigDTO.getRebateValue() == null) {
				throw new IllegalArgumentException("值不能为空");
			}
			if (multiLevelConfigDTO.getRebateValue().compareTo(BigDecimal.ZERO) < 0) {
				throw new IllegalArgumentException("值必须不能为负数");
			}
			if (multiLevelConfigDTO.getSortIndex() == null) {
				throw new IllegalArgumentException("排序字段不能为空");
			}
			if (multiLevelConfigDTO.getAccountGroupId() == null) {
				throw new IllegalArgumentException("账户组ID不能为空");
			}
			if (StringUtil.isEmpty(multiLevelConfigDTO.getSymbol())) {
				throw new IllegalArgumentException("交易品种不能为空");
			}
			if (multiLevelConfigDTO.getRebateType() == null) {
				throw new IllegalArgumentException("类型不能为空");
			}

		});
		if (settingsDTO.getWithdrawAuditMode().equals(WithdrawAuditModeEnum.AUTOAUDIT)) {
			if (null == settingsDTO.getMaxAutoAuditAmount()) {
				throw new IllegalArgumentException("自动审核模式下最大金额不能为空");
			}
		}
		List<LevelConfigDTO> levelConfigDTOList = settingsDTO.getLevelConfigDTOList();
		List<CommonMultiLevelConfigDTO> commonMultiLevelConfigDTOList = settingsDTO.getCommonMultiLevelConfigDTOList();
		checkSymbol(commonMultiLevelConfigDTOList);
		List<CommonMultiLevelConfigDTO> filteredList = commonMultiLevelConfigDTOList.stream()
			.collect(Collectors.toList());
		validateUniqueFields(filteredList);
		LevelTypeEnum levelMode = settingsDTO.getLevelMode();
		validateLevelMode(levelMode, levelConfigDTOList, commonMultiLevelConfigDTOList);
	}

	/**
	 * 校验三个参数不能一样
	 *
	 * @param configList
	 */
	public void validateUniqueFields(List<CommonMultiLevelConfigDTO> configList) {
		if (CollectionUtils.isEmpty(configList)) {
			return;
		}
		List<String> errorMessages = new ArrayList<>();
		Set<String> uniqueConfigs = new HashSet<>();
		for (CommonMultiLevelConfigDTO dto : configList) {
			String uniqueKey = generateUniqueKey(dto);
			AgentAccountGroupEntity agentAccountGroupEntity = accountGroupService.getById(dto.getAccountGroupId());
			// 校验是否已经存在
			if (!uniqueConfigs.add(uniqueKey)) {
				errorMessages.add(String.format(
					"账户组=%s, 交易品种=%s,类型=%s已存在",
					null!=agentAccountGroupEntity?agentAccountGroupEntity.getGroupName():"*", dto.getSymbol(), dto.getRebateType().getName()
				));
			}
		}
		if (!errorMessages.isEmpty()) {
			throw new IllegalArgumentException("字段重复: " + String.join("; ", errorMessages));
		}
	}

	/**
	 * 生成唯一键
	 *
	 * @param dto 配置项数据传输对象
	 * @return 唯一键字符串
	 */
	private String generateUniqueKey(CommonMultiLevelConfigDTO dto) {
		return dto.getAccountGroupId() + "-" + dto.getSymbol() + "-" + dto.getRebateType();
	}


	/**
	 * 校验交易账户组/交易品种格式
	 *
	 * @param commonMultiLevelConfigDTOList
	 */
	private void checkSymbol(List<CommonMultiLevelConfigDTO> commonMultiLevelConfigDTOList) {
		commonMultiLevelConfigDTOList.forEach(commonMultiLevelConfigDTO -> {
			String symbol = commonMultiLevelConfigDTO.getSymbol();
			if (symbol == null || symbol.isEmpty()) {
				throw new IllegalArgumentException("交易品种不能为空");
			}
			if ("*".equals(symbol)) {
				return;
			}
			String[] parts = symbol.split("\\\\");
			if (parts.length != 2) {
				throw new IllegalArgumentException("交易品种格式有误,正确格式:品种组:\\交易品种");
			}
			String symbolGroupName = parts[0];
			String symbolName = parts[1];
			if (symbolGroupName.isEmpty() || symbolName.isEmpty()) {
				throw new IllegalArgumentException("交易品种分割后不能有空值");
			}
			if ("*".equals(symbolName)) {
				if (!isValidSymbolNamePart(symbolGroupName)) {
					throw new IllegalArgumentException("交易品种组输入有误: " + symbolGroupName);
				}
			} else {
				if (!isValidSymbolNamePart(symbolGroupName)) {
					throw new IllegalArgumentException("交易品种组输入有误: " + symbolGroupName);
				}
				if (!isValidSymbolPart(symbolName)) {
					throw new IllegalArgumentException("交易品种输入有误: " + symbolName);
				}
			}
		});
	}

	private boolean isValidSymbolNamePart(String groupName) {
		List<AgentTradeSymbolGroupEntity> agentTradeSymbolsEntities = tradeSymbolGroupService.list((Wrappers.<AgentTradeSymbolGroupEntity>lambdaQuery().eq(AgentTradeSymbolGroupEntity::getGroupName, groupName)));
		if (CollectionUtils.isEmpty(agentTradeSymbolsEntities) || agentTradeSymbolsEntities.size() <= 0) {
			return Boolean.FALSE;
		}
		return Boolean.TRUE;
	}

	private boolean isValidSymbolPart(String part) {
		List<AgentTradeSymbolsEntity> agentTradeSymbolsEntities = tradeSymbolsService.list((Wrappers.<AgentTradeSymbolsEntity>lambdaQuery().eq(AgentTradeSymbolsEntity::getSymbol, part)));
		if (CollectionUtils.isEmpty(agentTradeSymbolsEntities) || agentTradeSymbolsEntities.size() <= 0) {
			return Boolean.FALSE;
		}
		return Boolean.TRUE;
	}

	private void validateLevelMode(LevelTypeEnum levelMode, List<LevelConfigDTO> levelConfigDTOList, List<CommonMultiLevelConfigDTO> commonMultiLevelConfigDTOList) {
		switch (levelMode) {
			case SINGLE:
				validateNotEmpty(levelConfigDTOList, "等级模式不能为空");
				break;
			case MULTIPLE:
				validateNotEmpty(commonMultiLevelConfigDTOList, "等级模式不能为空");
				break;
			case SINGLE_MULTIPLE:
				if (CollectionUtils.isEmpty(levelConfigDTOList) || CollectionUtils.isEmpty(commonMultiLevelConfigDTOList)) {
					throw new IllegalArgumentException("等级多层级不能为空");
				}
				break;
			default:
				throw new IllegalArgumentException("无效的等级模式");
		}
	}

	private void validateNotEmpty(Collection<?> collection, String message) {
		if (CollectionUtils.isEmpty(collection)) {
			throw new IllegalArgumentException(message);
		}
	}

	private void handleLevelConfigs(SettingsDTO settingsDTO) {
		try {
			List<LevelConfigDTO> levelDTOs = settingsDTO.getLevelConfigDTOList();
			// 查询现有等级配置（仅一次查询）
			List<LevelConfigEntity> existingLevels = levelConfigService.list();
			List<Long> existingLevelIds = existingLevels.stream()
				.map(LevelConfigEntity::getId)
				.collect(Collectors.toList());

			if (CollectionUtils.isEmpty(levelDTOs)) {
				checkIfLevelsInUse(existingLevelIds);
				// 批量删除等级和返佣配置
				levelConfigService.remove(Wrappers.emptyWrapper());
				rebateConfigService.remove(Wrappers.emptyWrapper());
				return;
			}
			// 校验无效等级ID（复用 existingLevelIds）
			List<Long> invalidLevelIds = levelDTOs.stream()
				.map(LevelConfigDTO::getId)
				.filter(id -> id != null && !existingLevelIds.contains(id))
				.collect(Collectors.toList());
			if (!CollectionUtils.isEmpty(invalidLevelIds)) {
				checkIfLevelsInUse(invalidLevelIds);
			}
			//转换并保存等级配置（批量操作）
			List<LevelConfigEntity> levelEntities = convertToLevelEntities(levelDTOs);
			levelConfigService.saveOrUpdateBatch(levelEntities);
			//回填ID（避免后续操作依赖）
			for (int i = 0; i < levelEntities.size(); i++) {
				levelDTOs.get(i).setId(levelEntities.get(i).getId());
			}
			//删除废弃等级及相关返佣（批量操作）
			Set<Long> newLevelIds = levelEntities.stream()
				.map(LevelConfigEntity::getId)
				.collect(Collectors.toSet());
			Set<Long> deletedLevelIds = existingLevels.stream()
				.map(LevelConfigEntity::getId)
				.filter(id -> !newLevelIds.contains(id))
				.collect(Collectors.toSet());
			if (!deletedLevelIds.isEmpty()) {
				levelConfigService.removeByIds(deletedLevelIds);
				rebateConfigService.remove(Wrappers.<RebateConfigEntity>lambdaQuery()
					.in(RebateConfigEntity::getLevelId, deletedLevelIds));
			}
			//批量处理返佣配置（优化关键点）
			handleRebateConfigs(levelDTOs);
		} catch (Exception e) {

		}
	}

	private void handleRebateConfigs(List<LevelConfigDTO> levelDTOs) {
		// 收集所有需要处理的 levelId
		Set<Long> allLevelIds = levelDTOs.stream()
			.map(LevelConfigDTO::getId)
			.collect(Collectors.toSet());
		// 一次性删除所有相关返佣配置
		if (!allLevelIds.isEmpty()) {
			rebateConfigService.remove(Wrappers.<RebateConfigEntity>lambdaQuery()
				.in(RebateConfigEntity::getLevelId, allLevelIds));
		}
		// 批量插入所有返佣配置
		List<RebateConfigEntity> allRebateEntities = levelDTOs.stream()
			.flatMap(levelDTO -> {
				List<RebateConfigDTO> rebateDTOs = levelDTO.getRebateConfigDTOList();
				return CollectionUtils.isEmpty(rebateDTOs) ? Stream.empty() :
					rebateDTOs.stream().map(dto -> convertToRebateEntity(dto, levelDTO.getId()));
			})
			.collect(Collectors.toList());
		if (!CollectionUtils.isEmpty(allRebateEntities)) {
			rebateConfigService.saveBatch(allRebateEntities);
		}
	}

	private LevelConfigEntity convertToLevelEntity(LevelConfigDTO dto) {
		LevelConfigEntity entity = new LevelConfigEntity();
		entity.setId(dto.getId());
		entity.setLevelName(dto.getLevelName());
		entity.setTradeVolume(dto.getTradeVolume());
		entity.setNetValue(dto.getNetValue());
		entity.setNetDeposit(dto.getNetDeposit());
		entity.setUserCount(dto.getUserCount());
		entity.setEvaluationPeriod(dto.getEvaluationPeriod());
		return entity;
	}

	private RebateConfigEntity convertToRebateEntity(RebateConfigDTO dto, Long levelId) {
		RebateConfigEntity entity = new RebateConfigEntity();
		entity.setLevelId(levelId);
		entity.setRemark(dto.getRemark());
		entity.setRebateType(dto.getRebateType());
		entity.setRebateValue(dto.getRebateValue());
		entity.setAccountGroupId(dto.getAccountGroupId());
		entity.setAccountGroupName(dto.getAccountGroupName());
		entity.setCreateTime(dto.getCreateTime());
		entity.setSortIndex(dto.getSortIndex());
		entity.setStatisticPeriod(dto.getStatisticPeriod());
		entity.setSymbol(dto.getSymbol());
		entity.setUpdateTime(dto.getUpdateTime());
		return entity;
	}

	private void checkIfLevelsInUse(List<Long> existingLevelIds) {
		QueryWrapper<UsersEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.in("level_id", existingLevelIds);
		List<UsersEntity> usersEntities = usersService.getBaseMapper().selectList(queryWrapper);
		if (!CollectionUtils.isEmpty(usersEntities)) {
			throw new IllegalArgumentException("无法清空等级配置, 用户正在使用");
		}
	}

	private List<LevelConfigEntity> convertToLevelEntities(List<LevelConfigDTO> dtos) {
		if (CollectionUtils.isEmpty(dtos)) {
			return Collections.emptyList();
		}
		return dtos.stream().map(dto -> {
			LevelConfigEntity entity = new LevelConfigEntity();
			entity.setId(dto.getId());
			entity.setLevelName(dto.getLevelName());
			entity.setTradeVolume(dto.getTradeVolume());
			entity.setNetValue(dto.getNetValue());
			entity.setNetDeposit(dto.getNetDeposit());
			entity.setUserCount(dto.getUserCount());
			entity.setEvaluationPeriod(dto.getEvaluationPeriod());
			return entity;
		}).collect(Collectors.toList());
	}

	private void handleCommonMultiLevelConfigs(SettingsDTO settingsDTO) {
		List<CommonMultiLevelConfigDTO> dtos = settingsDTO.getCommonMultiLevelConfigDTOList();
		if (CollectionUtils.isEmpty(dtos)) {
			// 如果传入空列表则清空所有配置
			commonMultiLevelConfigService.remove(Wrappers.emptyWrapper());
			return;
		}
		// 全量替换逻辑
		List<CommonMultiLevelConfigEntity> entities = dtos.stream()
			.map(dto -> {
				CommonMultiLevelConfigEntity entity = new CommonMultiLevelConfigEntity();
				BeanUtils.copyProperties(dto, entity);
				return entity;
			})
			.collect(Collectors.toList());
		LambdaQueryWrapper<CommonMultiLevelConfigEntity> deleteWrapper = Wrappers.lambdaQuery();
		commonMultiLevelConfigService.remove(deleteWrapper);
		// 批量插入新数据
		List<Long> groupAccountIds = settingsDTO.getCommonMultiLevelConfigDTOList().stream()
			.map(CommonMultiLevelConfigDTO::getAccountGroupId)
			.collect(Collectors.toList());
		List<AgentAccountGroupEntity> accountGroups = accountGroupService.listByIds(groupAccountIds);
		Map<Long, String> groupAccountNames = accountGroups.stream()
			.collect(Collectors.toMap(AgentAccountGroupEntity::getId, AgentAccountGroupEntity::getGroupName));
		entities.forEach(entity -> {
			entity.setAccountGroupName(groupAccountNames.get(entity.getAccountGroupId()));
		});
		commonMultiLevelConfigService.saveBatch(entities);
	}


	@Override
	public List<AgentAccountGroupVO> accountGroupList() {
		log.info("账户组列表查询");
		List<AgentAccountGroupVO> agentAccountGroupVOList = new ArrayList<>();
		QueryWrapper<AgentAccountGroupEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("is_simulate", 0);
		queryWrapper.eq("is_deleted", 0);
		List<AgentAccountGroupEntity> agentAccountGroupEntityList = accountGroupService.getBaseMapper().selectList(queryWrapper);
		if (CollectionUtils.isEmpty(agentAccountGroupEntityList)) {
			return agentAccountGroupVOList;
		}
		agentAccountGroupEntityList.forEach(agentAccountGroupEntity -> {
			AgentAccountGroupVO agentAccountGroupVO = new AgentAccountGroupVO();
			BeanUtils.copyProperties(agentAccountGroupEntity, agentAccountGroupVO);
			agentAccountGroupVOList.add(agentAccountGroupVO);
		});
		return agentAccountGroupVOList;
	}

	@Override
	public SettingsVO getSettingInfo() {
		log.info("获取配置参数");
		List<SettingsEntity> settingsEntitys = super.list();
		SettingsVO settingsVO = new SettingsVO();
		if (!CollectionUtils.isEmpty(settingsEntitys)) {
			SettingsEntity settingsEntity = settingsEntitys.get(0);
			BeanUtils.copyProperties(settingsEntity, settingsVO);
		}
		return settingsVO;
	}


}
