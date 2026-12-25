package org.trade.agent.service.template;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.trade.agent.constant.KeyConstant;
import org.trade.agent.context.BaseRecord;
import org.trade.agent.entity.*;
import org.trade.agent.enums.LevelTypeEnum;
import org.trade.agent.mapper.AccountGroupSymbolsMapper;
import org.trade.agent.mapper.MultiLevelConfigMapper;
import org.trade.agent.mapper.UsersClosureMapper;
import org.trade.agent.service.*;
import org.trade.agent.service.strategy.RebateStrategy;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Component
@Slf4j
public class MultiLevelRebateTemplate extends AbstractRebateTemplate {
	@Autowired
	private MultiLevelConfigMapper multiLevelConfigMapper;
	@Autowired
	private UsersClosureMapper closureMapper;

	@Resource
	private ITradeAccountService tradeAccountService;

	@Resource
	private IAccountGroupService accountGroupService;

	@Resource
	private ITradeSymbolGroupService tradeSymbolGroupService;

	@Resource
	private ITradeSymbolsService tradeSymbolsService;

	@Resource
	private ITradeRecordsService tradeRecordsService;

	@Resource
	private AccountGroupSymbolsMapper accountGroupSymbolsMapper;

	@Resource
	private RedisTemplate redisTemplate;

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void process(BaseRecord record) {
		log.info("处理生成未结算的返佣记录入参={}", JSON.toJSON(record));
		// 绑定时间锚点校验：绑定前的历史平仓订单不追算返佣（E-01）
		UsersEntity tradeUser = usersService.getById(record.getUserId());
		if (tradeUser != null && tradeUser.getBindTime() != null
			&& record.getCreateTime() != null && record.getCreateTime().before(tradeUser.getBindTime())) {
			log.info("订单平仓时间早于代理绑定时间，跳过算佣 orderNo={}", record.getOrderNo());
			updateOriginalRecordStatus(record);
			return;
		}
		// 获取所有上级代理商ID,包括自己，自己交易的订单自己也能获得
		List<Long> ancestorIds = closureMapper.findAncestors(record.getUserId());
		if (CollectionUtils.isEmpty(ancestorIds)) {
			// 当前交易账号如果不是代理商，也没有上级代理商不处理返佣，直接返回
			updateOriginalRecordStatus(record);
			return;
		}
		// 锁定交易用户及所有上级代理商返佣配置修改，并在 finally 中确保释放（E-05）
		lockAgentConfigModify(ancestorIds);
		try {
			AgentTradeAccountEntity agentTradeAccountEntity = tradeAccountService.getById(record.getTradeAccountId());
			if (null == agentTradeAccountEntity) {
				updateOriginalRecordStatus(record);
				return;
			}
			AgentAccountGroupEntity accountGroupEntity = accountGroupService.getById(agentTradeAccountEntity.getAccountGroupId());
			if (null == accountGroupEntity) {
				updateOriginalRecordStatus(record);
				return;
			}
			QueryWrapper<AgentTradeSymbolsEntity> queryWrapper = new QueryWrapper<>();
			queryWrapper.eq("symbol", record.getSymbol());
			AgentTradeSymbolsEntity symbolsEntity = tradeSymbolsService.getOne(queryWrapper);
			if (null == symbolsEntity) {
				updateOriginalRecordStatus(record);
				return;
			}
			AgentTradeSymbolGroupEntity agentTradeSymbolGroupEntity = tradeSymbolGroupService.getById(symbolsEntity.getSymbolGroupId());
			if (null == agentTradeSymbolGroupEntity) {
				updateOriginalRecordStatus(record);
				return;
			}
			String accountGroupName = accountGroupEntity.getGroupName();
			String symbolGroupName = agentTradeSymbolGroupEntity.getGroupName();
			if (record.getTradeGroupName() == null) {
				record.setTradeGroupName(accountGroupName);
			}

			for (Long ancestorId : ancestorIds) {
				List<MultiLevelConfigEntity> multiLevelConfigEntityList = multiLevelConfigMapper.findBestMatch(
					ancestorId, accountGroupName, record.getSymbol(), symbolGroupName);
				if (CollectionUtils.isEmpty(multiLevelConfigEntityList)) {
					continue;
				}
				List<RebateConfigEntity> rebateConfigEntityList = multiLevelConfigEntityList.stream().map(multiLevelConfigEntity -> {
					RebateConfigEntity rebateConfigEntity = new RebateConfigEntity();
					BeanUtils.copyProperties(multiLevelConfigEntity, rebateConfigEntity);
					return rebateConfigEntity;
				}).collect(Collectors.toList());

				for (RebateConfigEntity rebateConfigEntity : rebateConfigEntityList) {
					// 如果显式指定了统计周期且不一致，跳过
					if (record.getPeriodType() != null && rebateConfigEntity.getStatisticPeriod() != null
						&& !rebateConfigEntity.getStatisticPeriod().equals(record.getPeriodType())) {
						continue;
					}
					// 获取直接下级配置
					RebateConfigEntity subConfig = getSubordinateConfig(
						ancestorId, record.getUserId(), rebateConfigEntity, accountGroupName, record.getSymbol(), symbolGroupName);
					// 计算返佣金额
					RebateStrategy strategy = strategyFactory.getStrategy(rebateConfigEntity.getRebateType());
					if (strategy == null) {
						continue;
					}
					BigDecimal commission = strategy.calculate(rebateConfigEntity, subConfig, record);
					record.setCurrentAgentId(ancestorId);
					if (commission == null || commission.compareTo(BigDecimal.ZERO) <= 0) {
						continue;
					}
					BigDecimal currentRate = rebateConfigEntity.getRebateValue() != null ? rebateConfigEntity.getRebateValue() : BigDecimal.ZERO;
					BigDecimal subRate = subConfig != null && subConfig.getRebateValue() != null ? subConfig.getRebateValue() : BigDecimal.ZERO;
					record.setRebateValue(currentRate.subtract(subRate));
					generateCommissionRecord(record, rebateConfigEntity, commission);
				}
			}
			// 更新原记录状态
			updateOriginalRecordStatus(record);
			log.info("处理生成返佣记录完成");
		} finally {
			clearLockConfig(ancestorIds);
		}
	}

	private void clearLockConfig(List<Long> ancestorIds) {
		ancestorIds.forEach(ancestorId -> {
			String key = KeyConstant.PROCESS_COMMISSION_COUNT + ancestorId;
			Long remaining = redisTemplate.opsForValue().decrement(key);
			if (remaining == null || remaining <= 0) {
				redisTemplate.delete(key);
			}
		});
		log.info("清除锁定返佣配置修改={}", JSON.toJSON(ancestorIds));
	}

	private void lockAgentConfigModify(List<Long> ancestorIds) {
		log.info("锁定返佣配置修改={}", JSON.toJSON(ancestorIds));
		// 算佣期间短时锁定对应代理配置修改，TTL 精确绑定到含 ancestorId 的 Key
		ancestorIds.forEach(ancestorId -> {
			String key = KeyConstant.PROCESS_COMMISSION_COUNT + ancestorId;
			Long count = redisTemplate.opsForValue().increment(key, 1);
			if (count != null && count == 1L) {
				redisTemplate.expire(key, 300, TimeUnit.SECONDS);
			}
		});
	}

	@Override
	protected RebateConfigEntity getRebateConfig(BaseRecord record) {
		return null;
	}

	@Override
	protected List<RebateConfigEntity> getSubordinateConfig(BaseRecord record, RebateConfigEntity currentConfig) {
		Long subAgentId = closureMapper.findDirectSubAgent(record.getUserId());
		if (subAgentId == null) {
			return Collections.emptyList();
		}
		AgentTradeAccountEntity agentTradeAccountEntity = tradeAccountService.getById(record.getTradeAccountId());
		if (agentTradeAccountEntity == null) {
			return Collections.emptyList();
		}
		AgentAccountGroupEntity groupEntity = accountGroupService.getById(agentTradeAccountEntity.getAccountGroupId());
		String groupName = groupEntity != null ? groupEntity.getGroupName() : agentTradeAccountEntity.getName();
		List<MultiLevelConfigEntity> multiLevelConfigEntityList = multiLevelConfigMapper.findBestMatch(
			subAgentId, groupName, record.getSymbol(), record.getSymbolGroupName()
		);
		if (CollectionUtils.isEmpty(multiLevelConfigEntityList)) {
			return Collections.emptyList();
		}
		return multiLevelConfigEntityList.stream()
			.map(multiLevelConfigEntity -> {
				RebateConfigEntity rebateConfigEntity = new RebateConfigEntity();
				BeanUtils.copyProperties(multiLevelConfigEntity, rebateConfigEntity);
				return rebateConfigEntity;
			})
			.collect(Collectors.toList());
	}

	@Override
	protected void updateOriginalRecordStatus(BaseRecord record) {
		if (record.getId() == null) {
			return;
		}
		AgentTradeRecordsEntity tradeRecordsEntity = tradeRecordsService.getById(record.getId());
		if (tradeRecordsEntity != null) {
			tradeRecordsEntity.setStatus(1);
			tradeRecordsService.saveOrUpdate(tradeRecordsEntity);
		}
	}

	private RebateConfigEntity getSubordinateConfig(Long ancestorId, Long descendantId, RebateConfigEntity currentConfig,
													String accountGroupName, String symbol, String symbolGroupName) {
		Long subAgentId = closureMapper.findDirectSubAgentInPath(ancestorId, descendantId);
		if (subAgentId == null) {
			return null;
		}
		// 先查该直接下级针对实际平仓订单的最佳匹配规则（同返佣方式）
		List<MultiLevelConfigEntity> bestMatches = multiLevelConfigMapper.findBestMatch(
			subAgentId, accountGroupName, symbol, symbolGroupName);
		MultiLevelConfigEntity subConfigEntity = null;
		if (!CollectionUtils.isEmpty(bestMatches)) {
			subConfigEntity = bestMatches.stream()
				.filter(c -> c.getRebateType() == currentConfig.getRebateType())
				.findFirst()
				.orElse(null);
		}
		// 兼容旧配置：若最佳匹配未命中则退回同维度精确查询
		if (subConfigEntity == null && currentConfig.getStatisticPeriod() != null && currentConfig.getRebateType() != null) {
			subConfigEntity = multiLevelConfigMapper.findByAgentAndSymbolAndGroup(
				subAgentId,
				currentConfig.getSymbol(),
				currentConfig.getAccountGroupId(),
				currentConfig.getStatisticPeriod().getStatus(),
				currentConfig.getRebateType().getStatus()
			);
		}
		if (subConfigEntity == null) {
			return null;
		}
		RebateConfigEntity rebateConfigEntity = new RebateConfigEntity();
		BeanUtils.copyProperties(subConfigEntity, rebateConfigEntity);
		return rebateConfigEntity;
	}

	@Override
	protected String getLevelMode() {
		return LevelTypeEnum.MULTIPLE.getType();
	}

}
