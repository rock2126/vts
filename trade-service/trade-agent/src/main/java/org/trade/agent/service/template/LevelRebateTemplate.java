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

import javax.annotation.Resource;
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
		//查交易的用户信息
		UsersEntity usersEntity = agentUserMapper.selectById(record.getUserId());
		//无代理商返回
		if (null == usersEntity.getAgentId()) {
			return null;
		}
		record.setCurrentAgentId(usersEntity.getAgentId());
		//查交易的用户信息对应的代理商用户
		UsersEntity user = agentUserMapper.selectById(usersEntity.getAgentId());
		//根据交易账户ID查找交易账户详情
		AgentTradeAccountEntity agentTradeAccountEntity = tradeAccountService.getById(record.getTradeAccountId());
		//根据交易订单记录匹配返佣配置
		RebateConfigEntity rebateConfigEntity = rebateConfigService.findBestMatch(
			user.getLevelId(),
			agentTradeAccountEntity.getName(),
			record.getSymbol()
		);
		return rebateConfigEntity;
	}

	@Override
	protected List<RebateConfigEntity> getSubordinateConfig(BaseRecord record, RebateConfigEntity currentConfig) {
		// 等级模式无需下级配置
		return null;
	}

	@Override
	protected void updateOriginalRecordStatus(BaseRecord record) {
		// 更新交易记录状态为已处理
		if (record instanceof AgentTradeRecordsEntity) {
			AgentTradeRecordsEntity tradeRecord = (AgentTradeRecordsEntity) record;
			tradeRecord.setStatus(1);
			tradeRecordsMapper.updateById(tradeRecord);
		}
	}

	@Override
	protected String getLevelMode() {
		return LevelTypeEnum.SINGLE.getType();
	}
}
