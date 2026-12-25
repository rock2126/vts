package org.trade.agent.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.utils.CollectionUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.trade.agent.constant.KeyConstant;
import org.trade.agent.context.VirtualRecord;
import org.trade.agent.dto.CommissionRecordsDTO;
import org.trade.agent.dto.InvitesCountDTO;
import org.trade.agent.dto.MoneyChangeDTO;
import org.trade.agent.dto.SubCommissionRecordsDTO;
import org.trade.agent.entity.*;
import org.trade.agent.enums.*;
import org.trade.agent.excel.CommissionRecordsExcel;
import org.trade.agent.mapper.*;
import org.trade.agent.service.*;
import org.trade.agent.service.template.LevelRebateTemplate;
import org.trade.agent.service.template.MultiLevelRebateTemplate;
import org.trade.agent.util.DateTimeUtils;
import org.trade.agent.util.InstantPeriodHelper;
import org.trade.agent.util.TimePeriod;
import org.trade.agent.util.TimePeriodHelper;
import org.trade.agent.vo.*;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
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
	@Lazy
	private ISettingsService settingsService;

	@Resource
	@Lazy
	private ICommissionRecordsService self;

	@Resource
	private UsersClosureMapper usersClosureMapper;

	@Resource
	private RedisTemplate redisTemplate;

	@Override
	public IPage<CommissionRecordsVO> selectCommissionRecordsPage(IPage<CommissionRecordsVO> page, CommissionRecordsDTO commissionRecordsDTO) {
		log.info("返佣记录查询入参={}", JSON.toJSON(commissionRecordsDTO));
		UsersEntity usersEntity = usersService.getById(commissionRecordsDTO.getAgentId());
		handleUserType(commissionRecordsDTO, usersEntity);
		List<CommissionRecordsVO> commissionRecordsVOList = baseMapper.selectCommissionRecordsPage(page, commissionRecordsDTO);
		if (!CollectionUtils.isEmpty(commissionRecordsVOList)) {
			commissionRecordsVOList.forEach(this::setEstimatedSettlementTime);
		}
		return page.setRecords(commissionRecordsVOList);
	}

	private void handleUserType(CommissionRecordsDTO commissionRecordsDTO, UsersEntity usersEntity) {
		Long agentId = commissionRecordsDTO.getAgentId();
		Long currentUserId = AuthUtil.getUserId();
		if (usersEntity != null && UserTypeEnum.USER.equals(usersEntity.getUserType())) {
			handleUserTypeForUser(commissionRecordsDTO, agentId, currentUserId);
		} else if (JumpEnum.GC.equals(commissionRecordsDTO.getJumpType())) {
			handleJumpTypeGC(commissionRecordsDTO, agentId, currentUserId);
		} else if (JumpEnum.CL.equals(commissionRecordsDTO.getJumpType())) {
			commissionRecordsDTO.setAgentId(agentId);
		} else {
			handleDefaultCase(commissionRecordsDTO, currentUserId);
		}
	}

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

	private void handleJumpTypeGC(CommissionRecordsDTO commissionRecordsDTO, Long agentId, Long currentUserId) {
		handleUserTypeForUser(commissionRecordsDTO, agentId, currentUserId);
	}

	private void handleDefaultCase(CommissionRecordsDTO commissionRecordsDTO, Long currentUserId) {
		if (SourceEnum.AGENT.equals(commissionRecordsDTO.getSourceType()) || JumpEnum.CR.equals(commissionRecordsDTO.getJumpType())) {
			commissionRecordsDTO.setUserIds(Collections.singletonList(currentUserId));
		}
	}

	private void setEstimatedSettlementTime(CommissionRecordsVO commissionRecordsVO) {
		Date orderTime = commissionRecordsVO.getOrderTime();
		Date estimatedSettlementTime = DateTimeUtils.getEstimatedSettlementTime(commissionRecordsVO.getStatisticPeriod(), orderTime);
		commissionRecordsVO.setEstimatedSettlementTime(estimatedSettlementTime);
	}

	@Override
	public List<CommissionRecordsExcel> exportCommissionRecords(Wrapper<CommissionRecordsEntity> queryWrapper) {
		return baseMapper.exportCommissionRecords(queryWrapper);
	}

	@Override
	public CommissionRecordsCountVO commissionRecordsCount(CommissionRecordsDTO commissionRecordsDTO) {
		log.info("佣金统计入参={}", JSON.toJSON(commissionRecordsDTO));
		UsersEntity usersEntity = usersService.getById(commissionRecordsDTO.getAgentId());
		if (null != usersEntity && UserTypeEnum.USER.equals(usersEntity.getUserType())) {
			commissionRecordsDTO.setUserUid(usersEntity.getUserUid());
			commissionRecordsDTO.setAgentId(null);
		}
		if (SourceEnum.AGENT.equals(commissionRecordsDTO.getSourceType())) {
			List<Long> allUserIds = new ArrayList<>();
			Long currentUserId = AuthUtil.getUserId();
			allUserIds.add(currentUserId);
			commissionRecordsDTO.setUserIds(allUserIds);
		}
		CommissionRecordsCountVO commissionRecordsGroupCountVO = baseMapper.commissionRecordsGroupCount(commissionRecordsDTO);
		CommissionRecordsCountVO commissionRecordsCountVO = baseMapper.commissionRecordsCount(commissionRecordsDTO);
		if (null != commissionRecordsCountVO && commissionRecordsGroupCountVO != null) {
			commissionRecordsCountVO.setTradingVolume(commissionRecordsGroupCountVO.getTradingVolume());
			commissionRecordsCountVO.setProfitLossAmount(commissionRecordsGroupCountVO.getProfitLossAmount());
		}
		return commissionRecordsCountVO;
	}

	@Override
	public List<CommissionRecordsVO> subUserList(SubCommissionRecordsDTO subCommissionRecordsDTO) {
		if (subCommissionRecordsDTO == null || subCommissionRecordsDTO.getUserId() == null) {
			return Collections.emptyList();
		}
		List<CommissionRecordsEntity> entities = baseMapper.selectList(Wrappers.<CommissionRecordsEntity>lambdaQuery()
			.eq(CommissionRecordsEntity::getAgentId, subCommissionRecordsDTO.getUserId())
			.eq(CommissionRecordsEntity::getIsDeleted, 0)
			.orderByDesc(CommissionRecordsEntity::getCloseTime));
		if (CollectionUtils.isEmpty(entities)) {
			return Collections.emptyList();
		}
		return entities.stream().map(e -> {
			CommissionRecordsVO vo = new CommissionRecordsVO();
			BeanUtils.copyProperties(e, vo);
			setEstimatedSettlementTime(vo);
			return vo;
		}).collect(Collectors.toList());
	}

	@Override
	@RedisLock(value = KeyConstant.PROCESS_RECORDS_LOCK)
	public void processRebate() {
		List<TimePeriod> periods = TimePeriodHelper.getActivePeriods();
		periods.forEach(this::hadlerTradeData);
	}

	private void hadlerTradeData(TimePeriod period) {
		List<CommissionRecordsEntity> records = getRecordsByPeriod(period);
		if (CollectionUtil.isEmpty(records)) {
			return;
		}
		ICommissionRecordsService target = self != null ? self : this;
		target.processRecords(records, period.getPeriodType());
	}

	private List<CommissionRecordsEntity> getRecordsByPeriod(TimePeriod period) {
		return baseMapper.selectList(new QueryWrapper<CommissionRecordsEntity>()
			.ge("order_time", period.getStartTime())
			.le("order_time", period.getEndTime())
			.eq("settlement_status", SettlementStatusEnum.UNSETTLED));
	}

	private List<CommissionRecordsEntity> getTodayRecordsByPeriod(TimePeriod period) {
		LocalDateTime localDateTime = period.getEndTime().plusDays(1);
		period.setEndTime(localDateTime);
		return baseMapper.selectList(new QueryWrapper<CommissionRecordsEntity>()
			.ge("order_time", period.getStartTime())
			.le("order_time", period.getEndTime())
			.eq("settlement_status", SettlementStatusEnum.UNSETTLED));
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void processRecords(List<CommissionRecordsEntity> records, StatisticPeriodEnum periodType) {
		log.info("开始结算订单数据入参={}", JSON.toJSON(records));
		List<CommissionRecordsEntity> toUpdate = new ArrayList<>();
		List<WithdrawalRecordEntity> toInsert = new ArrayList<>();
		// 维护同批次内每个代理商的逐笔累加余额，避免多笔佣金共用旧余额或 money=null 抛 NPE
		Map<Long, BigDecimal> runningBalances = new HashMap<>();
		Map<Long, UsersEntity> userCache = new HashMap<>();
		records.forEach(record -> {
			if (isConfigMatch(record, periodType)) {
				toUpdate.add(record);
				toInsert.add(buildWithdrawalRecord(record, runningBalances, userCache));
			}
		});
		if (toUpdate.isEmpty()) {
			return;
		}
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
		Date now = new Date();
		records.forEach(r -> {
			r.setSettlementStatus(SettlementStatusEnum.SETTLED);
			r.setSettlementTime(now);
		});
		updateBatchById(records);
	}

	private void batchInsertRecords(List<WithdrawalRecordEntity> records) {
		withdrawalRecordService.saveBatch(records);
	}

	private WithdrawalRecordEntity buildWithdrawalRecord(CommissionRecordsEntity record,
														 Map<Long, BigDecimal> runningBalances,
														 Map<Long, UsersEntity> userCache) {
		Long agentId = record.getAgentId();
		UsersEntity user = userCache.computeIfAbsent(agentId, id -> usersService.getById(id));
		BigDecimal currentBalance = runningBalances.computeIfAbsent(agentId,
			id -> (user != null && user.getMoney() != null) ? user.getMoney() : BigDecimal.ZERO);
		BigDecimal commission = record.getRebateCommission() != null ? record.getRebateCommission() : BigDecimal.ZERO;
		BigDecimal nextBalance = currentBalance.add(commission);
		runningBalances.put(agentId, nextBalance);

		Date now = new Date();
		WithdrawalRecordEntity withdrawalRecordEntity = new WithdrawalRecordEntity();
		withdrawalRecordEntity.setAgentId(agentId);
		withdrawalRecordEntity.setRemainingBalance(nextBalance);
		withdrawalRecordEntity.setAmount(commission);
		withdrawalRecordEntity.setUserUid(user != null ? user.getUserUid() : null);
		withdrawalRecordEntity.setTradeAccountId(record.getTradeAccountId());
		withdrawalRecordEntity.setUserName(user != null ? user.getUserName() : null);
		withdrawalRecordEntity.setCreateTime(now);
		withdrawalRecordEntity.setTransactionType(TransactionTypeEnum.IN);
		withdrawalRecordEntity.setStatus(WithdrawalRecordSatusEnum.SUCCESS);
		withdrawalRecordEntity.setReviewMethod(ReviewMethodEnum.AUTO);
		withdrawalRecordEntity.setWithdrawalTime(now);
		withdrawalRecordEntity.setIsDeleted(0);
		return withdrawalRecordEntity;
	}

	private boolean isConfigMatch(CommissionRecordsEntity record, StatisticPeriodEnum periodType) {
		return record != null && record.getStatisticPeriod() != null && record.getStatisticPeriod().equals(periodType);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void handlerTradeOrder(AgentTradeRecordsEntity record) {
		LevelTypeEnum globalMode = resolveGlobalLevelMode();
		if (LevelTypeEnum.SINGLE.equals(globalMode)) {
			levelTemplate.process(record);
		} else if (LevelTypeEnum.SINGLE_MULTIPLE.equals(globalMode)) {
			UsersEntity tradeUser = usersService != null ? usersService.getById(record.getUserId()) : null;
			UsersEntity directAgent = (tradeUser != null && tradeUser.getAgentId() != null && tradeUser.getAgentId() > 0L)
				? usersService.getById(tradeUser.getAgentId())
				: null;
			if (directAgent != null && LevelTypeEnum.SINGLE.equals(directAgent.getLevelMode())) {
				levelTemplate.process(record);
			} else {
				multiLevelTemplate.process(record);
			}
		} else {
			multiLevelTemplate.process(record);
		}
	}

	private LevelTypeEnum resolveGlobalLevelMode() {
		if (settingsService == null) {
			return LevelTypeEnum.MULTIPLE;
		}
		List<SettingsEntity> settingsList = settingsService.list();
		if (CollectionUtils.isEmpty(settingsList) || settingsList.get(0).getLevelMode() == null) {
			return LevelTypeEnum.MULTIPLE;
		}
		return settingsList.get(0).getLevelMode();
	}

	@Override
	@RedisLock(value = KeyConstant.PROCESS_RECORDS_LOCK_A)
	public void processOrderJob() {
		List<AgentTradeRecordsEntity> records = tradeRecordMapper.selectList(
			Wrappers.<AgentTradeRecordsEntity>query().lambda().eq(AgentTradeRecordsEntity::getStatus, 0));
		ICommissionRecordsService target = self != null ? self : this;
		records.forEach(target::handlerTradeOrder);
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
		TimePeriod period = InstantPeriodHelper.getActivePeriods().get(0);
		hadlerTodayTradeData(period);
	}

	private void hadlerTodayTradeData(TimePeriod period) {
		List<CommissionRecordsEntity> records = getTodayRecordsByPeriod(period);
		if (CollectionUtil.isEmpty(records)) {
			return;
		}
		ICommissionRecordsService target = self != null ? self : this;
		target.processRecords(records, period.getPeriodType());
	}

}
