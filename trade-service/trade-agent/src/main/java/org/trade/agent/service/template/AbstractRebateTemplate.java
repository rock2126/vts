package org.trade.agent.service.template;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.trade.agent.context.BaseRecord;
import org.trade.agent.entity.*;
import org.trade.agent.enums.*;
import org.trade.agent.mapper.CommissionRecordsMapper;
import org.trade.agent.service.IUsersService;
import org.trade.agent.service.IWithdrawalRecordService;
import org.trade.agent.service.factory.RebateStrategyFactory;
import org.trade.agent.service.strategy.RebateStrategy;

import jakarta.annotation.Resource;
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
			// 无代理商或无匹配规则，标记已处理并返回
			updateOriginalRecordStatus(record);
			return;
		}
		// 如果显式指定了统计周期且不一致，暂停返佣计算
		if (record.getPeriodType() != null && config.getStatisticPeriod() != null
			&& !config.getStatisticPeriod().equals(record.getPeriodType())) {
			return;
		}
		// 2. 获取下级配置（等级模式为空，直接按单级算佣）
		List<RebateConfigEntity> rebateConfigEntityList = getSubordinateConfig(record, config);
		RebateStrategy strategy = strategyFactory.getStrategy(config.getRebateType());
		if (strategy == null) {
			updateOriginalRecordStatus(record);
			return;
		}
		if (rebateConfigEntityList == null || rebateConfigEntityList.isEmpty()) {
			BigDecimal commission = strategy.calculate(config, null, record);
			generateCommissionRecord(record, config, commission);
			updateOriginalRecordStatus(record);
			return;
		}
		rebateConfigEntityList.forEach(rebateConfigEntity -> {
			BigDecimal commission = strategy.calculate(config, rebateConfigEntity, record);
			generateCommissionRecord(record, config, commission);
		});
		updateOriginalRecordStatus(record);
	}

	// 抽象方法
	protected abstract RebateConfigEntity getRebateConfig(BaseRecord record);

	protected abstract List<RebateConfigEntity> getSubordinateConfig(BaseRecord record, RebateConfigEntity currentConfig);

	// 获取模式标识（由子类实现）
	protected abstract String getLevelMode();

	protected abstract void updateOriginalRecordStatus(BaseRecord record);

	// 公共方法：生成返佣记录（保留高精度金额，不丢弃 0.0040 等微额）
	protected void generateCommissionRecord(BaseRecord record, RebateConfigEntity config, BigDecimal commission) {
		if (commission == null || commission.compareTo(BigDecimal.ZERO) <= 0) {
			return;
		}
		// 幂等校验：同一 (订单号, 获佣代理ID, 返佣方式) 最多生成一条返佣记录
		if (record.getOrderNo() != null && record.getCurrentAgentId() != null && config.getRebateType() != null) {
			Long existing = commissionMapper.selectCount(Wrappers.<CommissionRecordsEntity>lambdaQuery()
				.eq(CommissionRecordsEntity::getOrderNo, record.getOrderNo())
				.eq(CommissionRecordsEntity::getAgentId, record.getCurrentAgentId())
				.eq(CommissionRecordsEntity::getRebateType, config.getRebateType())
				.eq(CommissionRecordsEntity::getIsDeleted, 0));
			if (existing != null && existing > 0) {
				return;
			}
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
		commissionRecord.setTradeAccountId(record.getTradeAccountId());
		commissionRecord.setRebateType(config.getRebateType());
		commissionRecord.setTradeVolume(record.getTradeVolume());
		commissionRecord.setRebateCustomer(usersEntity != null ? usersEntity.getUserName() : null);
		commissionRecord.setStatisticPeriod(config.getStatisticPeriod());
		commissionRecord.setRebateValue(record.getRebateValue() != null ? record.getRebateValue() : config.getRebateValue());
		commissionRecord.setAccountGroupName(record.getTradeGroupName());
		commissionRecord.setOrderTime(record.getCreateTime());
		commissionRecord.setCreateTime(new Date());
		// 严格保留原始交易买卖方向，而非从交易手数推导
		commissionRecord.setTradeDirection(record.getTradeDirection());
		commissionRecord.setRealizedProfitLoss(record.getRealizedProfitLoss());
		commissionRecord.setHandlingFee(record.getHandlingFees());
		commissionRecord.setUserName(usersQry != null ? usersQry.getUserName() : null);
		commissionRecord.setUserUid(usersQry != null ? usersQry.getUserUid() : null);
		commissionRecord.setCloseTime(record.getCreateTime());
		commissionRecord.setOpenTime(record.getOpenTime());
		commissionRecord.setNetDeposit(record.getNetDeposit());
		commissionRecord.setIsDeleted(0);
		commissionMapper.insert(commissionRecord);
	}

}
