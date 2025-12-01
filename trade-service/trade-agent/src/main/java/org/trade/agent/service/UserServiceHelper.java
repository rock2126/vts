package org.trade.agent.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.utils.StringUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.trade.agent.count.AgentClosureRelation;
import org.trade.agent.count.AgentCommissionTotal;
import org.trade.agent.count.AgentFundStats;
import org.trade.agent.count.AgentTradeStats;
import org.trade.agent.dto.UserPageDTO;
import org.trade.agent.dto.UsersDTO;
import org.trade.agent.entity.AgentAccountGroupEntity;
import org.trade.agent.entity.CommissionRecordsEntity;
import org.trade.agent.entity.MultiLevelConfigEntity;
import org.trade.agent.entity.UsersClosureEntity;
import org.trade.agent.enums.UserTypeEnum;
import org.trade.agent.mapper.*;
import org.trade.agent.vo.RebateInfoVO;
import org.trade.agent.vo.UsersVO;
import org.trade.agent.vo.WithdrawalRecordVO;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@Slf4j
public class UserServiceHelper {
	@Resource
	private UsersClosureMapper agentClosureMapper;
	@Resource
	private FundRecordsMapper agentFundRecordMapper;

	@Resource
	private WithdrawalRecordMapper withdrawalRecordMapper;

	@Resource
	private TradeRecordsMapper agentTradeRecordMapper;
	@Resource
	private CommissionRecordsMapper agentCommissionMapper;
	@Resource
	private IAccountGroupService accountGroupService;

	public void setAgentId(UsersDTO usersDTO) {
		if (UserTypeEnum.AGENT.equals(usersDTO.getPlatformType())) {
			//代理商后台
			usersDTO.setAgentId(AuthUtil.getUserId());
		} else if (usersDTO.getUserType() == null) {
			//顶级代理商
			usersDTO.setAgentId(0L);
		}
	}

	// 辅助方法：如果用户信息不为空，清除代理商 ID
	public void clearAgentIdIfUserInfoProvided(UsersDTO usersDTO) {
		if (!StringUtils.isEmpty(usersDTO.getUserName()) ||
			!StringUtils.isEmpty(usersDTO.getUserUid()) ||
			!StringUtils.isEmpty(usersDTO.getEmail()) ||
			!StringUtils.isEmpty(usersDTO.getPhone())) {
			usersDTO.setAgentId(null);
		}
	}

	public void setUserValue(List<UsersVO> usersVOList, UsersDTO usersDTO) {
		try {
			if (null == usersDTO.getUserType()) {
				//代理商处理
				List<String> userIdList = usersVOList.stream()
					.map(UsersVO::getUserUid)
					.collect(Collectors.toList());
				//列表所有用户ID
				List<Long> originalAgentIds = usersVOList.stream()
					.map(UsersVO::getId)
					.collect(Collectors.toList());

				//批量获取所有后代ID关系（包含自己）
				List<AgentClosureRelation> closureRelations = agentClosureMapper.getDescendantsByAncestors(originalAgentIds);
				//构建代理商->后代ID的映射关系
				Map<Long, List<Long>> agentDescendantsMap = closureRelations.stream()
					.collect(Collectors.groupingBy(
						AgentClosureRelation::getAncestor,
						Collectors.mapping(AgentClosureRelation::getDescendant, Collectors.toList())
					));
				//列表用户所有后代
				Set<Long> allUserIds = closureRelations.stream()
					.map(AgentClosureRelation::getDescendant)
					.collect(Collectors.toSet());
				Map<String, CommissionRecordsEntity> moneyDetailMap = new HashMap<>();
				if (usersDTO.getPlatformType().equals(UserTypeEnum.AGENT)) {
					List<AgentClosureRelation> agentIdList = agentClosureMapper.getDescendantsByAncestors(Collections.singletonList(AuthUtil.getUserId()));
					List<Long> agentIds = agentIdList.stream()
						.map(AgentClosureRelation::getDescendant)
						.collect(Collectors.toList());
					moneyDetailMap = userIdList.isEmpty()
						? new HashMap<>()
						: agentCommissionMapper.selectCommissionByUserIds(userIdList, usersDTO, agentIds)
						.stream()
						.collect(Collectors.toMap(CommissionRecordsEntity::getUserUid, Function.identity()));
				} else {
					//根据列表所有ID查它的返佣明细
					moneyDetailMap = userIdList.isEmpty()
						? new HashMap<>()
						: agentCommissionMapper.selectCommissionByUserIds(userIdList, usersDTO, null)
						.stream()
						.collect(Collectors.toMap(CommissionRecordsEntity::getUserUid, Function.identity()));
				}
				//批量查询资金记录
				Map<Long, AgentFundStats> fundStatsMap = allUserIds.isEmpty()
					? new HashMap<>()
					: agentFundRecordMapper.selectFundStatsByUserIds(new ArrayList<>(allUserIds), usersDTO)
					.stream()
					.collect(Collectors.toMap(AgentFundStats::getUserId, Function.identity()));
				//批量查询交易记录
				Map<Long, AgentTradeStats> tradeStatsMap = allUserIds.isEmpty()
					? new HashMap<>()
					: agentTradeRecordMapper.selectTradeStatsByUserIds(new ArrayList<>(allUserIds), usersDTO)
					.stream()
					.collect(Collectors.toMap(AgentTradeStats::getUserId, Function.identity()));
				//未结算佣金(不算名下)
				Map<Long, BigDecimal> unsettledCommissionMap = agentCommissionMapper
					.getUnsettledCommissionsByAgentIds(originalAgentIds, usersDTO)
					.stream()
					.collect(Collectors.toMap(
						AgentCommissionTotal::getUserId,
						AgentCommissionTotal::getTotalCommission
					));
				//名下客户和自己累计给自己产生了多少佣金
				Map<Long, BigDecimal> totalSubUserCommissionMap = allUserIds.isEmpty()
					? new HashMap<>()
					: agentCommissionMapper
					.getSubUserCommissionsByAgentIds(new ArrayList<>(allUserIds), usersDTO)
					.stream()
					.collect(Collectors.toMap(
						AgentCommissionTotal::getUserId,
						AgentCommissionTotal::getTotalCommission
					));
				//查自己的产生佣金，这个是针对一级代理商，必须是自己交易的，那user_id和agent_id一致
				Map<Long, BigDecimal> totalCommissionMap = originalAgentIds.isEmpty()
					? new HashMap<>()
					: agentCommissionMapper
					.getTotalCommissionByUserIds(originalAgentIds, usersDTO)
					.stream()
					.collect(Collectors.toMap(
						AgentCommissionTotal::getUserId,
						AgentCommissionTotal::getTotalCommission
					));
				//返佣钱包余额
				Map<Long, BigDecimal> moneyMap = originalAgentIds.isEmpty()
					? new HashMap<>()
					: withdrawalRecordMapper
					.getTotalMoneyByUserIds(originalAgentIds, usersDTO)
					.stream()
					.collect(Collectors.toMap(
						WithdrawalRecordVO::getAgentId,
						WithdrawalRecordVO::getAmount
					));
				//按代理商聚合统计结果
				Map<String, CommissionRecordsEntity> finalMoneyDetailMap = moneyDetailMap;
				usersVOList.forEach(user -> {
					Long agentId = user.getId();
					List<Long> descendants = agentDescendantsMap.getOrDefault(agentId, Collections.emptyList());
					//直间接邀请客户人数
					user.setNumberOfCustomers(descendants.size() - 1);//上面是自己也查出来了，所以这里减1
					// 聚合资金数据
					BigDecimal totalDeposit = BigDecimal.ZERO;
					BigDecimal totalWithdraw = BigDecimal.ZERO;
					if (!CollectionUtils.isEmpty(descendants)) {
						for (Long userId : descendants) {
							AgentFundStats stats = fundStatsMap.get(userId);
							if (stats != null) {
								totalDeposit = totalDeposit.add(stats.getTotalDeposit());
								totalWithdraw = totalWithdraw.add(stats.getTotalWithdrawal().abs());
							}
						}
					}
					BigDecimal netDeposit = (totalDeposit != null ? totalDeposit : BigDecimal.ZERO)
						.subtract(totalWithdraw != null ? totalWithdraw.abs() : BigDecimal.ZERO);
					user.setNetDeposit(netDeposit);
					user.setDeposit(totalDeposit);
					user.setWithdrawal(totalWithdraw);
					user.setTotalWithdrawal(totalWithdraw);
					user.setTotalDeposit(totalDeposit);
					//聚合交易数据
					BigDecimal totalProfit = BigDecimal.ZERO;
					BigDecimal totalFees = BigDecimal.ZERO;
					BigDecimal totalVolume = BigDecimal.ZERO;
					for (Long userId : descendants) {
						AgentTradeStats stats = tradeStatsMap.get(userId);
						if (stats != null) {
							totalProfit = totalProfit.add(stats.getTotalRealizedProfitLoss());
							totalFees = totalFees.add(stats.getTotalHandlingFees());
							totalVolume = totalVolume.add(stats.getTotalTradeVolume());
						}
					}
					user.setRealizedProfitLoss(totalProfit);
					user.setHandlingFee(totalFees);
					user.setTradeVolume(totalVolume);
					//钱包余额
					user.setWalletBalance(user.getMoney());
					//未结算佣金（仅自己，不含名下）
					user.setUnsettledRebateBalance(
						unsettledCommissionMap.getOrDefault(agentId, BigDecimal.ZERO)
					);
					//如果是一级以下用户，就是它给它所有上级产生的佣金
					if (user.getAgentId() == null || user.getAgentId() != 0) {
						CommissionRecordsEntity commissionRecordsEntity = finalMoneyDetailMap.getOrDefault(user.getUserUid(), new CommissionRecordsEntity());
						user.setGenerateCommission(commissionRecordsEntity.getRebateCommission());
					} else {
						//产生佣金，只是用户自己，不含名下
						user.setGenerateCommission(totalCommissionMap.getOrDefault(agentId, BigDecimal.ZERO));
					}
					//返佣钱包余额
					user.setMoney(moneyMap.getOrDefault(agentId, BigDecimal.ZERO));
					//名下累计产生佣金，自己交易的，和下级交易的给自己产生了多少佣金
					BigDecimal totalSubCommission = totalSubUserCommissionMap.getOrDefault(user.getId(), BigDecimal.ZERO);
					user.setAccumulatedCommission(totalSubCommission);
				});
			}
		} catch (Exception e) {
			log.error(e.getMessage());
		}
	}

	public void setUserPageValue(List<UsersVO> usersVOList, UserPageDTO userPageDTO) {
		UsersDTO usersDTO = new UsersDTO();
		BeanUtils.copyProperties(userPageDTO, usersDTO);
		//列表所有用户ID
		List<Long> allUserIds = usersVOList.stream()
			.map(UsersVO::getId)
			.collect(Collectors.toList());
		//批量查询资金记录
		Map<Long, AgentFundStats> fundStatsMap = allUserIds.isEmpty()
			? new HashMap<>()
			: agentFundRecordMapper.selectFundStatsByUserIds(new ArrayList<>(allUserIds), usersDTO)
			.stream()
			.collect(Collectors.toMap(AgentFundStats::getUserId, Function.identity()));
		//批量查询交易记录
		Map<Long, AgentTradeStats> tradeStatsMap = allUserIds.isEmpty()
			? new HashMap<>()
			: agentTradeRecordMapper.selectTradeStatsByUserIds(new ArrayList<>(allUserIds), usersDTO)
			.stream()
			.collect(Collectors.toMap(AgentTradeStats::getUserId, Function.identity()));
		usersVOList.forEach(user -> {
			AgentTradeStats stats = tradeStatsMap.get(user.getId());
			if (stats != null) {
				user.setRealizedProfitLoss(stats.getTotalRealizedProfitLoss());
				user.setHandlingFee(stats.getTotalHandlingFees());
				user.setTradeVolume(stats.getTotalTradeVolume());
			}
			AgentFundStats agentFundStats = fundStatsMap.get(user.getId());
			if (agentFundStats != null) {
				user.setTotalDeposit(agentFundStats.getTotalDeposit());
				user.setTotalWithdrawal(agentFundStats.getTotalWithdrawal());
				user.setNetDeposit(agentFundStats.getTotalDeposit().subtract(agentFundStats.getTotalWithdrawal().abs()));
			}
		});
	}

	public UsersClosureEntity createClosureRecord(Long ancestor, Long descendant, long depth) {
		UsersClosureEntity record = new UsersClosureEntity();
		record.setAncestor(ancestor);
		record.setDescendant(descendant);
		record.setDepth(depth);
		record.setCreateTime(new Date());
		return record;
	}


	public void validateUniqueFields(List<MultiLevelConfigEntity> configList) {
		if (CollectionUtils.isEmpty(configList)) {
			return;
		}
		configList.forEach(multiLevelConfigEntity -> {
			if (multiLevelConfigEntity.getRebateValue() == null) {
				throw new IllegalArgumentException("值不能为空");
			}
			if (multiLevelConfigEntity.getRebateValue().compareTo(BigDecimal.ZERO) < 0) {
				throw new IllegalArgumentException("值必须不能为负数");
			}
			if (multiLevelConfigEntity.getSortIndex() == null) {
				throw new IllegalArgumentException("排序字段不能为空");
			}
			if (multiLevelConfigEntity.getAccountGroupId() == null) {
				throw new IllegalArgumentException("账户组ID不能为空");
			}
			if (StringUtil.isEmpty(multiLevelConfigEntity.getSymbol())) {
				throw new IllegalArgumentException("交易品种不能为空");
			}
			if (multiLevelConfigEntity.getRebateType() == null) {
				throw new IllegalArgumentException("类型不能为空");
			}

		});

		List<String> errorMessages = new ArrayList<>();
		Set<String> uniqueConfigs = new HashSet<>();
		for (MultiLevelConfigEntity dto : configList) {
			String uniqueKey = generateUniqueKey(dto);
			AgentAccountGroupEntity agentAccountGroupEntity = accountGroupService.getById(dto.getAccountGroupId());
			// 校验是否已经存在
			if (!uniqueConfigs.add(uniqueKey)) {
				errorMessages.add(String.format(
					"账户组=%s, 交易品种=%s,类型=%s已存在",
					null != agentAccountGroupEntity ? agentAccountGroupEntity.getGroupName() : "*", dto.getSymbol(), dto.getRebateType().getName()
				));
			}
		}
		if (!errorMessages.isEmpty()) {
			throw new IllegalArgumentException("字段重复: " + String.join("; ", errorMessages));
		}
	}

	/**
	 * 生成唯一键
	 *
	 * @param dto 配置项数据传输对象
	 * @return 唯一键字符串
	 */
	private String generateUniqueKey(MultiLevelConfigEntity dto) {
		return dto.getAccountGroupId() + "-" + dto.getSymbol() + "-" + dto.getRebateType();
	}

	public void setLevelConfigCount(RebateInfoVO rebateInfoVO) {
		rebateInfoVO.setAchievedUserCount(0);
		rebateInfoVO.setAchievedNetDeposit(BigDecimal.ZERO);
		rebateInfoVO.setAchievedNetDeposit(BigDecimal.ZERO);
		rebateInfoVO.setAchievedNetValue(BigDecimal.ZERO);
	}
}
