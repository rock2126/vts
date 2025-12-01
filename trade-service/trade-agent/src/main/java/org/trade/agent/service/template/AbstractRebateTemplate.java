package org.trade.agent.service.template;

import org.trade.agent.context.BaseRecord;
import org.trade.agent.entity.*;
import org.trade.agent.enums.*;
import org.trade.agent.mapper.CommissionRecordsMapper;
import org.trade.agent.service.IUsersService;
import org.trade.agent.service.IWithdrawalRecordService;
import org.trade.agent.service.factory.RebateStrategyFactory;
import org.trade.agent.service.strategy.RebateStrategy;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 公共模板返佣逻辑处理类
 */
public abstract class AbstractRebateTemplate {
	@Resource
	protected RebateStrategyFactory strategyFactory;
	@Resource
	protected CommissionRecordsMapper commissionMapper;

	@Resource
	protected IUsersService usersService;

	@Resource
	private IWithdrawalRecordService withdrawalRecordService;

	// 模板方法
	public void process(BaseRecord record) {
		// 1. 获取返佣配置
		RebateConfigEntity config = getRebateConfig(record);
		if (config == null) {
			//无代理商返回，不处理返佣
			updateOriginalRecordStatus(record);
			return;
		}
		//如果统计周期不一致，暂停返佣计算
		if (config.getStatisticPeriod().equals(record.getPeriodType())) {
			return;
		}
		// 2. 获取下级配置（多层级模式需要）
		List<RebateConfigEntity> rebateConfigEntityList = getSubordinateConfig(record, config);
		rebateConfigEntityList.forEach(rebateConfigEntity -> {
			// 3. 计算返佣金额
			RebateStrategy strategy = strategyFactory.getStrategy(config.getRebateType());
			BigDecimal commission = strategy.calculate(config, rebateConfigEntity, record);
			// 4. 生成返佣记录
			generateCommissionRecord(record, config, commission);
			// 5.生成转入流水
			//generateTransferRecord(record, config, commission);
			// 6. 更新原记录状态（需子类实现具体逻辑）
			updateOriginalRecordStatus(record);
		});

	}

	/**
	 * 生成钱包转入流水记录
	 *
	 * @param record
	 * @param config
	 * @param commission
	 */
	private void generateTransferRecord(BaseRecord record, RebateConfigEntity config, BigDecimal commission) {
		WithdrawalRecordEntity withdrawalRecordEntity = new WithdrawalRecordEntity();
		withdrawalRecordEntity.setAgentId(record.getCurrentAgentId());
		//计算当前钱包余额=代理商钱包余额+当前转入金额
		UsersEntity usersEntity = usersService.getById(record.getCurrentAgentId());
		withdrawalRecordEntity.setRemainingBalance(usersEntity.getMoney().add(commission));
		withdrawalRecordEntity.setAmount(commission);
		withdrawalRecordEntity.setUserUid(usersEntity.getUserUid());
		withdrawalRecordEntity.setUserName(usersEntity.getUserName());
		withdrawalRecordEntity.setStatus(WithdrawalRecordSatusEnum.WAIT);
		withdrawalRecordEntity.setReviewMethod(ReviewMethodEnum.AUTO);
		withdrawalRecordEntity.setTransactionType(TransactionTypeEnum.IN);
		withdrawalRecordEntity.setWithdrawalTime(new Date());
		withdrawalRecordService.saveOrUpdate(withdrawalRecordEntity);
	}

	// 抽象方法
	protected abstract RebateConfigEntity getRebateConfig(BaseRecord record);

	protected abstract List<RebateConfigEntity> getSubordinateConfig(BaseRecord record, RebateConfigEntity currentConfig);

	// 获取模式标识（由子类实现）
	protected abstract String getLevelMode();

	protected abstract void updateOriginalRecordStatus(BaseRecord record);

	// 公共方法：生成返佣记录
	protected void generateCommissionRecord(BaseRecord record, RebateConfigEntity config, BigDecimal commission) {
		if (commission.compareTo(BigDecimal.ZERO) <= 0) {
			return;
		}
		CommissionRecordsEntity commissionRecord = new CommissionRecordsEntity();
		UsersEntity usersEntity = usersService.getById(record.getCurrentAgentId());
		UsersEntity usersQry = usersService.getById(record.getUserId());
		commissionRecord.setAgentId(record.getCurrentAgentId());
		commissionRecord.setUserId(record.getUserId());
		commissionRecord.setOrderNo(record.getOrderNo());
		commissionRecord.setRebateCommission(commission);
		commissionRecord.setLevelMode(getLevelMode());
		commissionRecord.setSymbol(record.getSymbol());
		commissionRecord.setSettlementStatus(SettlementStatusEnum.UNSETTLED);
		commissionRecord.setOrderNo(record.getOrderNo());
		commissionRecord.setTradeAccountId(record.getTradeAccountId());
		commissionRecord.setRebateType(config.getRebateType());
		commissionRecord.setTradeVolume(record.getTradeVolume());
		commissionRecord.setRebateCustomer(usersEntity.getUserName());
		//commissionRecord.setRebateConfigId(config.getId());
		commissionRecord.setStatisticPeriod(config.getStatisticPeriod());
		commissionRecord.setRebateValue(record.getRebateValue());
		commissionRecord.setAccountGroupName(record.getTradeGroupName());
		commissionRecord.setOrderTime(record.getCreateTime());
		commissionRecord.setRebateCommission(commission);
		commissionRecord.setCreateTime(new Date());
		commissionRecord.setTradeDirection(record.getTradeVolume().intValue() == TradeDirectionEnum.BUY.getStatus() ? TradeDirectionEnum.BUY : TradeDirectionEnum.SELL);
		commissionRecord.setRealizedProfitLoss(record.getRealizedProfitLoss());
		commissionRecord.setHandlingFee(record.getHandlingFees());
		commissionRecord.setUserName(usersQry.getUserName());
		commissionRecord.setUserUid(usersQry.getUserUid());
		commissionRecord.setCloseTime(record.getCreateTime());
		commissionRecord.setOpenTime(record.getOpenTime());
		commissionRecord.setNetDeposit(record.getNetDeposit());
		commissionMapper.insert(commissionRecord);
	}

}
