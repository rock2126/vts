package org.trade.agent.service.template;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.trade.agent.context.BaseRecord;
import org.trade.agent.entity.*;
import org.trade.agent.enums.LevelTypeEnum;
import org.trade.agent.mapper.RebateConfigMapper;
import org.trade.agent.mapper.TradeRecordsMapper;
import org.trade.agent.mapper.UsersMapper;
import org.trade.agent.service.IAccountGroupService;
import org.trade.agent.service.IRebateConfigService;
import org.trade.agent.service.ITradeAccountService;

import jakarta.annotation.Resource;
import java.util.Collections;
import java.util.List;

@Component
public class LevelRebateTemplate extends AbstractRebateTemplate {
	@Autowired
	private RebateConfigMapper levelConfigMapper;
	@Autowired
	private UsersMapper agentUserMapper;
	@Autowired
	private TradeRecordsMapper tradeRecordsMapper;

	@Resource
	private IRebateConfigService rebateConfigService;

	@Resource
	private ITradeAccountService tradeAccountService;

	@Resource
	private IAccountGroupService accountGroupService;

	@Override
	protected RebateConfigEntity getRebateConfig(BaseRecord record) {
		UsersEntity usersEntity = agentUserMapper.selectById(record.getUserId());
		if (null == usersEntity || null == usersEntity.getAgentId() || usersEntity.getAgentId() <= 0L) {
			return null;
		}
		// 绑定时间锚点校验：绑定前的历史平仓订单不追算返佣（E-01）
		if (usersEntity.getBindTime() != null && record.getCreateTime() != null
			&& record.getCreateTime().before(usersEntity.getBindTime())) {
			return null;
		}
		record.setCurrentAgentId(usersEntity.getAgentId());
		UsersEntity agentUser = agentUserMapper.selectById(usersEntity.getAgentId());
		if (null == agentUser || null == agentUser.getLevelId()) {
			return null;
		}
		AgentTradeAccountEntity agentTradeAccountEntity = tradeAccountService.getById(record.getTradeAccountId());
		if (null == agentTradeAccountEntity) {
			return null;
		}
		AgentAccountGroupEntity accountGroupEntity = accountGroupService != null && agentTradeAccountEntity.getAccountGroupId() != null
			? accountGroupService.getById(agentTradeAccountEntity.getAccountGroupId())
			: null;
		String groupName = accountGroupEntity != null ? accountGroupEntity.getGroupName() : agentTradeAccountEntity.getName();
		if (record.getTradeGroupName() == null) {
			record.setTradeGroupName(groupName);
		}
		RebateConfigEntity rebateConfigEntity = rebateConfigService.findBestMatch(
			agentUser.getLevelId(),
			groupName,
			record.getSymbol()
		);
		if (rebateConfigEntity != null) {
			record.setRebateValue(rebateConfigEntity.getRebateValue());
		}
		return rebateConfigEntity;
	}

	@Override
	protected List<RebateConfigEntity> getSubordinateConfig(BaseRecord record, RebateConfigEntity currentConfig) {
		// 等级模式无需下级极差配置，返回空集合由模板按单级计算，避免 NPE
		return Collections.emptyList();
	}

	@Override
	protected void updateOriginalRecordStatus(BaseRecord record) {
		if (record instanceof AgentTradeRecordsEntity) {
			AgentTradeRecordsEntity tradeRecord = (AgentTradeRecordsEntity) record;
			tradeRecord.setStatus(1);
			if (tradeRecordsMapper != null) {
				tradeRecordsMapper.updateById(tradeRecord);
			}
		}
	}

	@Override
	protected String getLevelMode() {
		return LevelTypeEnum.SINGLE.getType();
	}
}
