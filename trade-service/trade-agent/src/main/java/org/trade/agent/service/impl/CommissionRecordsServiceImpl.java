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

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.core.redis.lock.LockType;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.utils.CollectionUtil;
import org.springblade.core.tool.utils.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.trade.agent.constant.KeyConstant;
import org.trade.agent.context.VirtualRecord;
import org.trade.agent.count.AgentClosureRelation;
import org.trade.agent.dto.CommissionRecordsDTO;
import org.trade.agent.dto.InvitesCountDTO;
import org.trade.agent.dto.MoneyChangeDTO;
import org.trade.agent.dto.SubCommissionRecordsDTO;
import org.trade.agent.entity.*;
import org.trade.agent.enums.*;
import org.trade.agent.excel.CommissionRecordsExcel;
import org.trade.agent.mapper.*;
import org.trade.agent.service.ICommissionRecordsService;
import org.trade.agent.service.IMultiLevelConfigService;
import org.trade.agent.service.IUsersService;
import org.trade.agent.service.IWithdrawalRecordService;
import org.trade.agent.service.template.LevelRebateTemplate;
import org.trade.agent.service.template.MultiLevelRebateTemplate;
import org.trade.agent.util.DateTimeUtils;
import org.trade.agent.util.InstantPeriodHelper;
import org.trade.agent.util.TimePeriod;
import org.trade.agent.util.TimePeriodHelper;
import org.trade.agent.vo.*;

import javax.annotation.Resource;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 代理商返佣记录表 服务实现类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Service
@Slf4j
public class CommissionRecordsServiceImpl extends ServiceImpl<CommissionRecordsMapper, CommissionRecordsEntity> implements ICommissionRecordsService {
	@Autowired
	private TradeRecordsMapper tradeRecordMapper;

	@Autowired
	private LevelRebateTemplate levelTemplate;
	@Autowired
	private MultiLevelRebateTemplate multiLevelTemplate;

	@Autowired
	private FundRecordsMapper fundRecordsMapper;

	@Resource
	private RebateConfigMapper rebateConfigMapper;

	@Resource
	@Lazy
	private IUsersService usersService;

	@Resource
	private IWithdrawalRecordService withdrawalRecordService;

	@Resource
	private IMultiLevelConfigService multiLevelConfigService;

	@Resource
	private UsersClosureMapper usersClosureMapper;

	@Resource
	private RedisTemplate redisTemplate;

	@Override
	public IPage<CommissionRecordsVO> selectCommissionRecordsPage(IPage<CommissionRecordsVO> page, CommissionRecordsDTO commissionRecordsDTO) {
		log.info("返佣记录查询入参={}", JSON.toJSON(commissionRecordsDTO));
		UsersEntity usersEntity = usersService.getById(commissionRecordsDTO.getAgentId());
		// 处理用户类型和跳转类型
		handleUserType(commissionRecordsDTO, usersEntity);
		// 查询佣金记录
		List<CommissionRecordsVO> commissionRecordsVOList = baseMapper.selectCommissionRecordsPage(page, commissionRecordsDTO);
		// 设置预计结算时间
		if (!CollectionUtils.isEmpty(commissionRecordsVOList)) {
			commissionRecordsVOList.forEach(this::setEstimatedSettlementTime);
		}
		return page.setRecords(commissionRecordsVOList);
	}
	// 处理用户类型和跳转类型
	private void handleUserType(CommissionRecordsDTO commissionRecordsDTO, UsersEntity usersEntity) {
		Long agentId = commissionRecordsDTO.getAgentId();
		Long currentUserId = AuthUtil.getUserId();
		if (usersEntity != null && UserTypeEnum.USER.equals(usersEntity.getUserType())) {
			handleUserTypeForUser(commissionRecordsDTO, agentId, currentUserId);
		} else if (JumpEnum.GC.equals(commissionRecordsDTO.getJumpType())) {
			handleJumpTypeGC(commissionRecordsDTO, agentId, currentUserId);
		} else if (JumpEnum.CL.equals(commissionRecordsDTO.getJumpType())) {
			commissionRecordsDTO.setAgentId(agentId); // 代理商后台查看自己的佣金数据
		} else {
			handleDefaultCase(commissionRecordsDTO, currentUserId);
		}
	}

	// 处理普通用户的佣金查询逻辑
	private void handleUserTypeForUser(CommissionRecordsDTO commissionRecordsDTO, Long agentId, Long currentUserId) {
		if (SourceEnum.AGENT.equals(commissionRecordsDTO.getSourceType())) {
			List<Long> userIds = usersClosureMapper.selectTopUserId(agentId, currentUserId);
			if (!CollectionUtils.isEmpty(userIds)) {
				userIds.add(agentId);
			}
			commissionRecordsDTO.setUserId(agentId);
			commissionRecordsDTO.setAgentId(null);
			commissionRecordsDTO.setUserIdList(userIds);
		} else {
			commissionRecordsDTO.setUserId(agentId);
			commissionRecordsDTO.setAgentId(null);
		}
	}

	// 处理跳转类型产生佣金的逻辑
	private void handleJumpTypeGC(CommissionRecordsDTO commissionRecordsDTO, Long agentId, Long currentUserId) {
		handleUserTypeForUser(commissionRecordsDTO, agentId, currentUserId);
	}

	// 处理默认情况
	private void handleDefaultCase(CommissionRecordsDTO commissionRecordsDTO, Long currentUserId) {
		//代理商或者返佣记录弹窗
		if (SourceEnum.AGENT.equals(commissionRecordsDTO.getSourceType()) || JumpEnum.CR.equals(commissionRecordsDTO.getJumpType())) {
			commissionRecordsDTO.setUserIds(Collections.singletonList(currentUserId));
		}
	}

	// 设置预计结算时间
	private void setEstimatedSettlementTime(CommissionRecordsVO commissionRecordsVO) {
		Date orderTime = commissionRecordsVO.getOrderTime();
		Date estimatedSettlementTime = DateTimeUtils.getEstimatedSettlementTime(commissionRecordsVO.getStatisticPeriod(), orderTime);
		commissionRecordsVO.setEstimatedSettlementTime(estimatedSettlementTime);
	}
	@Override
	public List<CommissionRecordsExcel> exportCommissionRecords(Wrapper<CommissionRecordsEntity> queryWrapper) {
		List<CommissionRecordsExcel> commissionRecordsList = baseMapper.exportCommissionRecords(queryWrapper);
		//commissionRecordsList.forEach(commissionRecords -> {
		//	commissionRecords.setTypeName(DictCache.getValue(DictEnum.YES_NO, CommissionRecords.getType()));
		//});
		return commissionRecordsList;
	}

	@Override
	public CommissionRecordsCountVO commissionRecordsCount(CommissionRecordsDTO commissionRecordsDTO) {
		log.info("佣金统计入参={}", JSON.toJSON(commissionRecordsDTO));
		UsersEntity usersEntity = usersService.getById(commissionRecordsDTO.getAgentId());
		/**
		 * 普通用户查它的产生的返佣明细
		 */
		if (null != usersEntity && usersEntity.getUserType().equals(UserTypeEnum.USER)) {
			commissionRecordsDTO.setUserUid(null != usersEntity ? usersEntity.getUserUid() : null);
			commissionRecordsDTO.setAgentId(null);
		}
		if (commissionRecordsDTO.getSourceType().equals(SourceEnum.AGENT)) {
//			List<AgentClosureRelation> closureRelations = usersClosureMapper.getDescendantsByAncestors(Collections.singletonList(AuthUtil.getUserId()));
//			List<Long> allUserIds = closureRelations.stream()
//				.map(AgentClosureRelation::getDescendant)
//				.collect(Collectors.toList());
			List<Long> allUserIds = new ArrayList<>();
			Long currentUserId = AuthUtil.getUserId();
//			if (CollectionUtil.isEmpty(allUserIds)) {
//				allUserIds = new ArrayList<>();
//			}
			allUserIds.add(currentUserId);
			commissionRecordsDTO.setUserIds(allUserIds);
		}
		CommissionRecordsCountVO commissionRecordsGroupCountVO = baseMapper.commissionRecordsGroupCount(commissionRecordsDTO);
		CommissionRecordsCountVO commissionRecordsCountVO = baseMapper.commissionRecordsCount(commissionRecordsDTO);
		if (null != commissionRecordsCountVO) {
			if (commissionRecordsGroupCountVO != null) {
				commissionRecordsCountVO.setTradingVolume(commissionRecordsGroupCountVO.getTradingVolume());
				commissionRecordsCountVO.setProfitLossAmount(commissionRecordsGroupCountVO.getProfitLossAmount());
			}
		}
		return commissionRecordsCountVO;
	}

	@Override
	public List<CommissionRecordsVO> subUserList(SubCommissionRecordsDTO subCommissionRecordsDTO) {
		CommissionRecordsVO commissionRecordsVO = new CommissionRecordsVO();
		List<CommissionRecordsVO> commissionRecordsVOList = new ArrayList<>();
		commissionRecordsVOList.add(commissionRecordsVO);
		return commissionRecordsVOList;
	}

	@Override
	public void processRebate() {
		// 获取所有需要处理的时间周期
		List<TimePeriod> periods = TimePeriodHelper.getActivePeriods();
		// 批量处理每个周期
		periods.forEach(period -> {
			//处理交易记录
			hadlerTradeData(period);
		});
	}

	private void hadlerTradeData(TimePeriod period) {
		List<CommissionRecordsEntity> records = getRecordsByPeriod(period);
		if (CollectionUtil.isEmpty(records)) {
			return;
		}
		processRecords(records, period.getPeriodType());
		//handlerNetDeposition(period);
	}

	private List<CommissionRecordsEntity> getRecordsByPeriod(TimePeriod period) {
		return baseMapper.selectList(new QueryWrapper<CommissionRecordsEntity>()
			.ge("order_time", period.getStartTime())
			.le("order_time", period.getEndTime())
			.eq("settlement_status", SettlementStatusEnum.UNSETTLED));
	}

	private List<CommissionRecordsEntity> getTodayRecordsByPeriod(TimePeriod period) {
		//实时结算适用
		LocalDateTime localDateTime = period.getEndTime().plusDays(1);
		period.setEndTime(localDateTime);
		return baseMapper.selectList(new QueryWrapper<CommissionRecordsEntity>()
			.ge("order_time", period.getStartTime())
			.le("order_time", period.getEndTime())
			.eq("settlement_status", SettlementStatusEnum.UNSETTLED));
	}

	private List<FundRecordsEntity> getFundRecordsByPeriod(TimePeriod period) {
		return fundRecordsMapper.selectFundRecordsByPeriod(period.getStartTime(), period.getEndTime());
	}

	@Transactional(rollbackFor = Exception.class)
	private void processRecords(List<CommissionRecordsEntity> records, StatisticPeriodEnum periodType) {
		log.info("开始结算订单数据入参={}", JSON.toJSON(records));
		// 批量预加载配置
		List<CommissionRecordsEntity> toUpdate = new ArrayList<>();
		List<WithdrawalRecordEntity> toInsert = new ArrayList<>();
		//如果在返佣配置匹配到统计周期更新数据
		records.forEach(record -> {
			if (isConfigMatch(record, periodType)) {
				toUpdate.add(record);
				toInsert.add(buildWithdrawalRecord(record));
			}
		});
		// 批量操作
		batchUpdateRecords(toUpdate);
		batchInsertRecords(toInsert);
		updateUserMoney(toInsert);
	}

	private void updateUserMoney(List<WithdrawalRecordEntity> withdrawalRecordEntities) {
		withdrawalRecordEntities.forEach(withdrawalRecordEntity -> {
			MoneyChangeDTO moneyChangeDTO = new MoneyChangeDTO();
			moneyChangeDTO.setId(withdrawalRecordEntity.getAgentId());
			moneyChangeDTO.setMoney(withdrawalRecordEntity.getAmount());
			usersService.moneyChange(moneyChangeDTO);
		});
	}

	private void batchUpdateRecords(List<CommissionRecordsEntity> records) {
		records.forEach(r -> {
			r.setSettlementStatus(SettlementStatusEnum.SETTLED);
			r.setSettlementTime(new Date());
		});
		updateBatchById(records);
	}

	private void batchInsertRecords(List<WithdrawalRecordEntity> records) {
		withdrawalRecordService.saveBatch(records);
	}

	private WithdrawalRecordEntity buildWithdrawalRecord(CommissionRecordsEntity record) {
		UsersEntity user = usersService.getById(record.getAgentId());
		WithdrawalRecordEntity withdrawalRecordEntity = new WithdrawalRecordEntity();
		withdrawalRecordEntity.setAgentId(record.getAgentId());
		withdrawalRecordEntity.setRemainingBalance(user.getMoney().add(record.getRebateCommission()));
		withdrawalRecordEntity.setAmount(record.getRebateCommission());
		withdrawalRecordEntity.setUserUid(user.getUserUid());
		withdrawalRecordEntity.setTradeAccountId(record.getTradeAccountId());
		withdrawalRecordEntity.setUserName(user.getUserName());
		withdrawalRecordEntity.setCreateTime(new Date());
		withdrawalRecordEntity.setTransactionType(TransactionTypeEnum.IN);
		withdrawalRecordEntity.setStatus(WithdrawalRecordSatusEnum.SUCCESS);
		withdrawalRecordEntity.setWithdrawalTime(new Date());
		return withdrawalRecordEntity;
	}

	private boolean isSingleLevel(CommissionRecordsEntity record) {
		return LevelTypeEnum.SINGLE.getType().equals(record.getLevelMode());
	}

	private boolean isConfigMatch(CommissionRecordsEntity record,
								  StatisticPeriodEnum periodType) {
		return record != null & record.getStatisticPeriod().equals(periodType);
	}

	private void handlerNetDeposition(TimePeriod periodType) {
		// 原有净入金处理逻辑
		processFundRecords(periodType);
	}

	private void processFundRecords(TimePeriod period) {
		//处理净入金
		List<FundRecordsEntity> funRecoreds = getFundRecordsByPeriod(period);
		funRecoreds.forEach(fund -> {
			VirtualRecord virtualRecord = convertToVirtualTrade(fund);
			levelTemplate.process(virtualRecord);   // 等级模式处理
			multiLevelTemplate.process(virtualRecord); // 多层级处理
			fund.setStatus(1);
		});
		//fundRecordsMapper.batchUpdateStatus(funds);
	}

	private VirtualRecord convertToVirtualTrade(FundRecordsEntity fund) {
		VirtualRecord virtual = new VirtualRecord();
		virtual.setNetDeposit(fund.getNetDeposit());
		virtual.setUserId(fund.getUserId());
		virtual.setOrderNo(fund.getId().toString());
		return virtual;
	}


	@RedisLock(value = KeyConstant.PROCESS_RECORDS_LOCK_A)
	private void processTradeRecords() {
		List<AgentTradeRecordsEntity> records = tradeRecordMapper.selectList(Wrappers.<AgentTradeRecordsEntity>query().lambda().eq(AgentTradeRecordsEntity::getStatus, 0));
		records.forEach(record -> {
			handlerTradeOrder(record);
		});
	}

	@Transactional(rollbackFor = Exception.class)
	private void handlerTradeOrder(AgentTradeRecordsEntity record) {
		//levelTemplate.process(record);    // 等级模式处理
		multiLevelTemplate.process(record); // 多层级处理
	}

	@Override
	public void processOrderJob() {
		processTradeRecords();
	}

	@Override
	public List<AgentCommissionRecordsVO> commissionDetailsListPage(IPage<AgentCommissionRecordsVO> page, Long agentId) {
		return baseMapper.commissionDetailsListPage(page, agentId);
	}

	@Override
	public List<CommissionDataVO> commissionLineCount(InvitesCountDTO invitesCountDTO) {
		return baseMapper.commissionCount(AuthUtil.getUserId(), invitesCountDTO.getCountTimeType());
	}

	@Override
	public List<CommissionDataVO> commissionCount() {
		return baseMapper.commissionCount(AuthUtil.getUserId(), null);
	}

	@Override
	public InvitationCountVO invitationCount(Long agentId) {
		return baseMapper.invitationCount(agentId);
	}

	@Override
	@RedisLock(value = KeyConstant.PROCESS_RECORDS_LOCK)
	public void instantSettlement() {
		// 获取所有需要处理的时间周期
		TimePeriod period = InstantPeriodHelper.getActivePeriods().get(0);
		//处理交易记录
		hadlerTodayTradeData(period);
	}

	private void hadlerTodayTradeData(TimePeriod period) {
		List<CommissionRecordsEntity> records = getTodayRecordsByPeriod(period);
		if (CollectionUtil.isEmpty(records)) {
			return;
		}
		processRecords(records, period.getPeriodType());
	}

}
