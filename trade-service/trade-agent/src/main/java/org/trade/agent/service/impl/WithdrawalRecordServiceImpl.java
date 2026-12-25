package org.trade.agent.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.trade.agent.constant.Constants;
import org.trade.agent.constant.KeyConstant;
import org.trade.agent.dto.MoneyChangeDTO;
import org.trade.agent.dto.WithdrawalRecordAuditDTO;
import org.trade.agent.dto.WithdrawalRecordDTO;
import org.trade.agent.dto.WithdrawalRequestDTO;
import org.trade.agent.entity.AgentTradeAccountEntity;
import org.trade.agent.entity.SettingsEntity;
import org.trade.agent.entity.UsersEntity;
import org.trade.agent.entity.WithdrawalRecordEntity;
import org.trade.agent.enums.*;
import org.trade.agent.excel.WithdrawalRecordExcel;
import org.trade.agent.mapper.WithdrawalRecordMapper;
import org.trade.agent.service.ISettingsService;
import org.trade.agent.service.ITradeAccountService;
import org.trade.agent.service.IUsersService;
import org.trade.agent.service.IWithdrawalRecordService;
import org.trade.agent.vo.AccountListVO;
import org.trade.agent.vo.UsersVO;
import org.trade.agent.vo.WithdrawalRecordCountVO;
import org.trade.agent.vo.WithdrawalRecordVO;
import org.trade.core.enums.MoneyRecordsType;
import org.trade.core.feign.IAccountClient;
import org.trade.core.vo.HandRechargeVO;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 提现记录表 服务实现类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Service
@Slf4j
public class WithdrawalRecordServiceImpl extends ServiceImpl<WithdrawalRecordMapper, WithdrawalRecordEntity> implements IWithdrawalRecordService {

	@Resource
	private ITradeAccountService tradeAccountService;

	@Resource
	private IUsersService usersService;

	@Resource
	private ISettingsService settingsService;

	@Resource
	private RedisTemplate redisTemplate;

	@Resource
	private IAccountClient accountClient;

	@Override
	public IPage<WithdrawalRecordVO> selectWithdrawalRecordPage(IPage<WithdrawalRecordVO> page, WithdrawalRecordDTO withdrawalRecordDTO) {
		log.info("钱包流水查询入参={}", JSON.toJSON(withdrawalRecordDTO));
		if (SourceEnum.AGENT.equals(withdrawalRecordDTO.getSourceType())) {
			withdrawalRecordDTO.setAgentId(AuthUtil.getUserId());
		}
		return page.setRecords(baseMapper.selectWithdrawalRecordPage(page, withdrawalRecordDTO));
	}

	@Override
	public List<WithdrawalRecordExcel> exportWithdrawalRecord(Wrapper<WithdrawalRecordEntity> queryWrapper) {
		return baseMapper.exportWithdrawalRecord(queryWrapper);
	}

	@Override
	public IPage<WithdrawalRecordVO> withdrawalRecordList(IPage<WithdrawalRecordEntity> page, WithdrawalRecordDTO withdrawalRecordDTO) {
		com.baomidou.mybatisplus.extension.plugins.pagination.Page<WithdrawalRecordVO> voPage =
			new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page.getCurrent(), page.getSize());
		return selectWithdrawalRecordPage(voPage, withdrawalRecordDTO != null ? withdrawalRecordDTO : new WithdrawalRecordDTO());
	}

	@Override
	public WithdrawalRecordCountVO withdrawalRecordCount(WithdrawalRecordDTO withdrawalRecordDTO) {
		WithdrawalRecordCountVO withdrawalRecordCountVO = super.getBaseMapper().withdrawalRecordCount(withdrawalRecordDTO);
		if (null != withdrawalRecordCountVO) {
			BigDecimal total = withdrawalRecordCountVO.getTotalWithdrawnCommission() != null
				? withdrawalRecordCountVO.getTotalWithdrawnCommission() : BigDecimal.ZERO;
			BigDecimal withdrawn = withdrawalRecordCountVO.getWithdrawnCommission() != null
				? withdrawalRecordCountVO.getWithdrawnCommission() : BigDecimal.ZERO;
			withdrawalRecordCountVO.setUnWithdrawnCommission(total.subtract(withdrawn));
		}
		return withdrawalRecordCountVO;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	@RedisLock(value = KeyConstant.LOCK_WITHDRAWAL_W, param = "#withdrawalRecordAuditDTO.id")
	public Boolean refuseOrPass(WithdrawalRecordAuditDTO withdrawalRecordAuditDTO) {
		log.info("提现审核入参={}", JSON.toJSON(withdrawalRecordAuditDTO));
		WithdrawalRecordEntity withdrawalRecordEntity = super.getById(withdrawalRecordAuditDTO.getId());
		if (withdrawalRecordEntity == null) {
			throw new IllegalArgumentException("提现申请不存在");
		}
		// 检查当前状态是否已审核
		if (!WithdrawalRecordSatusEnum.WAIT.equals(withdrawalRecordEntity.getStatus())) {
			throw new IllegalStateException("該提現申請已處理,請勿重複操作。");
		}
		if (WithdrawalAuditEnum.PASS.equals(withdrawalRecordAuditDTO.getStatus())) {
			HandRechargeVO handRechargeVO = new HandRechargeVO();
			handRechargeVO.setType(MoneyRecordsType.AGENT_COMMISSION);
			handRechargeVO.setRemark("代理佣金转入");
			handRechargeVO.setMoney(withdrawalRecordEntity.getAmount());
			handRechargeVO.setAccountId(withdrawalRecordEntity.getTradeAccountId());
			handRechargeVO.setOrderNo("AGENT_WD_" + withdrawalRecordEntity.getId());
			log.info("提现请求入参={}", JSON.toJSON(handRechargeVO));
			R result = accountClient.recharge(handRechargeVO);
			log.info("提现请求结果={}", JSON.toJSON(result));
			if (result == null || !result.isSuccess()) {
				// 上游划转失败时保持 WAIT 状态且不核销冻结余额（E-07）
				throw new IllegalArgumentException("審核失敗，請稍候再試");
			}
			withdrawalRecordEntity.setStatus(WithdrawalRecordSatusEnum.SUCCESS);
			super.saveOrUpdate(withdrawalRecordEntity);
			// 核销冻结余额
			releaseFrozenBalance(withdrawalRecordEntity.getAgentId(), withdrawalRecordEntity.getAmount());
			return Boolean.TRUE;
		} else if (WithdrawalAuditEnum.REFUSE.equals(withdrawalRecordAuditDTO.getStatus())) {
			if (StringUtils.isBlank(withdrawalRecordAuditDTO.getRemark())) {
				throw new IllegalArgumentException("请输入拒绝原因");
			}
			UsersEntity usersEntity = usersService.getById(withdrawalRecordEntity.getAgentId());
			if (usersEntity == null) {
				throw new IllegalArgumentException("代理商用户不存在");
			}
			BigDecimal currentAvailable = usersEntity.getMoney() != null ? usersEntity.getMoney() : BigDecimal.ZERO;
			BigDecimal refundAmount = withdrawalRecordEntity.getAmount() != null ? withdrawalRecordEntity.getAmount() : BigDecimal.ZERO;
			BigDecimal balanceAfterRefund = currentAvailable.add(refundAmount);

			withdrawalRecordEntity.setStatus(WithdrawalRecordSatusEnum.FAIL);
			withdrawalRecordEntity.setRemark(withdrawalRecordAuditDTO.getRemark());
			withdrawalRecordEntity.setRemainingBalance(balanceAfterRefund);
			// 归还可用余额并释放冻结余额（兼容等待审核期间新结算入账的佣金，E-06）
			MoneyChangeDTO moneyChangeDTO = new MoneyChangeDTO();
			moneyChangeDTO.setId(usersEntity.getId());
			moneyChangeDTO.setMoney(refundAmount);
			usersService.moneyChange(moneyChangeDTO);
			releaseFrozenBalance(usersEntity.getId(), refundAmount);
			super.saveOrUpdate(withdrawalRecordEntity);
		}
		log.info("提现审核成功结果={}", JSON.toJSON(withdrawalRecordEntity));
		return Boolean.TRUE;
	}

	private void releaseFrozenBalance(Long agentId, BigDecimal amount) {
		if (agentId == null || amount == null) {
			return;
		}
		UsersEntity user = usersService.getById(agentId);
		if (user != null && user.getFrozenMoney() != null) {
			BigDecimal nextFrozen = user.getFrozenMoney().subtract(amount);
			user.setFrozenMoney(nextFrozen.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : nextFrozen);
			usersService.updateById(user);
		}
	}

	@Override
	public UsersVO queryMoney() {
		Long userId = AuthUtil.getUserId();
		UsersEntity usersEntity = usersService.getById(userId);
		UsersVO usersVO = new UsersVO();
		if (usersEntity != null) {
			BeanUtils.copyProperties(usersEntity, usersVO);
		}
		return usersVO;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	@RedisLock(value = KeyConstant.LOCK_ACCOUNT_W, param = "#withdrawalRequestDTO.userId")
	public Boolean submitWithdrawal(WithdrawalRequestDTO withdrawalRequestDTO) {
		log.info("提现入参={}", JSON.toJSON(withdrawalRequestDTO));
		// 先判空再取首条配置，避免 IndexOutOfBoundsException
		List<SettingsEntity> settingsEntities = settingsService.getBaseMapper().selectList(new QueryWrapper<>());
		if (CollectionUtils.isEmpty(settingsEntities)) {
			throw new IllegalArgumentException("未找到提现配置,请联客服");
		}
		SettingsEntity settingsEntity = settingsEntities.get(0);
		Long currentUserId = AuthUtil.getUserId();
		UsersEntity agentUser = usersService.getById(currentUserId);
		if (agentUser == null) {
			throw new IllegalArgumentException("代理商用户不存在");
		}
		BigDecimal availableMoney = agentUser.getMoney() != null ? agentUser.getMoney() : BigDecimal.ZERO;
		if (availableMoney.compareTo(BigDecimal.ZERO) <= 0) {
			throw new IllegalArgumentException("余额不足");
		}
		BigDecimal minAmount = settingsEntity.getMinWithdrawAmount() != null ? settingsEntity.getMinWithdrawAmount() : BigDecimal.ZERO;
		if (minAmount.compareTo(availableMoney) > 0) {
			throw new IllegalArgumentException("当前金额低于" + minAmount.setScale(2, RoundingMode.HALF_DOWN) + "不可提现");
		}
		// 强制校验目标交易账户归属当前登录代理本人（防水平越权 IDOR）
		verifyTradeAccountOwnership(currentUserId, withdrawalRequestDTO.getTradeAccountId());

		FrequencyEnum appliedFrequency = checkWithdrawal(settingsEntity);
		Date now = new Date();
		WithdrawalRecordEntity withdrawalRecordEntity = new WithdrawalRecordEntity();
		withdrawalRecordEntity.setAmount(availableMoney);
		withdrawalRecordEntity.setRemainingBalance(BigDecimal.ZERO);
		withdrawalRecordEntity.setUserUid(agentUser.getUserUid());
		withdrawalRecordEntity.setAgentId(agentUser.getId());
		withdrawalRecordEntity.setTradeAccountId(withdrawalRequestDTO.getTradeAccountId());
		withdrawalRecordEntity.setUserName(agentUser.getUserName());
		withdrawalRecordEntity.setWithdrawalTime(now);
		withdrawalRecordEntity.setCreateTime(now);
		withdrawalRecordEntity.setTransactionType(TransactionTypeEnum.OUT);
		withdrawalRecordEntity.setIsDeleted(0);

		boolean autoAudit = WithdrawAuditModeEnum.AUTOAUDIT.equals(settingsEntity.getWithdrawAuditMode())
			&& settingsEntity.getMaxAutoAuditAmount() != null
			&& settingsEntity.getMaxAutoAuditAmount().compareTo(availableMoney) >= 0;

		if (autoAudit) {
			withdrawalRecordEntity.setReviewMethod(ReviewMethodEnum.AUTO);
			withdrawalRecordEntity.setStatus(WithdrawalRecordSatusEnum.SUCCESS);
			super.saveOrUpdate(withdrawalRecordEntity);
			// 自动审核调用专属科目 AGENT_COMMISSION 划转，并携带工单幂等单号（防入金污染与重复入账）
			HandRechargeVO handRechargeVO = new HandRechargeVO();
			handRechargeVO.setType(MoneyRecordsType.AGENT_COMMISSION);
			handRechargeVO.setRemark("代理佣金转入");
			handRechargeVO.setAccountId(withdrawalRequestDTO.getTradeAccountId());
			handRechargeVO.setMoney(availableMoney);
			handRechargeVO.setOrderNo("AGENT_WD_" + withdrawalRecordEntity.getId());
			log.info("提现请求入参={}", JSON.toJSON(handRechargeVO));
			R result;
			try {
				result = accountClient.recharge(handRechargeVO);
			} catch (RuntimeException ex) {
				rollbackWithdrawalQuota(String.valueOf(currentUserId), appliedFrequency);
				throw ex;
			}
			log.info("提现请求结果={}", JSON.toJSON(result));
			if (result == null || !result.isSuccess()) {
				rollbackWithdrawalQuota(String.valueOf(currentUserId), appliedFrequency);
				throw new IllegalArgumentException("提现失败,请稍候再试");
			}
			MoneyChangeDTO moneyChangeDTO = new MoneyChangeDTO();
			moneyChangeDTO.setId(withdrawalRecordEntity.getAgentId());
			moneyChangeDTO.setMoney(availableMoney.negate());
			usersService.moneyChange(moneyChangeDTO);
		} else {
			withdrawalRecordEntity.setReviewMethod(ReviewMethodEnum.MANUAL);
			withdrawalRecordEntity.setStatus(WithdrawalRecordSatusEnum.WAIT);
			super.saveOrUpdate(withdrawalRecordEntity);
			MoneyChangeDTO moneyChangeDTO = new MoneyChangeDTO();
			moneyChangeDTO.setId(withdrawalRecordEntity.getAgentId());
			moneyChangeDTO.setMoney(availableMoney.negate());
			usersService.moneyChange(moneyChangeDTO);
			// 可用转冻结，保障四元资金守恒
			UsersEntity refreshed = usersService.getById(withdrawalRecordEntity.getAgentId());
			if (refreshed != null) {
				BigDecimal curFrozen = refreshed.getFrozenMoney() != null ? refreshed.getFrozenMoney() : BigDecimal.ZERO;
				refreshed.setFrozenMoney(curFrozen.add(availableMoney));
				usersService.updateById(refreshed);
			}
		}
		log.info("提现结果={}", Boolean.TRUE);
		return Boolean.TRUE;
	}

	private void verifyTradeAccountOwnership(Long currentUserId, Long tradeAccountId) {
		if (tradeAccountId == null || tradeAccountService == null) {
			throw new IllegalArgumentException("目标交易账户无效或非本人账户");
		}
		List<AgentTradeAccountEntity> ownedAccounts = tradeAccountService.selectTradeAccountList(currentUserId);
		boolean owned = !CollectionUtils.isEmpty(ownedAccounts) && ownedAccounts.stream()
			.anyMatch(acc -> tradeAccountId.equals(acc.getId()));
		if (!owned) {
			throw new IllegalArgumentException("目标交易账户无效或非本人账户");
		}
	}

	@Override
	public List<AccountListVO> tradeAccountList() {
		List<AccountListVO> accountListVOList = new ArrayList<>();
		List<AgentTradeAccountEntity> agentTradeAccountEntities = tradeAccountService.selectTradeAccountList(AuthUtil.getUserId());
		log.info("查询提现账户入参={}", AuthUtil.getUserId());
		if (CollectionUtils.isEmpty(agentTradeAccountEntities)) {
			return accountListVOList;
		}
		agentTradeAccountEntities.forEach(agentTradeAccountEntity -> {
			AccountListVO accountListVO = new AccountListVO();
			accountListVO.setTradeAccountId(agentTradeAccountEntity.getId());
			accountListVO.setName(agentTradeAccountEntity.getName());
			accountListVOList.add(accountListVO);
		});
		return accountListVOList;
	}

	public FrequencyEnum checkWithdrawal(SettingsEntity settingsEntity) {
		java.util.Map<WithdrawFrequencyEnum, FrequencyEnum> frequencyMap = new java.util.HashMap<>();
		frequencyMap.put(WithdrawFrequencyEnum.DAYONE, FrequencyEnum.DAILY);
		frequencyMap.put(WithdrawFrequencyEnum.WEEKONE, FrequencyEnum.WEEKLY);
		frequencyMap.put(WithdrawFrequencyEnum.MONTHONE, FrequencyEnum.MONTHLY);
		FrequencyEnum frequency = frequencyMap.get(settingsEntity.getWithdrawFrequency());
		if (frequency != null && !canWithdraw(String.valueOf(AuthUtil.getUserId()), frequency)) {
			String message = constructMessage(settingsEntity.getWithdrawFrequency());
			throw new IllegalArgumentException(message);
		}
		return frequency;
	}

	private void rollbackWithdrawalQuota(String userId, FrequencyEnum frequency) {
		if (frequency == null || redisTemplate == null) {
			return;
		}
		String key = Constants.LIMIT_PREFIX + userId + ":" + frequency.name();
		Long remaining = redisTemplate.opsForValue().decrement(key);
		if (remaining == null || remaining <= 0L) {
			redisTemplate.delete(key);
		}
	}

	private String constructMessage(WithdrawFrequencyEnum frequency) {
		switch (frequency) {
			case DAYONE:
				return "提现限制，请明天再试。";
			case WEEKONE:
				return "提现限制，请下周再试。";
			case MONTHONE:
				return "提现限制，请下个月再试。";
			default:
				return "提现限制，请稍后再试。";
		}
	}

	public boolean canWithdraw(String userId, FrequencyEnum frequency) {
		String key = Constants.LIMIT_PREFIX + userId + ":" + frequency.name();
		Long count = redisTemplate.opsForValue().increment(key, 1);
		if (count != null && count == 1L) {
			Duration durationUntilNextReset = getDurationUntilNextReset(frequency);
			redisTemplate.expire(key, durationUntilNextReset.getSeconds(), TimeUnit.SECONDS);
		}
		return count != null && count <= 1L;
	}

	private Duration getDurationUntilNextReset(FrequencyEnum frequency) {
		LocalDateTime now = LocalDateTime.now();
		LocalDateTime nextReset;
		switch (frequency) {
			case DAILY:
				nextReset = now.toLocalDate().plusDays(1).atStartOfDay();
				break;
			case WEEKLY:
				nextReset = now.toLocalDate().with(TemporalAdjusters.next(DayOfWeek.MONDAY)).atStartOfDay();
				break;
			case MONTHLY:
				nextReset = now.toLocalDate().with(TemporalAdjusters.firstDayOfNextMonth()).atStartOfDay();
				break;
			default:
				throw new IllegalArgumentException("Unsupported frequency: " + frequency);
		}
		return Duration.between(now, nextReset);
	}
}
