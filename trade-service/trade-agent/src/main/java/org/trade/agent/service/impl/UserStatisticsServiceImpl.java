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

import com.alibaba.cloud.commons.lang.StringUtils;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Param;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.StringUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.trade.agent.context.BaseRecordVO;
import org.trade.agent.count.AgentClosureRelation;
import org.trade.agent.count.AgentCommissionTotal;
import org.trade.agent.count.AgentFundStats;
import org.trade.agent.count.AgentTradeStats;
import org.trade.agent.dto.*;
import org.trade.agent.entity.CommissionRecordsEntity;
import org.trade.agent.entity.LevelConfigEntity;
import org.trade.agent.entity.UserStatisticsEntity;
import org.trade.agent.entity.UsersEntity;
import org.trade.agent.enums.LevelTypeEnum;
import org.trade.agent.enums.SourceEnum;
import org.trade.agent.enums.UserTypeEnum;
import org.trade.agent.excel.UserStatisticsExcel;
import org.trade.agent.mapper.*;
import org.trade.agent.service.*;
import org.trade.agent.util.DateTimeUtils;
import org.trade.agent.util.EvaluationPeriodCalculator;
import org.trade.agent.vo.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 用户交易统计表 服务实现类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Service
@RefreshScope
@Slf4j
public class UserStatisticsServiceImpl extends ServiceImpl<UserStatisticsMapper, UserStatisticsEntity> implements IUserStatisticsService {

	@Resource
	private IUsersService usersService;

	@Resource
	private IWithdrawalRecordService withdrawalRecordService;

	@Resource
	private ICommissionRecordsService commissionRecordsService;

	@Resource
	private ILevelConfigService levelConfigService;

	@Resource
	private ITradeRecordsService tradeRecordsService;

	@Resource
	private UsersClosureMapper usersClosureMapper;


	@Resource
	private FundRecordsMapper agentFundRecordMapper;

	@Resource
	private UsersClosureMapper agentClosureMapper;

	@Resource
	private CommissionRecordsMapper agentCommissionMapper;

	@Resource
	private TradeRecordsMapper tradeRecordsMapper;

	@Resource
	private TradeRecordsMapper agentTradeRecordMapper;

	@Override
	public IPage<UserStatisticsVO> selectUserStatisticsPage(IPage<UserStatisticsVO> page, UserStatisticsVO userStatistics) {
		return page.setRecords(baseMapper.selectUserStatisticsPage(page, userStatistics));
	}


	@Override
	public List<UserStatisticsExcel> exportUserStatistics(Wrapper<UserStatisticsEntity> queryWrapper) {
		List<UserStatisticsExcel> userStatisticsList = baseMapper.exportUserStatistics(queryWrapper);
		//userStatisticsList.forEach(userStatistics -> {
		//	userStatistics.setTypeName(DictCache.getValue(DictEnum.YES_NO, UserStatistics.getType()));
		//});
		return userStatisticsList;
	}

	@Override
	public IPage<AgentCommissionRecordsVO> commissionDetailsListPage(IPage<AgentCommissionRecordsVO> page) {
		log.info("首页返佣明细入参={}", JSON.toJSON(AuthUtil.getUserId()));
		Long agentId = AuthUtil.getUserId();
		List<AgentCommissionRecordsVO> agentCommissionRecordsVOS = commissionRecordsService.commissionDetailsListPage(page, agentId);
		if (!CollectionUtils.isEmpty(agentCommissionRecordsVOS)) {
			agentCommissionRecordsVOS.forEach(agentCommissionRecordsVO -> {
				agentCommissionRecordsVO.setSettlementTime(agentCommissionRecordsVO.getCreateTime());
			});
		}
		return page.setRecords(agentCommissionRecordsVOS);
	}

	@Override
	public UserStatisticsVO countData() {
		log.info("首页统计");
		UserStatisticsVO userStatisticsVO = new UserStatisticsVO();
		UsersEntity usersEntity = usersService.lambdaQuery().eq(UsersEntity::getId, AuthUtil.getUserId()).one();
		UsersVO usersVO = withdrawalRecordService.queryMoney();
		if (null != usersVO) {
			userStatisticsVO.setWalletBalance(usersVO.getWalletBalance());
		}
		//合作伙伴等级
		SubUsersDTO subUsersDTO = new SubUsersDTO();
		subUsersDTO.setUserId(AuthUtil.getUserId());
		LevelConfigEntity levelConfigEntity = null;
		if (null != usersEntity.getLevelId()) {
			levelConfigEntity = levelConfigService.getById(usersEntity.getLevelId());
		}
		AgentLevelConfigVO levelConfigVO = usersService.agentRebateStandardsQuery(subUsersDTO, levelConfigEntity);
		//代理商等级信息设置
		userStatisticsVO.setAgentLevelConfigVO(levelConfigVO);
		if (usersEntity.getLevelMode().equals(LevelTypeEnum.SINGLE) || usersEntity.getLevelMode().equals(LevelTypeEnum.SINGLE_MULTIPLE)) {
			//合作伙伴等级统计，等级才有
			setTradeDataCount(levelConfigVO, userStatisticsVO, levelConfigEntity);
		}
		InvitationCountVO invitationCountVO = usersService.invitationCount(AuthUtil.getUserId());
		AgentCommissionTotal agentCommissionTotal = agentCommissionMapper.getOneTotalCommissionByUserIds(Collections.singletonList(AuthUtil.getUserId()), null, null);
		if (usersEntity.getLevelMode().equals(LevelTypeEnum.MULTIPLE) || usersEntity.getLevelMode().equals(LevelTypeEnum.SINGLE_MULTIPLE)) {
			//合作伙伴信息，多层级才有
			AgentMultiLevelVO agentMultiLevelVO = new AgentMultiLevelVO();
			agentMultiLevelVO.setTotalAccumulatedCommission(agentCommissionTotal.getTotalCommission());
			List<AgentClosureRelation> closureRelations = usersClosureMapper.getDescendantsByAncestors(Collections.singletonList(AuthUtil.getUserId()));
			List<Long> allUserIds = closureRelations.stream()
				.map(AgentClosureRelation::getDescendant)
				.collect(Collectors.toList());
			if (!CollectionUtils.isEmpty(allUserIds)) {
				AgentFundStats agentFundStats = agentFundRecordMapper.selectOneFundStatsByUserIdsAndTime(allUserIds, new UsersDTO());
				if (null != agentFundStats) {
					agentMultiLevelVO.setTotalDeposit(null != agentFundStats.getTotalDeposit() ? agentFundStats.getTotalDeposit().setScale(2, RoundingMode.HALF_DOWN) : BigDecimal.ZERO);
					agentMultiLevelVO.setTotalWithdrawal(agentFundStats.getTotalWithdrawal().setScale(2, RoundingMode.HALF_DOWN));
					//总出入金
					agentMultiLevelVO.setNetDeposit(agentFundStats.getTotalDeposit().subtract(agentFundStats.getTotalWithdrawal().abs()).setScale(2, RoundingMode.HALF_DOWN));
				}
			}
			if (null != agentCommissionTotal) {
				//累计产生佣金
				agentMultiLevelVO.setTotalAccumulatedCommission(null != agentMultiLevelVO.getTotalAccumulatedCommission() ? agentMultiLevelVO.getTotalAccumulatedCommission().setScale(2, RoundingMode.HALF_DOWN) : BigDecimal.ZERO);
			}
			if (!CollectionUtils.isEmpty(allUserIds)) {
				AgentTradeStats agentTradeStats = tradeRecordsMapper.selectOneTradeStatsByUserIdsAndTime(allUserIds, new UsersDTO());
				if (null != agentTradeStats) {
					//交易量
					agentMultiLevelVO.setTradingVolume(null != agentTradeStats.getTotalTradeVolume() ? agentTradeStats.getTotalTradeVolume().setScale(2, RoundingMode.HALF_DOWN) : BigDecimal.ZERO);
				}
			}
			if (null != invitationCountVO) {
				//直间接邀请人数
				agentMultiLevelVO.setTotalNumberOfClients(invitationCountVO.getTotalSuccessfulInvitations());
			}
			InvitationCountVO result = usersService.invitationSignleCount(AuthUtil.getUserId());
			if (result != null) {
				//直接邀请人数
				agentMultiLevelVO.setNumberOfInvitedClients(result.getTotalSuccessfulInvitations());
			}
			userStatisticsVO.setAgentMultiLevelVO(agentMultiLevelVO);
		}
		//设置邀请数据
		InvitationCountVO voResult = new InvitationCountVO();
		if (null != invitationCountVO) {
			//今日新增邀请人数
			voResult.setTodaySuccessfulInvitations(invitationCountVO.getTodaySuccessfulInvitations());
			//总邀请成功人数
			voResult.setTotalSuccessfulInvitations(invitationCountVO.getTotalSuccessfulInvitations());
		}
		if (null != agentCommissionTotal) {
			//总佣金
			voResult.setTotalEarnedCommission(null != agentCommissionTotal.getTotalCommission() ? agentCommissionTotal.getTotalCommission().setScale(2, RoundingMode.HALF_DOWN) : BigDecimal.ZERO);
		}
		Date today = new Date();

		Calendar calStart = Calendar.getInstance();
		calStart.setTime(today);
		calStart.set(Calendar.HOUR_OF_DAY, 0);
		calStart.set(Calendar.MINUTE, 0);
		calStart.set(Calendar.SECOND, 0);
		calStart.set(Calendar.MILLISECOND, 0);
		Date startOfDay = calStart.getTime();

		Calendar calEnd = Calendar.getInstance();
		calEnd.setTime(today);
		calEnd.set(Calendar.HOUR_OF_DAY, 23);
		calEnd.set(Calendar.MINUTE, 59);
		calEnd.set(Calendar.SECOND, 59);
		calEnd.set(Calendar.MILLISECOND, 999);
		Date endOfDay = calEnd.getTime();

		AgentCommissionTotal agentCommissionTotalToday = agentCommissionMapper.getOneTotalCommissionByUserIds(Collections.singletonList(AuthUtil.getUserId()), startOfDay, endOfDay);
		if (null != agentCommissionTotalToday) {
			//今日新增佣金
			voResult.setTodayNewCommission(null != agentCommissionTotalToday.getTotalCommission() ? agentCommissionTotalToday.getTotalCommission().setScale(2, RoundingMode.HALF_DOWN) : BigDecimal.ZERO);
		}
		userStatisticsVO.setInvitationCountVO(voResult);
		return userStatisticsVO;
	}

	private void setTradeDataCount(AgentLevelConfigVO levelConfigVO, UserStatisticsVO userStatisticsVO, LevelConfigEntity levelConfigEntity) {
		LevelConfigCountVO levelConfigCountVO = new LevelConfigCountVO();
		BeanUtils.copyProperties(levelConfigVO, levelConfigCountVO);
		//下个统计周期剩余天数
		EvaluationPeriodVO evaluationPeriodVO = EvaluationPeriodCalculator.calculateTimeRange(levelConfigEntity.getEvaluationPeriod());
		levelConfigCountVO.setLevelName(levelConfigVO.getLevelName());
		levelConfigCountVO.setRemainingDays(null != evaluationPeriodVO && evaluationPeriodVO.getDaysUntilNext() != null ? evaluationPeriodVO.getDaysUntilNext() : 0l);
		QueryWrapper<UsersEntity> userQueryWrapper = new QueryWrapper<>();
		userQueryWrapper.eq("agent_id", AuthUtil.getUserId());
		List<UsersEntity> usersEntities = usersService.getBaseMapper().selectList(userQueryWrapper);
		List<Long> userIds = usersEntities.stream().map(UsersEntity::getId).collect(Collectors.toList());
		userIds.add(AuthUtil.getUserId());
		BaseRecordVO baseRecord = tradeRecordsService.getUserTradeCount(userIds, evaluationPeriodVO.getCurrentStartTime(), evaluationPeriodVO.getCurrentEndTime());
		if (null != baseRecord) {
			//交易量，交易人数，净值
			levelConfigCountVO.setAchievedTradeVolume(baseRecord.getTradeVolume());
			levelConfigCountVO.setAchievedUserCount(baseRecord.getTradeNumber());
			levelConfigCountVO.setAchievedNetValue(baseRecord.getNetValue());
		}
		//净入金
		UsersDTO usersDto = new UsersDTO();
		usersDto.setStartTime(DateTimeUtils.convertLocalDateTimeToString(evaluationPeriodVO.getCurrentStartTime()));
		usersDto.setEndTime(DateTimeUtils.convertLocalDateTimeToString(evaluationPeriodVO.getCurrentEndTime()));
		AgentFundStats agentFundStats = agentFundRecordMapper.selectOneFundStatsByUserIdsAndTime(Collections.singletonList(AuthUtil.getUserId()), usersDto);
		if (null != agentFundStats) {
			levelConfigCountVO.setAchievedNetDeposit(agentFundStats.getTotalDeposit().subtract(agentFundStats.getTotalWithdrawal()));
		}
		userStatisticsVO.setLevelConfigCountVO(levelConfigCountVO);
	}

	@Override
	public List<InvitesVO> invitesCount(InvitesCountDTO invitesCountDTO) {
		log.info("邀请折线图统计");
		//等级模式统计直接邀请的人数，多层级模式统计直接间接邀请人数
		invitesCountDTO.setAgentId(AuthUtil.getUserId());
		UsersEntity usersEntity = usersService.getById(AuthUtil.getUserId());
		if (null == usersEntity.getLevelMode()) {
			return null;
		}
		List<InvitesVO> invitesVOList;
		switch (usersEntity.getLevelMode()) {
			case SINGLE:
				invitesVOList = usersService.selectInvitesCount(invitesCountDTO);
				break;
			case SINGLE_MULTIPLE:
			case MULTIPLE:
				invitesVOList = usersService.getInvitesMultiLevelByTimeType(invitesCountDTO);
				break;
			default:
				return Collections.emptyList();
		}
		return invitesVOList;
	}

	@Override
	public AgentCountVO agentCount(UsersDTO usersDTO) {
		AgentCountVO agentCountVO = new AgentCountVO();
		if (StringUtils.isEmpty(usersDTO.getUserUid()) && StringUtils.isEmpty(usersDTO.getUserName())
			&& StringUtils.isEmpty(usersDTO.getPhone()) && StringUtils.isEmpty(usersDTO.getEmail())) {
			//无搜索条件取所有统计
			// 出入金记录
			usersDTO.setUserType(UserTypeEnum.AGENT);
			FundRecordsCountVO fundRecordsCountVO = agentFundRecordMapper.selectTotalFundRecordByTime(usersDTO);
			if (null != fundRecordsCountVO) {
				agentCountVO.setTotalDeposit(fundRecordsCountVO.getTotalDeposit() != null ? fundRecordsCountVO.getTotalDeposit() : BigDecimal.ZERO);
				BigDecimal totalWithdrawal = fundRecordsCountVO.getTotalWithdrawal().abs();
				agentCountVO.setTotalWithdrawal(totalWithdrawal != null ? totalWithdrawal : BigDecimal.ZERO);
				BigDecimal totalDeposit = fundRecordsCountVO.getTotalDeposit();
				agentCountVO.setNetDeposit((totalDeposit != null ? totalDeposit : BigDecimal.ZERO).subtract(agentCountVO.getTotalWithdrawal().abs()).setScale(2, RoundingMode.HALF_DOWN));
			}
			// 交易数据

			TradeRecordsVO tradeRecordsVO = tradeRecordsMapper.selectTotalTradeRecordsByTime(usersDTO);
			if (null != tradeRecordsVO) {
				agentCountVO.setTradingVolume(tradeRecordsVO.getTradeVolume());
				agentCountVO.setProfitLoss(tradeRecordsVO.getRealizedProfitLoss() != null ? tradeRecordsVO.getRealizedProfitLoss() : BigDecimal.ZERO);
				agentCountVO.setHandlingFee(tradeRecordsVO.getHandlingFees() != null ? tradeRecordsVO.getHandlingFees() : BigDecimal.ZERO);
			}
			CommissionRecordsDTO commissionRecordsDTO = new CommissionRecordsDTO();
			BeanUtils.copyProperties(usersDTO, commissionRecordsDTO);
			commissionRecordsDTO.setSettlementStartTime(usersDTO.getStartTime());
			commissionRecordsDTO.setSettlementEndTime(usersDTO.getEndTime());
			commissionRecordsDTO.setSourceType(SourceEnum.MANAGER);
			commissionRecordsDTO.setAgentId(null);
			CommissionRecordsCountVO commissionRecordsCountVO = commissionRecordsService.commissionRecordsCount(commissionRecordsDTO);
			if (null != commissionRecordsCountVO) {
				agentCountVO.setSettledCommission(commissionRecordsCountVO.getSettledCommission());
				agentCountVO.setTradingVolume(commissionRecordsCountVO.getTradingVolume());
				agentCountVO.setUnsettledCommission(commissionRecordsCountVO.getUnsettledCommission());
			}
		} else {
			//搜索，查自己和子级的统计
			QueryWrapper<UsersEntity> queryWrapper = new QueryWrapper<>();
			if (!StringUtils.isEmpty(usersDTO.getUserUid())) {
				queryWrapper.and(wrapper -> wrapper.eq("user_uid", usersDTO.getUserUid()));
			}
			if (!StringUtils.isEmpty(usersDTO.getUserName())) {
				queryWrapper.and(wrapper -> wrapper.like("user_name", usersDTO.getUserName()));
			}
			if (!StringUtils.isEmpty(usersDTO.getPhone())) {
				queryWrapper.and(wrapper -> wrapper.eq("phone", usersDTO.getPhone()));
			}
			if (!StringUtils.isEmpty(usersDTO.getEmail())) {
				queryWrapper.and(wrapper -> wrapper.eq("email", usersDTO.getEmail()));
			}
			List<UsersEntity> usersVOList = usersService.list(queryWrapper);
			if (CollectionUtils.isEmpty(usersVOList)) {
				return new AgentCountVO();
			}
			//列表所有用户ID
			List<Long> originalAgentIds = usersVOList.stream()
				.map(UsersEntity::getId)
				.collect(Collectors.toList());

			//批量获取所有后代ID关系（包含自己）
			List<AgentClosureRelation> closureRelations = agentClosureMapper.getDescendantsByAncestors(originalAgentIds);
			//构建代理商->后代ID的映射关系
			Map<Long, List<Long>> agentDescendantsMap = closureRelations.stream()
				.collect(Collectors.groupingBy(
					AgentClosureRelation::getAncestor,
					Collectors.mapping(AgentClosureRelation::getDescendant, Collectors.toList())
				));
			//列表用户所有后代
			Set<Long> allUserIds = closureRelations.stream()
				.map(AgentClosureRelation::getDescendant)
				.collect(Collectors.toSet());
			//批量查询资金记录
			List<AgentFundStats> agentFundStats = agentFundRecordMapper.selectFundStatsByUserIds(new ArrayList<>(allUserIds), usersDTO);
			//批量查询交易记录
			List<AgentTradeStats> agentTradeStats = agentTradeRecordMapper.selectTradeStatsByUserIds(new ArrayList<>(allUserIds), usersDTO);
			//未结算佣金,已结算佣金
			CommissionRecordsDTO commissionRecordsDTO = new CommissionRecordsDTO();
			commissionRecordsDTO.setUserIds(originalAgentIds);
			commissionRecordsDTO.setSettlementStartTime(usersDTO.getStartTime());
			commissionRecordsDTO.setSettlementEndTime(usersDTO.getEndTime());
			CommissionRecordsCountVO commissionRecordsCountVO = agentCommissionMapper.commissionRecordsCount(commissionRecordsDTO);
			if (null != commissionRecordsCountVO) {
				agentCountVO.setUnsettledCommission(commissionRecordsCountVO.getUnsettledCommission());
				agentCountVO.setSettledCommission(commissionRecordsCountVO.getSettledCommission());
			}
			BigDecimal totalDepsit = agentFundStats.stream()
				.map(AgentFundStats::getTotalDeposit)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
			BigDecimal totalWithdrawal = agentFundStats.stream()
				.map(AgentFundStats::getTotalWithdrawal)
				.reduce(BigDecimal.ZERO, BigDecimal::add);

			BigDecimal totalTradeVolume = agentTradeStats.stream()
				.map(AgentTradeStats::getTotalTradeVolume)
				.reduce(BigDecimal.ZERO, BigDecimal::add);

			BigDecimal totalHandlingFees = agentTradeStats.stream()
				.map(AgentTradeStats::getTotalHandlingFees)
				.reduce(BigDecimal.ZERO, BigDecimal::add);

			BigDecimal totalRealizedProfitLoss = agentTradeStats.stream()
				.map(AgentTradeStats::getTotalRealizedProfitLoss)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
			//设置结果值
			agentCountVO.setTradingVolume(totalTradeVolume);
			agentCountVO.setHandlingFee(totalHandlingFees);
			agentCountVO.setProfitLoss(totalRealizedProfitLoss);
			agentCountVO.setTotalWithdrawal(totalWithdrawal);
			agentCountVO.setTotalDeposit(totalDepsit);
			agentCountVO.setNetDeposit(totalDepsit.subtract(totalWithdrawal));
		}
		//名下累计产生佣金
		QueryWrapper<UsersEntity> queryWrapper = new QueryWrapper<>();
		if (StringUtils.isEmpty(usersDTO.getUserUid()) && StringUtils.isEmpty(usersDTO.getUserName())
			&& StringUtils.isEmpty(usersDTO.getPhone()) && StringUtils.isEmpty(usersDTO.getEmail())) {
			usersDTO.setAgentId(0l);
			queryWrapper.eq("agent_id", 0);
		}
		if (!StringUtils.isEmpty(usersDTO.getUserUid())) {
			queryWrapper.and(wrapper -> wrapper.eq("user_uid", usersDTO.getUserUid()));
		}
		if (!StringUtils.isEmpty(usersDTO.getUserName())) {
			queryWrapper.and(wrapper -> wrapper.like("user_name", usersDTO.getUserName()));
		}
		if (!StringUtils.isEmpty(usersDTO.getPhone())) {
			queryWrapper.and(wrapper -> wrapper.eq("phone", usersDTO.getPhone()));
		}
		if (!StringUtils.isEmpty(usersDTO.getEmail())) {
			queryWrapper.and(wrapper -> wrapper.eq("email", usersDTO.getEmail()));
		}
		List<UsersEntity> usersVOList = usersService.list(queryWrapper);
		if (!CollectionUtils.isEmpty(usersVOList)) {
			//列表所有用户ID
			List<Long> originalAgentId = usersVOList.stream()
				.map(UsersEntity::getId)
				.collect(Collectors.toList());
			//批量获取所有后代ID关系（包含自己）
			List<AgentClosureRelation> closureRelation = agentClosureMapper.getDescendantsByAncestors(originalAgentId);
			//列表用户所有后代
			Set<Long> allUserId = closureRelation.stream()
				.map(AgentClosureRelation::getDescendant)
				.collect(Collectors.toSet());
			//名下客户和自己累计给自己产生了多少佣金
			Map<Long, BigDecimal> totalSubUserCommissionMap = allUserId.isEmpty()
				? new HashMap<>()
				: agentCommissionMapper
				.getSubUserCommissionsByAgentIds(new ArrayList<>(allUserId), usersDTO)
				.stream()
				.collect(Collectors.toMap(
					AgentCommissionTotal::getUserId,
					AgentCommissionTotal::getTotalCommission
				));
			BigDecimal accumulatedCommission = BigDecimal.ZERO;
			if (!CollectionUtils.isEmpty(usersVOList)) {
				for (UsersEntity usersEntity : usersVOList) {
					BigDecimal totalSubCommission = totalSubUserCommissionMap.getOrDefault(usersEntity.getId(), BigDecimal.ZERO);
					accumulatedCommission = accumulatedCommission.add(totalSubCommission);
				}
			}
			agentCountVO.setAccumulatedCommission(accumulatedCommission);
		}

		return agentCountVO;
	}

	@Override
	public List<CommissionDataVO> commissionLineCount(InvitesCountDTO invitesCountDTO) {
		log.info("佣金折线图");
		//设置佣金折线数据
		List<CommissionDataVO> commissionDataVOList = commissionRecordsService.commissionLineCount(invitesCountDTO);
		return commissionDataVOList;
	}

	@Override
	public AgentCountVO userCount(UsersCountDTO usersCountDTO) {
		UsersDTO usersDTO = new UsersDTO();
		BeanUtils.copyProperties(usersCountDTO, usersDTO);
		AgentCountVO agentCountVO = new AgentCountVO();
		// 获取客户数量
		Long numberOfCustomers = baseMapper.numberOfCustomers(usersDTO);
		agentCountVO.setNumberOfCustomers(numberOfCustomers != null ? numberOfCustomers : 0L);
		// 出入金记录
		FundRecordsCountVO fundRecordsCountVO = agentFundRecordMapper.selectUserTotalFundRecordByTime(usersDTO);
		if (null != fundRecordsCountVO) {
			agentCountVO.setTotalDeposit(fundRecordsCountVO.getTotalDeposit() != null ? fundRecordsCountVO.getTotalDeposit() : BigDecimal.ZERO);
			BigDecimal totalWithdrawal = fundRecordsCountVO.getTotalWithdrawal().abs();
			agentCountVO.setTotalWithdrawal(totalWithdrawal != null ? totalWithdrawal : BigDecimal.ZERO);
			BigDecimal totalDeposit = fundRecordsCountVO.getTotalDeposit();
			agentCountVO.setNetDeposit((totalDeposit != null ? totalDeposit : BigDecimal.ZERO).subtract(agentCountVO.getTotalWithdrawal()).setScale(2, RoundingMode.HALF_DOWN));
		}
		// 交易数据
		TradeRecordsVO tradeRecordsVO = tradeRecordsMapper.selectUserTotalTradeRecordsByTime(usersDTO);
		if (null != tradeRecordsVO) {
			agentCountVO.setTradingVolume(tradeRecordsVO.getTradeVolume());
			agentCountVO.setProfitLoss(tradeRecordsVO.getRealizedProfitLoss() != null ? tradeRecordsVO.getRealizedProfitLoss() : BigDecimal.ZERO);
			agentCountVO.setHandlingFee(tradeRecordsVO.getHandlingFees() != null ? tradeRecordsVO.getHandlingFees() : BigDecimal.ZERO);
		}
		return agentCountVO;
	}

}
