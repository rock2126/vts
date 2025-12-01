
package org.trade.agent.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.redis.lock.LockType;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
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
import org.trade.agent.service.ISettingsService;
import org.trade.agent.service.ITradeAccountService;
import org.trade.agent.service.IUsersService;
import org.trade.agent.vo.AccountListVO;
import org.trade.agent.vo.UsersVO;
import org.trade.agent.vo.WithdrawalRecordCountVO;
import org.trade.agent.vo.WithdrawalRecordVO;
import org.trade.agent.excel.WithdrawalRecordExcel;
import org.trade.agent.mapper.WithdrawalRecordMapper;
import org.trade.agent.service.IWithdrawalRecordService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.trade.core.enums.MoneyRecordsType;
import org.trade.core.feign.IAccountClient;
import org.trade.core.vo.HandRechargeVO;

import javax.annotation.Resource;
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
		log.info("钱包流水查询入参={}",JSON.toJSON(withdrawalRecordDTO));
		if (withdrawalRecordDTO.getSourceType().equals(SourceEnum.AGENT)) {
			withdrawalRecordDTO.setAgentId(AuthUtil.getUserId());
		}
		return page.setRecords(baseMapper.selectWithdrawalRecordPage(page, withdrawalRecordDTO));
	}


	@Override
	public List<WithdrawalRecordExcel> exportWithdrawalRecord(Wrapper<WithdrawalRecordEntity> queryWrapper) {
		List<WithdrawalRecordExcel> withdrawalRecordList = baseMapper.exportWithdrawalRecord(queryWrapper);
		//withdrawalRecordList.forEach(withdrawalRecord -> {
		//	withdrawalRecord.setTypeName(DictCache.getValue(DictEnum.YES_NO, WithdrawalRecord.getType()));
		//});
		return withdrawalRecordList;
	}

	@Override
	public IPage<WithdrawalRecordVO> withdrawalRecordList(IPage<WithdrawalRecordEntity> page, WithdrawalRecordDTO withdrawalRecordDTO) {
		return null;
	}

	@Override
	public WithdrawalRecordCountVO withdrawalRecordCount(WithdrawalRecordDTO withdrawalRecordDTO) {
		WithdrawalRecordCountVO withdrawalRecordCountVO = super.getBaseMapper().withdrawalRecordCount(withdrawalRecordDTO);
		if (null != withdrawalRecordCountVO) {
			withdrawalRecordCountVO.setUnWithdrawnCommission(withdrawalRecordCountVO.getTotalWithdrawnCommission().subtract(withdrawalRecordCountVO.getWithdrawnCommission()));
		}
		return withdrawalRecordCountVO;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	@RedisLock(value = KeyConstant.LOCK_WITHDRAWAL_W, param = "#withdrawalRecordAuditDTO.id")
	public Boolean refuseOrPass(WithdrawalRecordAuditDTO withdrawalRecordAuditDTO) {
		log.info("提现审核入参={}", JSON.toJSON(withdrawalRecordAuditDTO));
		WithdrawalRecordEntity withdrawalRecordEntity = super.getById(withdrawalRecordAuditDTO.getId());
		// 检查当前状态是否已审核
		if (!withdrawalRecordEntity.getStatus().equals(WithdrawalRecordSatusEnum.WAIT)) {
			throw new IllegalStateException("該提現申請已處理,請勿重複操作。");
		}
		if (withdrawalRecordAuditDTO.getStatus().equals(WithdrawalAuditEnum.PASS)) {
			withdrawalRecordEntity.setStatus(WithdrawalRecordSatusEnum.SUCCESS);
			HandRechargeVO handRechargeVO = new HandRechargeVO();
			handRechargeVO.setType(MoneyRecordsType.DEPOSIT);
			handRechargeVO.setRemark("代理佣金");
			handRechargeVO.setMoney(withdrawalRecordEntity.getAmount());
			handRechargeVO.setAccountId(withdrawalRecordEntity.getTradeAccountId());
//			MoneyChangeDTO moneyChangeDTO = new MoneyChangeDTO();
//			moneyChangeDTO.setId(withdrawalRecordEntity.getAgentId());
//			moneyChangeDTO.setMoney(withdrawalRecordEntity.getAmount().negate());
//			usersService.moneyChange(moneyChangeDTO);
			super.saveOrUpdate(withdrawalRecordEntity);
			log.info("提现请求入参={}", JSON.toJSON(handRechargeVO));
			R result = accountClient.recharge(handRechargeVO);
			log.info("提现请求结果={}", JSON.toJSON(result));
			if (!result.isSuccess()) {
				throw new IllegalArgumentException("審核失敗，請稍候再試");
			}
			return Boolean.TRUE;
		} else if (withdrawalRecordAuditDTO.getStatus().equals(WithdrawalAuditEnum.REFUSE)) {
			withdrawalRecordEntity.setStatus(WithdrawalRecordSatusEnum.FAIL);
			withdrawalRecordEntity.setRemark(withdrawalRecordAuditDTO.getRemark());
			// 归还账户钱
			UsersEntity usersEntity = usersService.getById(withdrawalRecordEntity.getAgentId());
			//后续上乐观锁
			MoneyChangeDTO moneyChangeDTO = new MoneyChangeDTO();
			moneyChangeDTO.setId(usersEntity.getId());
			moneyChangeDTO.setMoney(withdrawalRecordEntity.getAmount());
			super.saveOrUpdate(withdrawalRecordEntity);
			usersService.moneyChange(moneyChangeDTO);
			withdrawalRecordEntity.setRemainingBalance(withdrawalRecordEntity.getAmount());
			super.saveOrUpdate(withdrawalRecordEntity);
		}
		log.info("提现审核成功结果={}", JSON.toJSON(withdrawalRecordEntity));
		return Boolean.TRUE;
	}

	@Override
	public UsersVO queryMoney() {
		Long userId = AuthUtil.getUserId();
		UsersEntity usersEntity = usersService.getById(userId);
		UsersVO usersVO = new UsersVO();
		BeanUtils.copyProperties(usersEntity, usersVO);
		return usersVO;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	@RedisLock(value = KeyConstant.LOCK_ACCOUNT_W, param = "#withdrawalRequestDTO.userId")
	public Boolean submitWithdrawal(WithdrawalRequestDTO withdrawalRequestDTO) {
		log.info("提现入参={}", JSON.toJSON(withdrawalRequestDTO));
		//根据配置判断是自动提现还是手动审核提现
		List<SettingsEntity> settingsEntities = settingsService.getBaseMapper().selectList(new QueryWrapper<>());
		SettingsEntity settingsEntity = settingsEntities.get(0);
		if (CollectionUtils.isEmpty(settingsEntities)) {
			throw new IllegalArgumentException("未找到提现配置,请联客服");
		}
		UsersEntity agentUser = usersService.getById(AuthUtil.getUserId());
		if (agentUser.getMoney().compareTo(BigDecimal.ZERO) <= 0) {
			throw new IllegalArgumentException("余额不足");
		}
		if (settingsEntity.getMinWithdrawAmount().compareTo(agentUser.getMoney()) > 0) {
			throw new IllegalArgumentException("当前金额低于" + settingsEntity.getMinWithdrawAmount().setScale(2, RoundingMode.HALF_DOWN) + "不可提现");
		}
		checkWithdrawal(settingsEntity);
		WithdrawalRecordEntity withdrawalRecordEntity = new WithdrawalRecordEntity();
		withdrawalRecordEntity.setAmount(agentUser.getMoney());
		withdrawalRecordEntity.setRemainingBalance(BigDecimal.ZERO);
		withdrawalRecordEntity.setUserUid(agentUser.getUserUid());
		withdrawalRecordEntity.setAgentId(agentUser.getId());
		withdrawalRecordEntity.setTradeAccountId(withdrawalRequestDTO.getTradeAccountId());
		withdrawalRecordEntity.setUserName(agentUser.getUserName());
		if (settingsEntity.getWithdrawAuditMode().equals(WithdrawAuditModeEnum.AUTOAUDIT) &&
			settingsEntity.getMaxAutoAuditAmount().compareTo(agentUser.getMoney()) >= 0) {
			withdrawalRecordEntity.setReviewMethod(ReviewMethodEnum.AUTO);
			withdrawalRecordEntity.setTransactionType(TransactionTypeEnum.OUT);
			withdrawalRecordEntity.setStatus(WithdrawalRecordSatusEnum.SUCCESS);
			super.saveOrUpdate(withdrawalRecordEntity);
			//自动审核提三方平台结余接口
			HandRechargeVO handRechargeVO = new HandRechargeVO();
			handRechargeVO.setType(MoneyRecordsType.DEPOSIT);
			handRechargeVO.setRemark("代理佣金");
			handRechargeVO.setAccountId(withdrawalRequestDTO.getTradeAccountId());
			handRechargeVO.setMoney(agentUser.getMoney());
			log.info("提现请求入参={}", JSON.toJSON(handRechargeVO));
			R result = accountClient.recharge(handRechargeVO);
			log.info("提现请求结果={}", JSON.toJSON(result));
			if (!result.isSuccess()) {
				throw new IllegalArgumentException("提现失败,请稍候再试");
			}
			MoneyChangeDTO moneyChangeDTO = new MoneyChangeDTO();
			moneyChangeDTO.setId(withdrawalRecordEntity.getAgentId());
			moneyChangeDTO.setMoney(withdrawalRecordEntity.getAmount().negate());
			super.saveOrUpdate(withdrawalRecordEntity);
			usersService.moneyChange(moneyChangeDTO);

		} else {
			withdrawalRecordEntity.setReviewMethod(ReviewMethodEnum.MANUAL);
			withdrawalRecordEntity.setWithdrawalTime(new Date());
			withdrawalRecordEntity.setTransactionType(TransactionTypeEnum.OUT);
			withdrawalRecordEntity.setStatus(WithdrawalRecordSatusEnum.WAIT);
			super.saveOrUpdate(withdrawalRecordEntity);
			MoneyChangeDTO moneyChangeDTO = new MoneyChangeDTO();
			moneyChangeDTO.setId(withdrawalRecordEntity.getAgentId());
			moneyChangeDTO.setMoney(withdrawalRecordEntity.getAmount().negate());
			usersService.moneyChange(moneyChangeDTO);
		}
		log.info("提现结果={}", Boolean.TRUE);
		return Boolean.TRUE;
	}

	@Override
	public List<AccountListVO> tradeAccountList() {
		List<AccountListVO> accountListVOList = new ArrayList<>();
		List<AgentTradeAccountEntity> agentTradeAccountEntities = tradeAccountService.selectTradeAccountList(AuthUtil.getUserId());
		log.info("查询提现账户入参={}",AuthUtil.getUserId());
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

	public void checkWithdrawal(SettingsEntity settingsEntity) {
		java.util.Map<WithdrawFrequencyEnum, FrequencyEnum> frequencyMap = new java.util.HashMap<>();
		frequencyMap.put(WithdrawFrequencyEnum.DAYONE, FrequencyEnum.DAILY);
		frequencyMap.put(WithdrawFrequencyEnum.WEEKONE, FrequencyEnum.WEEKLY);
		frequencyMap.put(WithdrawFrequencyEnum.MONTHONE, FrequencyEnum.MONTHLY);
		FrequencyEnum frequency = frequencyMap.get(settingsEntity.getWithdrawFrequency());
		if (frequency != null && !canWithdraw(String.valueOf(AuthUtil.getUserId()), frequency)) {
			String message = constructMessage(settingsEntity.getWithdrawFrequency());
			throw new IllegalArgumentException(message);
		}
	}

	// 构造异常提示信息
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
		if (count == 1) {
			// 设置过期时间,自然天，周，月
			Duration durationUntilNextReset = getDurationUntilNextReset(frequency);
			redisTemplate.expire(key, durationUntilNextReset.getSeconds(), TimeUnit.SECONDS);
		}
		return count <= 1;
	}


	private Duration getDurationUntilNextReset(FrequencyEnum frequency) {
		LocalDateTime now = LocalDateTime.now();
		LocalDateTime nextReset;
		switch (frequency) {
			case DAILY:
				nextReset = now.toLocalDate().plusDays(1).atStartOfDay(); // Start of next day
				break;
			case WEEKLY:
				nextReset = now.toLocalDate().with(TemporalAdjusters.next(DayOfWeek.MONDAY)).atStartOfDay(); // Start of next Monday
				break;
			case MONTHLY:
				nextReset = now.toLocalDate().with(TemporalAdjusters.firstDayOfNextMonth()).atStartOfDay(); // Start of next month
				break;
			default:
				throw new IllegalArgumentException("Unsupported frequency: " + frequency);
		}
		return Duration.between(now, nextReset);
	}
}
