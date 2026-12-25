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
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.Value;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.math3.optim.nonlinear.scalar.noderiv.BOBYQAOptimizer;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.system.entity.User;
import org.springframework.beans.BeanUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.trade.agent.constant.KeyConstant;
import org.trade.agent.dto.AgentRebateConfigUpdateDTO;
import org.trade.agent.dto.CommonMultiLevelConfigDTO;
import org.trade.agent.dto.MultiLevelConfigDTO;
import org.trade.agent.dto.RebateConfigUpdateDTO;
import org.trade.agent.entity.*;
import org.trade.agent.enums.RebateTypeEnum;
import org.trade.agent.enums.SourceEnum;
import org.trade.agent.enums.UserTypeEnum;
import org.trade.agent.mapper.UsersClosureMapper;
import org.trade.agent.service.*;
import org.trade.agent.util.InvitationCode;
import org.trade.agent.vo.InvitationAddVO;
import org.trade.agent.vo.RebateConfigVO;
import org.trade.agent.excel.RebateConfigExcel;
import org.trade.agent.mapper.RebateConfigMapper;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.trade.core.entity.SymbolsEntity;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 代理商返佣配置表 服务实现类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Service
@Slf4j
public class RebateConfigServiceImpl extends ServiceImpl<RebateConfigMapper, RebateConfigEntity> implements IRebateConfigService {

	@Resource
	@Lazy
	private IUsersService usersService;

	@Resource
	private IInvitationService invitationService;

	@Resource
	private IMultiLevelConfigService multiLevelConfigService;

	@Resource
	private IAccountGroupService accountGroupService;

	@Resource
	private UsersClosureMapper usersClosureMapper;


	@Resource
	private RedisTemplate redisTemplate;

	@Override
	public IPage<RebateConfigVO> selectRebateConfigPage(IPage<RebateConfigVO> page, RebateConfigVO rebateConfig) {
		return page.setRecords(baseMapper.selectRebateConfigPage(page, rebateConfig));
	}


	@Override
	public List<RebateConfigExcel> exportRebateConfig(Wrapper<RebateConfigEntity> queryWrapper) {
		return baseMapper.exportRebateConfig(queryWrapper);
	}

	@Override
	public List<RebateConfigVO> rebateConfigList(List<Long> ids) {
		List<RebateConfigVO> rebateConfigVOList = new ArrayList<>();
		if (CollectionUtils.isEmpty(ids)) {
			return new ArrayList<RebateConfigVO>();
		}
		List<RebateConfigEntity> rebateConfigEntityList = baseMapper.selectList(
			new LambdaQueryWrapper<RebateConfigEntity>().in(RebateConfigEntity::getLevelId, ids)
		);
		if (!CollectionUtils.isEmpty(rebateConfigEntityList)) {
			rebateConfigEntityList.forEach(rebateConfigEntity -> {
				RebateConfigVO rebateConfigVO = new RebateConfigVO();
				BeanUtils.copyProperties(rebateConfigEntity, rebateConfigVO);
				rebateConfigVOList.add(rebateConfigVO);
			});
		}
		return rebateConfigVOList;
	}

	@Override
	public RebateConfigEntity findBestMatch(Long levelId, String groupName, String symbol) {
		return baseMapper.findBestMatch(levelId, groupName, symbol);
	}

	@Override
	public List<RebateConfigVO> levelRebateConfigList(Long levelId) {
		List<RebateConfigEntity> rebateConfigEntityList = super.getBaseMapper().selectList(Wrappers.<RebateConfigEntity>query().lambda().eq(RebateConfigEntity::getLevelId, levelId));
		List<RebateConfigVO> rebateConfigVOList = new ArrayList<>();
		if (!CollectionUtils.isEmpty(rebateConfigEntityList)) {
			rebateConfigEntityList.forEach(rebateConfigEntity -> {
				RebateConfigVO rebateConfigVO = new RebateConfigVO();
				BeanUtils.copyProperties(rebateConfigEntity, rebateConfigVO);
				rebateConfigVOList.add(rebateConfigVO);
			});
		}
		return rebateConfigVOList;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	@RedisLock(value = KeyConstant.LOCK_CONFIG_MODIFY, param = "#rebateConfigUpdateDTO.userId")
	public Boolean rebateConfigUpdate(RebateConfigUpdateDTO rebateConfigUpdateDTO) {
		log.info("后台返佣配置修改入参={}", JSON.toJSON(rebateConfigUpdateDTO));
		Long userId = rebateConfigUpdateDTO.getUserId();
		checkConfigModify(userId);
		UsersEntity usersEntity = usersService.getById(userId);
		//普通用户不能在这里升级为机构用户
		if (usersEntity.getUserType().equals(UserTypeEnum.USER)) {
			// 处理普通用户升级为代理商
			UsersEntity agentUser = usersService.getById(usersEntity.getAgentId());
			if (agentUser.getLevelId() != null) {
				usersEntity.setLevelId(agentUser.getLevelId());
				usersEntity.setUserType(UserTypeEnum.AGENT);
				//this.updateById(usersEntity);
			}
			// 更新多级配置
			//saveOrUpdateMultiLevelConfig(rebateConfigUpdateDTO.getMultiLevelConfigDTOList(), userId);
		} else if (usersEntity.getUserType().equals(UserTypeEnum.AGENT)) {
			// 更新多层级配置
			saveOrUpdateMultiLevelConfigByManager(usersEntity.getAgentId(), rebateConfigUpdateDTO.getMultiLevelConfigDTOList(), userId, SourceEnum.MANAGER);
			// 更新代理商等级
			usersEntity.setLevelId(rebateConfigUpdateDTO.getLevelId());
			usersService.updateById(usersEntity);
			//----------------------本次版本只考虑多层级链接，如果后续有其它场景，这里要修改-------------------------//
			//需要生成代理商邀请代理商链接，代理商邀请用户链接,，根据返佣配置，如果值>0才生成，一次只能生成一条，需要去重
			InvitationEntity invitationQry = invitationService.getBaseMapper().selectOne(
				Wrappers.<InvitationEntity>lambdaQuery()
					.eq(InvitationEntity::getAgentId, userId)
					.eq(InvitationEntity::getUserType, UserTypeEnum.AGENT));
			InvitationAddVO invitationAddVO = new InvitationAddVO();
			invitationAddVO.setUserType(UserTypeEnum.AGENT);
			invitationAddVO.setAgentId(userId);
			//生成代理商邀请代理商链接
			invitationAddVO.setId(null != invitationQry ? invitationQry.getId() : null);
			invitationService.saveInvitation(invitationAddVO);
			//生成代理商账户组链接
			processInvitations(rebateConfigUpdateDTO);
		}
		log.info("后台返佣配置修改结果f={}", Boolean.TRUE);
		return Boolean.TRUE;
	}

	private void checkConfigModify(Long userId) {
		final String key = KeyConstant.PROCESS_COMMISSION_COUNT + userId;
		Integer returnCount = (Integer) redisTemplate.opsForValue().get(key);
		Integer lockFlagCount = null != returnCount ? returnCount : 0;
		if (lockFlagCount.intValue() >= 1) {
			throw new IllegalArgumentException("正在处理当前代理商的返佣数据,请稍后再修改配置。");
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	@RedisLock(value = KeyConstant.LOCK_CONFIG_MODIFY, param = "#agentRebateConfigUpdateDTO.userId")
	public Boolean agentRebateConfigUpdate(AgentRebateConfigUpdateDTO agentRebateConfigUpdateDTO) {
		log.info("后台返佣配置修改入参={}", JSON.toJSON(agentRebateConfigUpdateDTO));
		Long currentAgentId = AuthUtil.getUserId();
		if (agentRebateConfigUpdateDTO.getUserId().equals(currentAgentId)) {
			throw new IllegalArgumentException("不能修改自己的返佣配置");
		}
		UsersEntity usersEntity = usersService.getById(agentRebateConfigUpdateDTO.getUserId());
		if (usersEntity == null) {
			throw new IllegalArgumentException("目标代理商不存在");
		}
		// 严格校验目标必须是当前代理商的直属下级（depth = 1），防止越权修改非直属或他人下级配置
		if (!currentAgentId.equals(usersEntity.getAgentId())) {
			throw new SecurityException("无权修改非直属下级代理商的返佣配置");
		}
		checkConfigModify(agentRebateConfigUpdateDTO.getUserId());
		//升级逻辑暂时无用
		if (usersEntity.getUserType().equals(UserTypeEnum.USER)) {
			// 处理普通用户升级为代理商
			UsersEntity agentUser = usersService.getById(usersEntity.getAgentId());
			if (agentUser.getLevelId() != null) {
				usersEntity.setLevelId(agentUser.getLevelId());
				usersEntity.setUserType(UserTypeEnum.AGENT);
				usersService.updateById(usersEntity);
			}
			// 更新多级配置
			//saveOrUpdateMultiLevelConfig(agentRebateConfigUpdateDTO.getMultiLevelConfigDTOList(), agentRebateConfigUpdateDTO.getUserId());
		} else if (usersEntity.getUserType().equals(UserTypeEnum.AGENT)) {
			//默认加载上级的返佣配置，修改时例如A是5,当前B是3,给下级设置不能大于自己，C只能是3或者3以下
			// 更新多层级配置
			saveOrUpdateMultiLevelConfig(agentRebateConfigUpdateDTO.getMultiLevelConfigDTOList(), agentRebateConfigUpdateDTO.getUserId(), SourceEnum.AGENT);
			// 更新代理商等级
			usersEntity.setLevelId(agentRebateConfigUpdateDTO.getLevelId());
			usersService.updateById(usersEntity);

			InvitationEntity invitationQry = invitationService.getBaseMapper().selectOne(
				Wrappers.<InvitationEntity>lambdaQuery()
					.eq(InvitationEntity::getAgentId, agentRebateConfigUpdateDTO.getUserId())
					.eq(InvitationEntity::getUserType, UserTypeEnum.AGENT));
			InvitationAddVO invitationAddVO = new InvitationAddVO();
			invitationAddVO.setId(null != invitationQry ? invitationQry.getId() : null);
			invitationAddVO.setUserType(UserTypeEnum.AGENT);
			invitationAddVO.setAgentId(agentRebateConfigUpdateDTO.getUserId());
			//生成代理商邀请代理商链接
			invitationService.saveInvitation(invitationAddVO);
			//生成代理商账户组链接
			RebateConfigUpdateDTO rebateConfigUpdateDTO = new RebateConfigUpdateDTO();
			rebateConfigUpdateDTO.setUserId(agentRebateConfigUpdateDTO.getUserId());
			List<MultiLevelConfigDTO> multiLevelConfigDTOList = agentRebateConfigUpdateDTO.getMultiLevelConfigDTOList().stream()
				.map(agentConfig -> {
					MultiLevelConfigDTO multiLevelConfigDTO = new MultiLevelConfigDTO();
					BeanUtils.copyProperties(agentConfig, multiLevelConfigDTO);
					return multiLevelConfigDTO;
				})
				.collect(Collectors.toList());
			rebateConfigUpdateDTO.setMultiLevelConfigDTOList(multiLevelConfigDTOList);
			processInvitations(rebateConfigUpdateDTO);
		}
		log.info("代理商返佣配置修改结果={}", Boolean.TRUE);
		return Boolean.TRUE;
	}


	/**
	 * 生成代理商账户组邀请数据,规则值>0添加，如果是*匹配所有账户组，如果*值为0,找出重合的账户组有值的
	 *
	 * @param dto
	 */
	public void processInvitations(RebateConfigUpdateDTO dto) {
		log.info("生成邀请链接入参={}", JSON.toJSON(dto));
		// 1.获取基础数据
		List<InvitationEntity> existingInvites = invitationService.list(
			new QueryWrapper<InvitationEntity>()
				.eq("agent_id", dto.getUserId())
				.eq("is_deleted", 0)
		);
		// 2.获取所有账户组并建立缓存
		Set<Long> allGroupIds = accountGroupService.list().stream()
			.filter(group -> group.getIsSimulate() == 0 && group.getIsDeleted() == 0)
			.map(AgentAccountGroupEntity::getId)
			.collect(Collectors.toSet());
		// 3.构建双重缓存结构
		Map<Long, InvitationEntity> inviteMap = existingInvites.stream()
			.collect(Collectors.toMap(InvitationEntity::getAccountGroupId, Function.identity()));
		// 4.处理显式配置（非通配符）
		dto.getMultiLevelConfigDTOList().stream()
			.filter(c -> !isWildcard(c.getAccountGroupId()))
			.forEach(config -> {
				Long groupId = config.getAccountGroupId();
				if (!allGroupIds.contains(groupId)) return;
				// 处理邀请记录
				if (!inviteMap.containsKey(groupId)) {
					if (config.getRebateValue().compareTo(BigDecimal.ZERO) > 0) {
						InvitationEntity newInvite = createInvitation(dto.getUserId(), groupId);
						inviteMap.put(groupId, newInvite);
					}
				}
			});
		// 5.处理通配符配置
		dto.getMultiLevelConfigDTOList().stream()
			.filter(c -> isWildcard(c.getAccountGroupId()))
			.forEach(wildcard -> {
				allGroupIds.forEach(groupId -> {
					if (inviteMap.containsKey(groupId)) return; // 已处理过的跳过
					// 创建邀请记录条件
					if (wildcard.getRebateValue().compareTo(BigDecimal.ZERO) > 0) {
						InvitationEntity newInvite = createInvitation(dto.getUserId(), groupId);
						inviteMap.put(groupId, newInvite);
					}
				});
			});
		// 6.持久化操作
		invitationService.saveOrUpdateBatch(inviteMap.values().stream()
			.filter(e -> e.getId() == null).collect(Collectors.toList()));
		log.info("生成邀请链接成功");
	}

	private InvitationEntity createInvitation(Long agentId, Long groupId) {
		log.info("创建邀请链接入参={},{}", agentId, groupId);
		InvitationEntity entity = new InvitationEntity();
		entity.setAgentId(agentId);
		entity.setAccountGroupId(groupId);
		entity.setAccountGroupName(accountGroupService.getById(groupId).getGroupName());
		entity.setInvitationCode(InvitationCode.generateInvitationCode());
		entity.setIsDeleted(0);
		entity.setUserType(UserTypeEnum.USER);
		log.info("创建邀请链接结果={}", JSON.toJSON(entity));
		return entity;
	}

	private boolean isWildcard(Long accountGroupId) {
		return accountGroupId != null && accountGroupId == -1L;
	}


	/**
	 * 公共方法：保存或更新多级配置
	 */
	private void saveOrUpdateMultiLevelConfig(List<MultiLevelConfigDTO> multiLevelConfigDTOList, Long userId, SourceEnum sourceEnum) {
		if (CollectionUtils.isEmpty(multiLevelConfigDTOList)) {
			return;
		}
		//校验当前的配置项和上级是否一致
		checkMyConfigAndParentConfig(multiLevelConfigDTOList, userId);
		multiLevelConfigDTOList.forEach(multiLevelConfigDTO -> {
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
		//查自己的返佣配置
		List<MultiLevelConfigEntity> multiLevelConfigEntityList = multiLevelConfigService.getBaseMapper().selectList(Wrappers.<MultiLevelConfigEntity>query().lambda().eq(MultiLevelConfigEntity::getAgentId, AuthUtil.getUserId()));
		multiLevelConfigDTOList.forEach(dto -> {
			Long accountGroupId = dto.getAccountGroupId();
			String symbol = dto.getSymbol();
			RebateTypeEnum rebateType = dto.getRebateType();
			BigDecimal currentRebate = dto.getRebateValue();
			// 查找标记为默认父级的实体
			Optional<MultiLevelConfigEntity> defaultParent = multiLevelConfigEntityList.stream().filter(entity -> entity.getAgentId().equals(AuthUtil.getUserId()) && entity.getAccountGroupId().equals(accountGroupId) && entity.getSymbol().equals(symbol) && entity.getRebateType() == rebateType).findFirst();
			// 校验是否超过默认父级值
			defaultParent.ifPresent(parent -> {
				BigDecimal parentRebate = parent.getRebateValue();
				if (currentRebate != null && parentRebate != null && currentRebate.compareTo(parentRebate) > 0) {
					//校验返佣配置，下级不能大于上级的值
					throw new IllegalArgumentException(String.format("返佣类型:" + rebateType.getName() + ",你的下级返佣值%.2f超过你的返佣值%.2f)", currentRebate, parentRebate));
				}
			});
		});
		List<Long> groupAccountIds = multiLevelConfigDTOList.stream()
			.map(MultiLevelConfigDTO::getAccountGroupId)
			.collect(Collectors.toList());
		List<AgentAccountGroupEntity> accountGroups = accountGroupService.listByIds(groupAccountIds);
		Map<Long, String> groupAccountNames = accountGroups.stream()
			.collect(Collectors.toMap(AgentAccountGroupEntity::getId, AgentAccountGroupEntity::getGroupName));

		List<MultiLevelConfigEntity> entityList = multiLevelConfigDTOList.stream()
			.map(dto -> {
				MultiLevelConfigEntity entity = new MultiLevelConfigEntity();
				BeanUtils.copyProperties(dto, entity);
				entity.setAgentId(userId);
				entity.setAccountGroupName(null != groupAccountNames.get(entity.getAccountGroupId()) ? groupAccountNames.get(entity.getAccountGroupId()) : "*");
				return entity;
			})
			.collect(Collectors.toList());

		//如果当前的agentId和唯一KEY在数据库存在，不需要清空ID，如果不存在，说明首次新增，ID是上级的,需要清空
		entityList.forEach(multiLevelConfigDTO -> {
			boolean exists = isCombinationExists(
				multiLevelConfigDTO.getAccountGroupId(),
				multiLevelConfigDTO.getSymbol(),
				multiLevelConfigDTO.getRebateType(),
				userId
			);
			if (!exists) {
				multiLevelConfigDTO.setId(null);
			}
		});
		// 校验非顶级下级不可增删行，且不得低于该下级已分配给其再下一级代理的标准（防倒挂）
		List<MultiLevelConfigEntity> existingTargetConfigs = multiLevelConfigService.getBaseMapper().selectList(
			Wrappers.<MultiLevelConfigEntity>lambdaQuery().eq(MultiLevelConfigEntity::getAgentId, userId));
		if (!CollectionUtils.isEmpty(existingTargetConfigs) && multiLevelConfigDTOList.size() != existingTargetConfigs.size()) {
			throw new IllegalArgumentException("非顶级代理不允许增删返佣条目");
		}
		List<Long> subChildAgentIds = getDirectChildAgentIds(userId);
		Map<ConfigKey, List<BigDecimal>> subChildConfigMap = loadChildConfigs(subChildAgentIds);
		multiLevelConfigDTOList.forEach(dto -> {
			String grpName = dto.getAccountGroupId() == -1L ? "*" : dto.getAccountGroupName();
			if (grpName == null) {
				AgentAccountGroupEntity grp = accountGroupService.getById(dto.getAccountGroupId());
				grpName = grp != null ? grp.getGroupName() : "*";
			}
			ConfigKey key = new ConfigKey(grpName, dto.getSymbol(), dto.getRebateType());
			validateAgainstChildren(dto.getRebateValue(), key, subChildAgentIds, subChildConfigMap);
		});
		// 代理商新增时，它下面的所有子级也跟着增加，然后初始化为0
		saveChildConfig(multiLevelConfigDTOList, userId);
		multiLevelConfigService.saveOrUpdateBatch(entityList);
	}

	private void checkMyConfigAndParentConfig(List<MultiLevelConfigDTO> multiLevelConfigDTOList, Long userId) {
		List<MultiLevelConfigEntity> multiLevelConfigEntityList = multiLevelConfigService.getBaseMapper().selectList(Wrappers.<MultiLevelConfigEntity>lambdaQuery().eq(MultiLevelConfigEntity::getAgentId, userId));
		if (!CollectionUtils.isEmpty(multiLevelConfigDTOList) && multiLevelConfigEntityList.size() != multiLevelConfigEntityList.size()) {
			//throw new IllegalArgumentException("你的上级代理有新增返佣配置，请刷新页面查看再提交");
		}
	}

	public long getCountByCriteria(Long agentId, Long accountGroupId, String symbol, Integer rebateType) {
		LambdaQueryWrapper<MultiLevelConfigEntity> queryWrapper = new LambdaQueryWrapper<>();
		queryWrapper.eq(MultiLevelConfigEntity::getAgentId, agentId)
			.eq(MultiLevelConfigEntity::getAccountGroupId, accountGroupId)
			.eq(MultiLevelConfigEntity::getSymbol, symbol)
			.eq(MultiLevelConfigEntity::getRebateType, rebateType);
		return multiLevelConfigService.count(queryWrapper);
	}

	/**
	 * 公共方法：保存或更新多级配置
	 */
	private void saveOrUpdateMultiLevelConfigByManager(Long agentId, List<MultiLevelConfigDTO> multiLevelConfigDTOList, Long userId, SourceEnum sourceEnum) {
		multiLevelConfigDTOList.forEach(multiLevelConfigDTO -> {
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

		List<String> errorMessages = new ArrayList<>();
		Set<String> uniqueConfigs = new HashSet<>();
		for (MultiLevelConfigEntity dto : multiLevelConfigDTOList) {
			String uniqueKey = generateUniqueKey(dto);
			AgentAccountGroupEntity agentAccountGroupEntity = accountGroupService.getById(dto.getAccountGroupId());
			// 校验是否已经存在
			if (!uniqueConfigs.add(uniqueKey)) {
				errorMessages.add(String.format(
					"账户组=%s, 交易品种=%s,类型=%s已存在",
					null != agentAccountGroupEntity ? agentAccountGroupEntity.getGroupName() : "*", dto.getSymbol(), dto.getRebateType().getName()
				));
			}
		}
		if (!errorMessages.isEmpty()) {
			throw new IllegalArgumentException("字段重复: " + String.join("; ", errorMessages));
		}

		//如果当前的agentId和唯一KEY在数据库存在，不需要清空ID，如果不存在，说明首次新增，ID是上级的,需要清空
		multiLevelConfigDTOList.forEach(multiLevelConfigDTO -> {
			boolean exists = isCombinationExists(
				multiLevelConfigDTO.getAccountGroupId(),
				multiLevelConfigDTO.getSymbol(),
				multiLevelConfigDTO.getRebateType(),
				userId
			);
			if (!exists) {
				multiLevelConfigDTO.setId(null);
			}
		});

		if (!CollectionUtils.isEmpty(multiLevelConfigDTOList)) {
			multiLevelConfigDTOList.forEach(multiLevelConfigDTO -> {
				if (null == multiLevelConfigDTO.getId()) {
					long count = getCountByCriteria(userId, multiLevelConfigDTO.getAccountGroupId(), multiLevelConfigDTO.getSymbol(), multiLevelConfigDTO.getRebateType().getStatus());
					if (count > 0) {
						throw new IllegalArgumentException("数据重复,移除返佣配置后,请单击确定再新增修改。");
					}
				}
			});
		}
		// 1.获取层级关系
		Long parentAgentId = getParentAgentId(userId);
		List<Long> childAgentIds = getDirectChildAgentIds(userId);
		// 2.批量加载配置（1次上级查询 + 1次下级查询）
		Map<ConfigKey, BigDecimal> parentConfigMap = loadConfigMap(parentAgentId);
		Map<ConfigKey, List<BigDecimal>> childConfigMap = loadChildConfigs(childAgentIds);
		// 3.执行校验
		multiLevelConfigDTOList.forEach(dto -> {
			ConfigKey key = new ConfigKey(dto.getAccountGroupName(), dto.getSymbol(), dto.getRebateType());
			validateAgainstParent(dto.getRebateValue(), key, parentAgentId, parentConfigMap);
			validateAgainstChildren(dto.getRebateValue(), key, childAgentIds, childConfigMap);
		});
		// 4.持久化
		saveConfigs(userId, multiLevelConfigDTOList);
		//过滤出ID=空的数据，说明是新增，顶级代理商新增时，它下面的所有子级也跟着增加，然后初始化为0
		saveChildConfig(multiLevelConfigDTOList, userId);
	}

	/**
	 * 上级代理商新增返佣配置时，如果值不等于0,子级新增
	 *
	 * @param multiLevelConfigDTOList
	 * @param userId
	 */
	private void saveChildConfig(List<MultiLevelConfigDTO> multiLevelConfigDTOList, Long userId) {
		// 获取当前用户的直接下级代理ID列表
		List<Long> subAgentIds = usersClosureMapper.selectDirectChildren(userId);
		if (CollectionUtils.isEmpty(subAgentIds)) {
			return;
		}
		// 验证并获取有效的代理ID列表
		List<Long> allAgentIds = usersService.getValidAgentIds(subAgentIds);
		if (CollectionUtils.isEmpty(allAgentIds)) {
			return;
		}
		// 遍历每个子代理ID
		for (Long subAgentId : allAgentIds) {
			// 遍历每个配置DTO
			for (MultiLevelConfigDTO dto : multiLevelConfigDTOList) {
				// 跳过rebateValue为0的配置
				if (dto.getRebateValue() != null && dto.getRebateValue().compareTo(BigDecimal.ZERO) == 0) {
					continue;
				}
				// 构建唯一键查询条件
				LambdaQueryWrapper<MultiLevelConfigEntity> queryWrapper = new LambdaQueryWrapper<>();
				queryWrapper.eq(MultiLevelConfigEntity::getAgentId, subAgentId)
					.eq(MultiLevelConfigEntity::getAccountGroupId, dto.getAccountGroupId())
					.eq(MultiLevelConfigEntity::getSymbol, dto.getSymbol())
					.eq(MultiLevelConfigEntity::getRebateType, dto.getRebateType());
				// 检查是否已存在配置
				boolean exists = multiLevelConfigService.exists(queryWrapper);
				// 如果子级已存在则跳过
				if (exists) {
					continue;
				}
				// 创建新配置实体
				MultiLevelConfigEntity entity = new MultiLevelConfigEntity();
				entity.setAgentId(subAgentId);
				entity.setAccountGroupId(dto.getAccountGroupId());
				entity.setSymbol(dto.getSymbol());
				entity.setRebateType(dto.getRebateType());
				entity.setStatisticPeriod(dto.getStatisticPeriod());
				entity.setSortIndex(dto.getSortIndex());
				entity.setRebateValue(BigDecimal.ZERO);
				entity.setIsDeleted(0);
				// 处理账户组名称
				if (dto.getAccountGroupId() == -1) {
					entity.setAccountGroupName("*");
				} else {
					AgentAccountGroupEntity accountGroup = accountGroupService.getById(dto.getAccountGroupId());
					if (accountGroup != null) {
						entity.setAccountGroupName(accountGroup.getGroupName());
					}
				}
				// 保存或更新配置
				multiLevelConfigService.saveOrUpdate(entity);
			}
		}
	}

	private String generateUniqueKey(MultiLevelConfigEntity dto) {
		return dto.getAccountGroupId() + "-" + dto.getSymbol() + "-" + dto.getRebateType();
	}

	private boolean isCombinationExists(Long accountGroupId, String symbol, RebateTypeEnum rebateType, Long agentId) {
		QueryWrapper<MultiLevelConfigEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("agent_id", agentId);
		queryWrapper.eq("account_group_id", accountGroupId).eq("symbol", symbol).eq("rebate_type", rebateType.getStatus());
		return multiLevelConfigService.getBaseMapper().selectCount(queryWrapper) > 0;
	}

	// 核心校验逻辑
	private void validateAgainstParent(BigDecimal currentValue, ConfigKey key, Long parentAgentId,
									   Map<ConfigKey, BigDecimal> parentConfigMap) {
		if (parentAgentId == null) return;
		BigDecimal parentValue = parentConfigMap.get(key);
		if (parentValue != null && currentValue.compareTo(parentValue) > 0) {
			BigDecimal scaledCurrent = currentValue.setScale(2, RoundingMode.HALF_DOWN);
			BigDecimal scaledParent = parentValue.setScale(2, RoundingMode.HALF_DOWN);
			throw new IllegalArgumentException(
				String.format("%s,当前值%.2f大于你的上级值%.2f", key, scaledCurrent, scaledParent)
			);
		}
	}

	private void validateAgainstChildren(BigDecimal currentValue, ConfigKey key,
										 List<Long> childAgentIds, Map<ConfigKey, List<BigDecimal>> childConfigMap) {
		if (childAgentIds.isEmpty()) return;
		List<BigDecimal> childValues = childConfigMap.getOrDefault(key, Collections.emptyList());
		childValues.stream().filter(childValue -> currentValue.compareTo(childValue) < 0)
			.findFirst()
			.ifPresent(v -> {
				throw new IllegalArgumentException(
					String.format("%s,当前值%.2f小于你的下级值%.2f", key, currentValue, v)
				);
			});
	}

	// 数据访问封装
	private Long getParentAgentId(Long agentId) {
		return Optional.ofNullable(usersService.getById(agentId)).map(UsersEntity::getAgentId).orElse(null);
	}

	private List<Long> getDirectChildAgentIds(Long agentId) {
		List<Long> childrenId = usersClosureMapper.selectDirectChildren(agentId);
		return childrenId;
	}

	private Map<ConfigKey, BigDecimal> loadConfigMap(Long agentId) {
		if (agentId == null) return Collections.emptyMap();
		return multiLevelConfigService.list(Wrappers.<MultiLevelConfigEntity>lambdaQuery().eq(MultiLevelConfigEntity::getAgentId, agentId)).
			stream().collect(Collectors.toMap(e -> new ConfigKey(e.getAccountGroupName(), e.getSymbol(), e.getRebateType()), MultiLevelConfigEntity::getRebateValue));
	}

	private Map<ConfigKey, List<BigDecimal>> loadChildConfigs(List<Long> childAgentIds) {
		if (childAgentIds.isEmpty()) return Collections.emptyMap();
		return multiLevelConfigService.list(Wrappers.<MultiLevelConfigEntity>lambdaQuery().in(MultiLevelConfigEntity::getAgentId, childAgentIds)).stream().collect(Collectors.groupingBy(
			e -> new ConfigKey(e.getAccountGroupName(), e.getSymbol(), e.getRebateType()),
			Collectors.mapping(MultiLevelConfigEntity::getRebateValue, Collectors.toList())
		));
	}

	private void saveConfigs(Long userId, List<MultiLevelConfigDTO> dtos) {
		//允许顶级代理商删除所有返佣配置
		List<Long> groupAccountIds = dtos.stream()
			.map(MultiLevelConfigDTO::getAccountGroupId)
			.collect(Collectors.toList());
		List<MultiLevelConfigEntity> entities = new ArrayList();
		if (!CollectionUtils.isEmpty(groupAccountIds)) {
			List<AgentAccountGroupEntity> accountGroups = accountGroupService.listByIds(groupAccountIds);
			Map<Long, String> groupAccountNames = accountGroups.stream()
				.collect(Collectors.toMap(AgentAccountGroupEntity::getId, AgentAccountGroupEntity::getGroupName));
			entities = dtos.stream().map(dto -> {
				MultiLevelConfigEntity entity = new MultiLevelConfigEntity();
				BeanUtils.copyProperties(dto, entity);
				entity.setAgentId(userId);
				entity.setAccountGroupName(null != groupAccountNames.get(dto.getAccountGroupId()) ? groupAccountNames.get(dto.getAccountGroupId()) : "*");
				return entity;
			}).collect(Collectors.toList());
		}
		//如果是二级代理商，新增的值和原来不一样，不允许新增
		UsersEntity user = usersService.getById(userId);
		QueryWrapper<MultiLevelConfigEntity> multiLevelConfigEntityQueryWrapper = new QueryWrapper<>();
		multiLevelConfigEntityQueryWrapper.eq("agent_id", userId);
		List<MultiLevelConfigEntity> multiLevelConfigEntityList = multiLevelConfigService.list(multiLevelConfigEntityQueryWrapper);

		if (user.getAgentId().intValue() != 0) {
			if (!CollectionUtils.isEmpty(multiLevelConfigEntityList) && dtos.size() != multiLevelConfigEntityList.size()) {
				throw new IllegalArgumentException("非顶级代理商不允许修改");
			}
		}
		//如果是顶级代理商返佣配置删除，级联删它的所有下级的返佣配置
		List<MultiLevelConfigEntity> missingEntities = multiLevelConfigEntityList.stream()
			.filter(entity -> dtos.stream().noneMatch(dto ->
				entity.getAccountGroupId().equals(dto.getAccountGroupId()) &&
					entity.getSymbol().equals(dto.getSymbol()) &&
					entity.getRebateType().equals(dto.getRebateType())))
			.collect(Collectors.toList());
		if (!missingEntities.isEmpty()) {
			missingEntities.forEach(multiLevelConfigEntity -> {
				List<Long> userIds = usersClosureMapper.getChildOrMeByAncestors(userId);
				int deletedRows = multiLevelConfigService.getBaseMapper().delete(new QueryWrapper<MultiLevelConfigEntity>().in("agent_id", userIds)
					.eq("account_group_id", multiLevelConfigEntity.getAccountGroupId())
					.eq("symbol", multiLevelConfigEntity.getSymbol())
					.eq("rebate_type", multiLevelConfigEntity.getRebateType()));
				if (deletedRows <= 0) {
					throw new IllegalArgumentException("操作失败，请稍候再试");
				}
			});
		}
		multiLevelConfigService.saveOrUpdateBatch(entities);
	}

	// 不可变配置键（替代ConfigDimension）
	@Value
	private static class ConfigKey {
		String accountGroupName;
		String symbol;
		RebateTypeEnum rebateType;

		@Override
		public String toString() {
			return String.format("账户组:%s,交易品种组:%s,类型:%s", accountGroupName, symbol, rebateType.getName());
		}
	}
}
