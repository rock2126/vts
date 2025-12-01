package org.trade.agent.service.template;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.mp.support.Condition;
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

import javax.annotation.Resource;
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
		// 获取所有上级代理商ID,包括自己，自己交易的订单自己也能获得
		List<Long> ancestorIds = closureMapper.findAncestors(record.getUserId());
		if (CollectionUtils.isEmpty(ancestorIds)) {
			//当前交易账号如果不是代理商，也没有上级代理商不处理返佣，直接返回
			updateOriginalRecordStatus(record);
			return;
		}
		//锁定交易用户及所有上级代理商返佣配置修改
		lockAgentConfigModify(ancestorIds);
		ancestorIds.forEach(ancestorId -> {
			//支持多个返佣类型匹配，手续费，固定金额，净入金，亏
			AgentTradeAccountEntity agentTradeAccountEntity = tradeAccountService.getById(record.getTradeAccountId());
			if (null == agentTradeAccountEntity) {
				return;
			}
			// 1. 获取当前上级的配置
			AgentAccountGroupEntity accountGroupEntity = accountGroupService.getById(agentTradeAccountEntity.getAccountGroupId());
			QueryWrapper<AgentTradeSymbolsEntity> queryWrapper = new QueryWrapper<>();
			queryWrapper.eq("symbol", record.getSymbol());
			AgentTradeSymbolsEntity symbolsEntity = tradeSymbolsService.getOne(queryWrapper);
			AgentTradeSymbolGroupEntity agentTradeSymbolGroupEntity = tradeSymbolGroupService.getById(symbolsEntity.getSymbolGroupId());
			List<MultiLevelConfigEntity> multiLevelConfigEntityList = multiLevelConfigMapper.findBestMatch(ancestorId, accountGroupEntity.getGroupName(), record.getSymbol(), agentTradeSymbolGroupEntity.getGroupName());
			List<RebateConfigEntity> rebateConfigEntityList = multiLevelConfigEntityList.stream().map(multiLevelConfigEntity -> {
				RebateConfigEntity rebateConfigEntity = new RebateConfigEntity();
				// 拷贝属性
				BeanUtils.copyProperties(multiLevelConfigEntity, rebateConfigEntity);
				return rebateConfigEntity;
			}).collect(Collectors.toList());
			//Map<Long, List<String>> accountAcountMap = splitTradeSymbols(rebateConfigEntityList);
			//这里循环多种返佣方式（固定金额，手续费百分比)
			rebateConfigEntityList.forEach(rebateConfigEntity -> {
				//如果统计周期不一致，暂停返佣计算
				if (rebateConfigEntity.getStatisticPeriod().equals(record.getPeriodType())) {
					return;
				}
				//账户组不是*，交易品种匹配规则如果是*，表示匹配该账户组里面所有的交易品种规则，组装成交易品种和当前订单的交易品种比对，如果不存在
				//本次不需要处理，如果存在，继续处理
//				if (!rebateConfigEntity.getAccountGroupName().equals("*") && rebateConfigEntity.getSymbol().equals("*")) {
//					List<String> accountAccountSymbols = accountAcountMap.get(rebateConfigEntity.getAccountGroupId());
//					if (!accountAccountSymbols.contains(record.getSymbol())) {
//						//如果订单的交易品种匹配不上*包含的交易组ID的交易品种，这里不处理，不返佣
//						return;
//					}
//				}
				// 2. 获取直接下级配置
				RebateConfigEntity subConfig = getSubordinateConfig(ancestorId, record.getUserId(), rebateConfigEntity);
				// 3. 计算返佣金额
				RebateStrategy strategy = strategyFactory.getStrategy(rebateConfigEntity.getRebateType());
				BigDecimal commission = strategy.calculate(rebateConfigEntity, subConfig, record);
				record.setCurrentAgentId(ancestorId);
				if (commission.compareTo(BigDecimal.ZERO) <= 0) {
					return;
				}
				// 4.生成返佣记录
				BigDecimal currentRate = rebateConfigEntity != null && rebateConfigEntity.getRebateValue() != null ? rebateConfigEntity.getRebateValue() : BigDecimal.ZERO;
				BigDecimal subRate = subConfig != null && subConfig.getRebateValue() != null ? subConfig.getRebateValue() : BigDecimal.ZERO;
				BigDecimal rate = currentRate.subtract(subRate);
				record.setRebateValue(rate);
				generateCommissionRecord(record, rebateConfigEntity, commission);
			});
		});
		// 5. 更新原记录状态
		updateOriginalRecordStatus(record);
//		try {
//			Thread.sleep(30000);
//		} catch (InterruptedException e) {
//			System.err.println("Thread interrupted while sleeping!");
//			Thread.currentThread().interrupt();
//		}
		clearLockConfig(ancestorIds);
		log.info("处理生成返佣记录完成");
	}

	private void clearLockConfig(List<Long> ancestorIds) {
		ancestorIds.forEach(ancestorId -> {
			redisTemplate.delete(KeyConstant.PROCESS_COMMISSION_COUNT + ancestorId);
		});
		log.info("清除锁定返佣配置修改={}",JSON.toJSON(ancestorIds));
	}

	private void lockAgentConfigModify(List<Long> ancestorIds) {
		log.info("锁定返佣配置修改={}",JSON.toJSON(ancestorIds));
		/**
		 * 如果当前的代理商团队数据已经在运行，后台不允许变更这个团队所有人员的返佣配置
		 */
		ancestorIds.forEach(ancestorId -> {
			long count = redisTemplate.opsForValue().increment(KeyConstant.PROCESS_COMMISSION_COUNT + ancestorId, 1);
			if (count == 1) {
				// 设置过期时间
				redisTemplate.expire(KeyConstant.PROCESS_COMMISSION_COUNT, 300, TimeUnit.SECONDS);
			}
		});
	}

	/**
	 * 如果是*号匹配，根据账户组ID，查找对应的所有交易品种
	 *
	 * @param rebateConfigEntityList
	 * @return
	 */
	private Map<Long, List<String>> splitTradeSymbols(List<RebateConfigEntity> rebateConfigEntityList) {
		List<Long> accountGroupIdList = rebateConfigEntityList.stream().map(RebateConfigEntity::getAccountGroupId).collect(Collectors.toList());
		QueryWrapper<AgentAccountGroupSymbols> agentAccountGroupSymbolsQueryWrapper = new QueryWrapper<>();
		agentAccountGroupSymbolsQueryWrapper.in("account_group_id", accountGroupIdList);
		List<AgentAccountGroupSymbols> agentAccountGroupSymbolsList = accountGroupSymbolsMapper.selectList(agentAccountGroupSymbolsQueryWrapper);
		Map<Long, List<String>> groupedSymbols = agentAccountGroupSymbolsList.stream().collect(Collectors.groupingBy(
			AgentAccountGroupSymbols::getAccountGroupId,
			Collectors.mapping(AgentAccountGroupSymbols::getSymbols, Collectors.toList())));
		Map<Long, List<String>> finalResult = new HashMap<>();
		for (Map.Entry<Long, List<String>> entry : groupedSymbols.entrySet()) {
			Long accountGroupId = entry.getKey();
			List<String> symbols = entry.getValue();
			List<String> processedSymbols = symbols.stream().flatMap(symbol -> {
				String[] parts = symbol.split("/");  // 分割符号
				if (parts.length > 1 && parts[0].matches(".*")) {
					String commodity = symbol.split("/")[0];//提取交易品种组部分
					// 根据交易品种组查找所有相关的品种agent_trade_symbol_group
					QueryWrapper<AgentTradeSymbolGroupEntity> agentTradeSymbolGroupEntityQueryWrapper = new QueryWrapper<>();
					agentTradeSymbolGroupEntityQueryWrapper.eq("group_name", commodity);
					AgentTradeSymbolGroupEntity agentTradeSymbolGroupEntity = tradeSymbolGroupService.getOne(agentTradeSymbolGroupEntityQueryWrapper);
					List<String> relatedSymbols = new ArrayList<>();
					if (agentTradeSymbolGroupEntity != null) {
						QueryWrapper<AgentTradeSymbolsEntity> symbolQueryWrapper = new QueryWrapper<>();
						symbolQueryWrapper.eq("symbol_group_id", agentTradeSymbolGroupEntity.getId());
						List<AgentTradeSymbolsEntity> symbolEntities = tradeSymbolsService.getBaseMapper().selectList(symbolQueryWrapper);  // 假设 symbolService 已注入
						relatedSymbols = symbolEntities.stream().map(AgentTradeSymbolsEntity::getSymbol).collect(Collectors.toList());
					} else {
						relatedSymbols = Collections.emptyList();
					}
					return relatedSymbols.stream();
				} else {
					return Collections.singletonList(symbol).stream();//非*格式交易品种
				}
			}).collect(Collectors.toList());
			finalResult.put(accountGroupId, processedSymbols);
		}
		return finalResult;
	}

	@Override
	protected RebateConfigEntity getRebateConfig(BaseRecord record) {
		return null;
	}

	@Override
	protected List<RebateConfigEntity> getSubordinateConfig(BaseRecord record, RebateConfigEntity currentConfig) {
		// 获取直接下级代理商的配置
		Long subAgentId = closureMapper.findDirectSubAgent(record.getUserId());
		AgentTradeAccountEntity agentTradeAccountEntity = tradeAccountService.getById(record.getTradeAccountId());
		List<MultiLevelConfigEntity> multiLevelConfigEntityList = multiLevelConfigMapper.findBestMatch(
			subAgentId,
			agentTradeAccountEntity.getName(),
			record.getSymbol(),
			record.getSymbolGroupName()
		);
		List<RebateConfigEntity> rebateConfigEntitys = multiLevelConfigEntityList.stream()
			.map(multiLevelConfigEntity -> {
				RebateConfigEntity rebateConfigEntity = new RebateConfigEntity();
				BeanUtils.copyProperties(multiLevelConfigEntity, rebateConfigEntity);
				return rebateConfigEntity;
			})
			.collect(Collectors.toList());
		return rebateConfigEntitys;
	}

	@Override
	protected void updateOriginalRecordStatus(BaseRecord record) {
		AgentTradeRecordsEntity tradeRecordsEntity = tradeRecordsService.getById(record.getId());
		tradeRecordsEntity.setStatus(1);
		tradeRecordsService.saveOrUpdate(tradeRecordsEntity);
	}

	private RebateConfigEntity getSubordinateConfig(Long ancestorId, Long descendantId, RebateConfigEntity
		currentConfig) {
		Long subAgentId = closureMapper.findDirectSubAgentInPath(ancestorId, descendantId);
		//精确查询下级返佣配置（需传入 symbol 和 accountGroupId）
		MultiLevelConfigEntity subConfigEntity = multiLevelConfigMapper.findByAgentAndSymbolAndGroup(subAgentId, currentConfig.getSymbol(), currentConfig.getAccountGroupId(), currentConfig.getStatisticPeriod().getStatus(),currentConfig.getRebateType().getStatus());
		if (subConfigEntity == null) {
			// 下级无配置
			return null;
		}
		RebateConfigEntity rebateConfigEntity = new RebateConfigEntity();
		//为空说明没有下级代理商了
		if (null == subConfigEntity) {
			return null;
		}
		BeanUtils.copyProperties(subConfigEntity, rebateConfigEntity);
		return rebateConfigEntity;
	}

	@Override
	protected String getLevelMode() {
		return LevelTypeEnum.MULTIPLE.getType();
	}

}
