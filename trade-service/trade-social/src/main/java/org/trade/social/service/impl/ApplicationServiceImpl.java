package org.trade.social.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.api.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springblade.common.constant.RedisKey;
import org.trade.core.entity.AccountGroupEntity;
import org.trade.core.entity.OrdersEntity;
import org.trade.core.entity.SymbolConfEntity;
import org.trade.core.enums.OrderCreateReason;
import org.trade.core.enums.TradeType;
import org.trade.core.feign.IAccountClient;
import org.trade.core.feign.ITradeClient;
import org.trade.core.vo.SocialProfitVO;
import org.trade.core.vo.save.OrderCreateVO;
import org.trade.core.vo.save.OrderMarginCreateVO;
import org.trade.social.constants.*;
import org.trade.social.entity.*;
import org.trade.social.mapper.OtherMapper;
import org.trade.social.service.*;
import org.trade.social.util.AssertUtils;
import org.trade.social.util.DateUtils;
import org.trade.social.vo.LeadOrderVO;
import org.trade.social.vo.detail.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

import static org.trade.social.constants.FlagEnum.*;

@Slf4j
@Service
public class ApplicationServiceImpl implements IApplicationService {


	@Autowired
	private ILeadService leadService;

	@Autowired
	private IFollowerOrdersService followerOrdersService;
	@Autowired
	private IFollowerService followerService;
	@Autowired
	private ILeadOrdersService leadOrdersService;
	@Autowired
	private ITradeAccountEarningService tradeAccountEarningService;
	@Autowired
	private IFollowerRecordService followerRecordService;
	@Autowired
	private ITradeClient tradeClient;
	@Autowired
	private BladeRedis bladeRedis;
	@Autowired
	private IAccountClient accountClient;
	@Autowired
	private OtherMapper otherMapper;

	@Autowired
	private IProfitSharingRecordService profitSharingRecordService;

	@Override
	public LeadDetailVO leadDetail(Long leadId) {
		LeadEntity leadEntity = leadService.getById(leadId);
		AssertUtils.assertTrue(leadEntity != null, "数据不存在");

		LeadDetailVO vo = new LeadDetailVO();
		vo.setGroupName(leadEntity.getAccountGroupName());
		vo.setDesc(leadEntity.getProjectDesc());
		vo.setImageUrl(leadEntity.getImageUrl());
		vo.setProjectName(leadEntity.getProjectName());
		vo.setAuditStatus(leadEntity.getAuditStatus());
		vo.setOpenFlag(leadEntity.getOpenFlag());
		vo.setCreateDayTotal(DateUtils.calculateDaysBetween(leadEntity.getCreateTime(), LocalDateTime.now()));
		BigDecimal money = leadService.getAccountMoney(leadEntity.getTradeAccountId(), leadEntity.getClientId(), leadEntity.getAccountGroupId());
		vo.setRemainingGuaranteedAmount(money);
		vo.setProfitSharingRatio(leadEntity.getProfitSharingRatio());
		vo.setAssetRequirement(leadEntity.getAssetRequirement());
		vo.setShareProfitTotal(getShareProfitTotal(leadEntity.getId()));
		vo.setShareProfitToday(getShareProfitToday(leadId));
		vo.setShareProfitYesterday(getShareProfitYesterday(leadId));
		vo.setAssetScaleTotal(getAssetScaleTotal(leadId));
		vo.setFollowerNumber(followerService.getFollowerTotal(leadId));
		vo.setProfitTotal(getProfitTotal(leadId));
		vo.setTradeAccountId(leadEntity.getTradeAccountId());
		vo.setAssetScaleLimit(leadEntity.getAssetScaleLimit());
		vo.setAssetRequirementLimit(leadEntity.getAssetRequirementLimit());
		vo.setMaxSupportCountLimit(leadEntity.getMaxSupportCountLimit());
		vo.setProfitSharingRatioLimit(leadEntity.getProfitSharingRatioLimit());
		vo.setAssetScale(leadEntity.getAssetScale());
		vo.setMaxSupportCount(leadEntity.getMaxSupportCount());
		AccountGroupEntity accountGroupEntity = otherMapper.getAccountGroupById(leadEntity.getAccountGroupId());
		vo.setGroupCode(accountGroupEntity.getGroupCode());
		Integer followerNumber = Math.toIntExact(followerService.getInProgressFollowerNumber(leadEntity.getId()));
		if (leadEntity.getMaxSupportCount() != null && leadEntity.getMaxSupportCount() <= followerNumber) {
			vo.setStatus(LeadStatusEnum.FULL.getValue());
		} else {
			vo.setStatus(LeadStatusEnum.AVAILABLE.getValue());
		}

		return vo;
	}


	@Override
	public LeadStatisticsVO getLeadStatistics(Long leadId, LocalDateTime startDatetime, LocalDateTime endDatetime) {
		LeadStatisticsVO vo = new LeadStatisticsVO();

		List<LeadOrdersEntity> ordersEntities = leadOrdersService.listProfit(leadId, startDatetime, endDatetime);
		vo.setAssetScaleTotal(getAssetScaleTotal(leadId));
		vo.setLastTradeTime(ordersEntities.stream().map(LeadOrdersEntity::getCreateTime).max(LocalDateTime::compareTo).orElse(null));

		Map<Long, LocalDateTime> inOrderCreateTimeMap = leadOrdersService.list(
			new QueryWrapper<LeadOrdersEntity>()
				.eq("lead_id", leadId)
				.eq("in_out", TradeType.IN.getCode())
		).stream()
			.filter(o -> o.getBagOrderId() != null && o.getCreateTime() != null)
			.collect(Collectors.toMap(LeadOrdersEntity::getBagOrderId, LeadOrdersEntity::getCreateTime, (a, b) -> a));

		long totalHoldingSeconds = 0L;
		long holdingPairCount = 0L;
		for (LeadOrdersEntity outOrder : ordersEntities) {
			if (outOrder.getBagOrderId() == null || outOrder.getCreateTime() == null) {
				continue;
			}
			LocalDateTime inTime = inOrderCreateTimeMap.get(outOrder.getBagOrderId());
			if (inTime == null || outOrder.getCreateTime().isBefore(inTime)) {
				continue;
			}
			totalHoldingSeconds += java.time.Duration.between(inTime, outOrder.getCreateTime()).getSeconds();
			holdingPairCount++;
		}
		vo.setAvgHoldingSeconds(holdingPairCount > 0 ? totalHoldingSeconds / holdingPairCount : 0L);

		Integer bagCount = ordersEntities.size();
		Long successProfitCount = ordersEntities.stream().filter(o -> o.getProfit().compareTo(BigDecimal.ZERO) > 0).count();
		boolean isZero = new BigDecimal(bagCount).equals(BigDecimal.ZERO) || new BigDecimal(successProfitCount).equals(BigDecimal.ZERO);

		vo.setWinRate(isZero ? BigDecimal.ZERO : BigDecimal.valueOf(successProfitCount).divide(BigDecimal.valueOf(bagCount), 2, BigDecimal.ROUND_HALF_UP).multiply(BigDecimal.valueOf(100)));

		List<EarningRateVO> earningRates = tradeAccountEarningService.list(leadId, startDatetime, endDatetime);
		if (!CollectionUtils.isEmpty(earningRates)) {
			EarningRateVO earningRateVO = earningRates.get(earningRates.size() - 1);
			vo.setEarningRateTotal(earningRateVO.getEarningRate());

			BigDecimal maxEarningRate = earningRates.stream()
				.map(EarningRateVO::getEarningRate)
				.reduce((a, b) -> a.max(b)).get();

			BigDecimal minEarningRate = earningRates.stream()
				.map(EarningRateVO::getEarningRate)
				.reduce((a, b) -> a.min(b)).get();

			vo.setRetracementRate(((maxEarningRate.subtract(minEarningRate)).multiply(maxEarningRate)));
			vo.setAverageProfitRate(earningRateVO.getEarningRate().multiply(new BigDecimal(earningRates.size())));
		}

		vo.setLeadProfit(ordersEntities.stream().map(LeadOrdersEntity::getProfit).reduce(BigDecimal.ZERO, BigDecimal::add));
		vo.setFollowerProfit(followerOrdersService.getProfitByLeadId(leadId, startDatetime, endDatetime));
		return vo;
	}

	@Override
	public LeadProfitStatisticsVO getLeadProfitStatistics(Long leadId, LocalDateTime startDatetime, LocalDateTime endDatetime) {
		LeadProfitStatisticsVO vo = new LeadProfitStatisticsVO();
		List<LeadOrdersEntity> ordersEntities = leadOrdersService.listProfit(leadId, startDatetime, endDatetime);
		Map<LocalDate, BigDecimal> calculateProfitByDate = ordersEntities.stream().collect(Collectors.groupingBy(o -> o.getCreateTime().toLocalDate(),
			// 计算每个日期的盈亏总和
			Collectors.reducing(BigDecimal.ZERO,    // 初始值为0
				o -> o.getProfit(),  // 累加每个订单的盈亏
				BigDecimal::add     // 使用BigDecimal的add方法进行累加
			)));
		vo.setProfitAmounts(calculateProfitByDate.entrySet().stream().map(entry -> new LeadProfitStatisticsVO.ProfitAmount(entry.getKey(), entry.getValue())).collect(Collectors.toList()));
		vo.setEarningRates(tradeAccountEarningService.list(leadId, startDatetime, endDatetime));
		return vo;
	}

	@Override
	public List<SymbolStatisticsVO> getLeadSymbolStatistics(Long leadId, LocalDateTime startDatetime, LocalDateTime endDatetime) {
		List<LeadOrderVO> leadOrders = leadOrdersService.listOrders(leadId, startDatetime, endDatetime);
		if (CollectionUtils.isEmpty(leadOrders)) {
			return Collections.emptyList();
		}
		Map<String, List<LeadOrderVO>> leadOrderMap = leadOrders.stream().collect(Collectors.groupingBy(LeadOrderVO::getSymbol));

		List<Map.Entry<String, List<LeadOrderVO>>> groupedEntries = new ArrayList<>(leadOrderMap.entrySet());
		groupedEntries.sort(Map.Entry.<String, List<LeadOrderVO>>comparingByValue(Comparator.comparingInt(List::size)).reversed());
		List<Map.Entry<String, List<LeadOrderVO>>> topThreeEntries = groupedEntries.subList(0, Math.min(3, groupedEntries.size()));

		// 计算前三组的总元素数量
		int topThreeTotalSize = topThreeEntries.stream()
			.mapToInt(entry -> entry.getValue().size())
			.sum();
		List<SymbolStatisticsVO> vos = new ArrayList<>();
		topThreeEntries.forEach(entry -> {
			SymbolStatisticsVO vo = new SymbolStatisticsVO();
			vo.setSymbol(entry.getKey());
			vo.setTradeCount(entry.getValue().size());
			vo.setRate(new BigDecimal(entry.getValue().size()).multiply(new BigDecimal(topThreeTotalSize)).divide(new BigDecimal(100)));
			vo.setProfit(CollectionUtils.isEmpty(entry.getValue()) ? BigDecimal.ZERO : entry.getValue().stream().map(LeadOrderVO::getProfit).reduce(BigDecimal.ZERO, BigDecimal::add));
			vos.add(vo);
		});
		return vos;
	}

	@Override
	public List<LeadManagementVO> listLeadManagement(IPage page, Long clientId) {
		QueryWrapper<LeadEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("client_id", clientId);
		IPage<LeadEntity> leadEntities = leadService.page(page, queryWrapper);
		if (CollectionUtils.isEmpty(leadEntities.getRecords())) {
			return Collections.emptyList();
		}
		Set<Long> ids = leadEntities.getRecords().stream().map(LeadEntity::getAccountGroupId).collect(Collectors.toSet());
		List<AccountGroupEntity> accountGroupEntities = otherMapper.listAccountGroupByIds(ids);
		Map<Long, AccountGroupEntity> accountGroupEntityMap = accountGroupEntities.stream().collect(Collectors.toMap(AccountGroupEntity::getId, entity -> entity));

		List<LeadManagementVO> leadManagements = new ArrayList<>();
		for (LeadEntity leadEntity : leadEntities.getRecords()) {
			LeadManagementVO vo = new LeadManagementVO();
			vo.setLeadId(leadEntity.getId());
			vo.setTradeAccountId(leadEntity.getTradeAccountId());
			vo.setProjectName(leadEntity.getProjectName());
			vo.setImageUrl(leadEntity.getImageUrl());
			TradeAccountVO tradeAccount = leadService.getTradeAccount(leadEntity.getTradeAccountId(), leadEntity.getClientId(), leadEntity.getAccountGroupId());
			vo.setGroupName(tradeAccount.getGroupName());

			vo.setShareProfitTotal(getShareProfitTotal(leadEntity.getId()));
			vo.setShareProfitToday(getShareProfitToday(leadEntity.getId()));
			vo.setFollowerNumber(getFollowerNumber(leadEntity.getId()));
			vo.setCreateDayTotal(DateUtils.calculateDaysBetween(leadEntity.getCreateTime(), LocalDateTime.now()));
			vo.setAssetScaleTotal(getAssetScaleTotal(leadEntity.getId()));
			vo.setProfitSharingRatio(leadEntity.getProfitSharingRatio());
			BigDecimal money = leadService.getAccountMoney(leadEntity.getTradeAccountId(), leadEntity.getClientId(), leadEntity.getAccountGroupId());
			vo.setRemainingGuaranteedAmount(money);
			vo.setEnabledFlag(leadEntity.getEnabledFlag());
			vo.setOpenFlag(leadEntity.getOpenFlag());
			AccountGroupEntity accountGroupEntity = accountGroupEntityMap.get(leadEntity.getAccountGroupId());
			vo.setGroupCode(accountGroupEntity.getGroupCode());
			leadManagements.add(vo);
		}
		return leadManagements;
	}

	@Override
	public List<FollowerManagementVO> listFollowerManagement(IPage page, Long clientId) {
		QueryWrapper<FollowerEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("client_id", clientId);
		IPage<FollowerEntity> followerEntities = followerService.page(page, queryWrapper);
		if (CollectionUtils.isEmpty(followerEntities.getRecords())) {
			return Collections.emptyList();
		}
		List<FollowerManagementVO> followerManagements = new ArrayList<>();
		for (FollowerEntity followerEntity : followerEntities.getRecords()) {

			LeadEntity leadEntity = leadService.getById(followerEntity.getLeadId());
			TradeAccountVO tradeAccountVO = leadService.getTradeAccount(followerEntity.getTradeAccountId(), followerEntity.getClientId(), followerEntity.getAccountGroupId());
			FollowerManagementVO vo = new FollowerManagementVO();
			vo.setFollowerId(followerEntity.getId());
			vo.setProjectName(leadEntity.getProjectName());
			vo.setImageUrl(leadEntity.getImageUrl());
			vo.setGroupName(tradeAccountVO.getGroupName());
			vo.setAccountMoney(tradeAccountVO.getMoney());
			vo.setTradeAccountId(followerEntity.getTradeAccountId());
			QueryWrapper<FollowerOrdersEntity> followerOrdersEntityQueryWrapper = new QueryWrapper<>();
			followerOrdersEntityQueryWrapper.eq("lead_id", leadEntity.getId());
			followerOrdersEntityQueryWrapper.eq("follower_id", followerEntity.getId());
			followerOrdersEntityQueryWrapper.eq("in_out", TradeType.IN.getCode());

			List<FollowerOrdersEntity> followerOrdersEntities = followerOrdersService.list(followerOrdersEntityQueryWrapper);
			vo.setTradeAmountTotal(followerOrdersEntities.stream().map(FollowerOrdersEntity::getOrderMargin).reduce(BigDecimal.ZERO, BigDecimal::add));


			QueryWrapper<FollowerOrdersEntity> followerOrdersEntityQueryWrapper2 = new QueryWrapper<>();
			followerOrdersEntityQueryWrapper2.eq("lead_id", leadEntity.getId());
			followerOrdersEntityQueryWrapper2.eq("follower_id", followerEntity.getId());
			followerOrdersEntityQueryWrapper2.eq("in_out", TradeType.OUT.getCode());
			List<FollowerOrdersEntity> followerOrderEntities = followerOrdersService.list(followerOrdersEntityQueryWrapper2);
			vo.setProfitTotal(followerOrderEntities.stream().map(FollowerOrdersEntity::getProfit).reduce(BigDecimal.ZERO, BigDecimal::add));
			BigDecimal profitSharingAmountTotal = followerOrderEntities.stream().map(FollowerOrdersEntity::getProfitSharingAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
			vo.setNetProfitLoss(vo.getProfitTotal().subtract(profitSharingAmountTotal));
			followerManagements.add(vo);
		}
		return followerManagements;
	}


	@Override
	public FollowerManagementDetailVO getFollowerManagement(Long followerAccountId, Long clientId, Long accountGroupId) {
		FollowerManagementDetailVO vo = new FollowerManagementDetailVO();
		QueryWrapper<FollowerOrdersEntity> followerOrdersEntityQueryWrapper = new QueryWrapper<>();
		followerOrdersEntityQueryWrapper.eq("trade_account_id", followerAccountId);
		followerOrdersEntityQueryWrapper.eq("in_out", TradeType.IN.getCode());
		List<FollowerOrdersEntity> followerOrdersEntities = followerOrdersService.list(followerOrdersEntityQueryWrapper);
		vo.setTradeAmountTotal(followerOrdersEntities.stream().map(FollowerOrdersEntity::getOrderMargin).reduce(BigDecimal.ZERO, BigDecimal::add));
		TradeAccountVO tradeAccountVO = leadService.getTradeAccount(followerAccountId, clientId, accountGroupId);
		vo.setAccountMoney(tradeAccountVO.getMoney());

		List<FollowerOrdersEntity> ordersEntities = followerOrdersService.listProfitByFollowerAccountId(followerAccountId);
		BigDecimal profitTotal = ordersEntities.stream().map(FollowerOrdersEntity::getProfit).reduce(BigDecimal.ZERO, BigDecimal::add);
		vo.setProfitTotal(profitTotal);

		BigDecimal profitSharing = ordersEntities.stream().map(FollowerOrdersEntity::getProfit).reduce(BigDecimal.ZERO, BigDecimal::add);
		vo.setNetProfitLoss(profitTotal.subtract(profitSharing));

		vo.setTradeAccountId(followerAccountId);
		return vo;
	}

	@Override
	public List<FollowerEndVO> listEnd(Long tradeAccountId, Long clientId, Long accountGroupId) {
		List<FollowerEntity> followerEntities = followerService.list(new QueryWrapper<FollowerEntity>()
			.eq("client_id", clientId).eq("status", FollowerStatusEnum.COMPLETED.getValue())
			.eq(tradeAccountId != null, "trade_account_id", tradeAccountId).eq(accountGroupId != null, "account_group_id", accountGroupId));
		List<FollowerEndVO> followerEnds = new ArrayList<>();
		for (FollowerEntity followerEntity : followerEntities) {
			FollowerEndVO vo = new FollowerEndVO();
			vo.setFollowerId(followerEntity.getId());

			LeadEntity leadEntity = leadService.getById(followerEntity.getLeadId());
			vo.setProjectName(leadEntity.getProjectName());
			vo.setImageUrl(leadEntity.getImageUrl());

			BigDecimal profitTotal = followerOrdersService.getProfitByFollowerIdByLeadId(followerEntity.getId(), followerEntity.getLeadId());
			vo.setProfitLoss(profitTotal);
			BigDecimal profitSharingTotal = followerOrdersService.getProfitSharingTotal(followerEntity.getId(), followerEntity.getLeadId());
			vo.setNetProfitAndLoss(profitTotal.subtract(profitSharingTotal));

			BigDecimal orderMarginTotal = followerOrdersService.getOrderMarginTotal(followerEntity.getId(), followerEntity.getLeadId());
			vo.setFollowAmount(orderMarginTotal);

			vo.setProfitSharingAmount(profitSharingTotal);

			vo.setFollowerStartTime(followerEntity.getStartTime());
			vo.setFollowerEndTime(followerEntity.getEndTime());
			vo.setLeadId(followerEntity.getLeadId());
			vo.setTradeAccountId(followerEntity.getTradeAccountId());
			vo.setFollowerDays(DateUtils.calculateDaysBetween(followerEntity.getStartTime(), followerEntity.getEndTime()));
			followerEnds.add(vo);
		}
		return followerEnds;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void bagOrderHandler(OrdersEntity ordersEntity) {
		log.info("记录持仓订单->{}", ordersEntity.toString());
		FollowerOrdersEntity followerOrdersEntity = followerOrdersService.getOne(new QueryWrapper<FollowerOrdersEntity>().eq("trade_orders_id", ordersEntity.getId()));
		if (followerOrdersEntity != null) {
			FollowerOrdersEntity updateFollowerOrder = FollowerOrdersEntity.editBagOrder(ordersEntity);
			updateFollowerOrder.setId(followerOrdersEntity.getId());
			followerOrdersService.updateById(updateFollowerOrder);
			return;
		}

		LeadEntity leadEntity = leadService.getByTradeAccountId(ordersEntity.getTradeAccountId());
		boolean isLead = leadEntity != null && LeadAuditStatusEnum.APPROVED.eq(leadEntity.getAuditStatus()) && isTrue(leadEntity.getOpenFlag());
		if (!isLead) {
			log.warn("订单没有带单人{}", ordersEntity.toString());
			return;
		}
		log.info("带单人->{}", leadEntity.toString());
		//确认是否已记录下的单
		LeadOrdersEntity leadOrdersEntity = leadOrdersService.getOne(new QueryWrapper<LeadOrdersEntity>()
			.eq("lead_id", leadEntity.getId()).eq("trade_orders_id", ordersEntity.getId()));
		if (leadOrdersEntity != null) {
			log.warn("已记录带单{}", leadOrdersEntity.toString());
			return;
		}
		leadOrdersEntity = LeadOrdersEntity.initBagOrder(leadEntity.getId(), ordersEntity);
		//创建带单人下的单
		leadOrdersService.save(leadOrdersEntity);

		//查询有哪些跟单人
		List<FollowerEntity> followerEntities = followerService.list(new QueryWrapper<FollowerEntity>().eq("lead_id", leadEntity.getId()).eq("status", FollowerStatusEnum.IN_PROGRESS.getValue()));
		if (CollectionUtils.isEmpty(followerEntities)) {
			log.warn("带单人->{},无跟单人->{}", leadEntity.toString(), ordersEntity.toString());
			return;
		}
		int success = 0;
		for (FollowerEntity followerEntity : followerEntities) {
			log.info("带单人->{},跟单人信息->{}", leadEntity.toString(), followerEntity.toString());
			Long tradeOrderId = null;
			if (FollowerTypeEnum.FIXED_AMOUNT.eq(followerEntity.getType())) {
				//创建跟单
				OrdersEntity orders = createFollowerOrder(ordersEntity, followerEntity, followerEntity.getGuaranteedAmount());
				if (orders != null) {
					tradeOrderId = orders.getId();
				}
			} else {

				SymbolConfEntity symbolConfEntity = new Gson().fromJson(ordersEntity.getConf(), SymbolConfEntity.class);

				//交易手数
				BigDecimal orderVolume = ordersEntity.getOrderVolume().divide(followerEntity.getGuaranteedAmountRatio().divide(new BigDecimal(100)), symbolConfEntity.getMinTrade().scale(), RoundingMode.DOWN);
				if (orderVolume.compareTo(symbolConfEntity.getMinTrade()) < 0) {
					log.info("跟单失败，原有跟单人手数小于最小交易手数，orderVolume：{}，MinTrade：{}", orderVolume, symbolConfEntity.getMinTrade());
					continue;
				}
				if (orderVolume.compareTo(symbolConfEntity.getMaxTrade()) > 0) {
					log.info("跟单失败，原有跟单人手数大于最大交易手数，orderVolume：{}，MinTrade：{}", orderVolume, symbolConfEntity.getMaxTrade());
					continue;
				}

				//创建跟单
				OrdersEntity orders = createFollowerOrderVolume(ordersEntity, followerEntity, orderVolume);
				if (orders != null) {
					tradeOrderId = orders.getId();
				}
			}
			if (tradeOrderId != null) {
				followerOrdersService.save(FollowerOrdersEntity.initBagOrder(leadOrdersEntity, followerEntity, tradeOrderId));
				success++;
			}
		}
		log.info("带单成功->{}，带单人数->{},带单成功人数->{},失败人数->{}", leadEntity.toString(), followerEntities.size(), success, followerEntities.size() - success);
	}


	private OrdersEntity createFollowerOrder(OrdersEntity ordersEntity, FollowerEntity followerEntity, BigDecimal guaranteedAmount) {
		OrderMarginCreateVO vo = new OrderMarginCreateVO();
		vo.setTradeAccountId(followerEntity.getTradeAccountId());
		vo.setSymbol(ordersEntity.getSymbol());
		vo.setBuySell(ordersEntity.getBuySell());
		vo.setType(ordersEntity.getType());
		vo.setMarginType(ordersEntity.getMarginType());
		vo.setBaseMargin(guaranteedAmount);
		vo.setTakeProfit(ordersEntity.getTakeProfit());
		vo.setStopLoss(ordersEntity.getStopLoss());
		vo.setCreateReason(OrderCreateReason.FOLLOW_ORDER);
		vo.setLeverageMultiple(ordersEntity.getLeverageMultiple());
		R<OrdersEntity> result = tradeClient.marginCreateOrder(vo);
		log.error(result.toString());
		return result.getData();
	}

	private OrdersEntity createFollowerOrderVolume(OrdersEntity ordersEntity, FollowerEntity followerEntity, BigDecimal orderVolume) {
		OrderCreateVO vo = new OrderCreateVO();
		vo.setTradeAccountId(followerEntity.getTradeAccountId());
		vo.setSymbol(ordersEntity.getSymbol());
		vo.setBuySell(ordersEntity.getBuySell());
		vo.setType(ordersEntity.getType());
		vo.setMarginType(ordersEntity.getMarginType());
		vo.setOrderVolume(orderVolume);
		vo.setTakeProfit(ordersEntity.getTakeProfit());
		vo.setStopLoss(ordersEntity.getStopLoss());
		vo.setCreateReason(OrderCreateReason.FOLLOW_ORDER);
		R<OrdersEntity> result = tradeClient.createOrder(vo);
		log.error(result.toString());
		return result.getData();
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void outOrderHandler(OrdersEntity ordersEntity) {
		LeadOrdersEntity inLeadOrdersEntity = leadOrdersService.getOne(new QueryWrapper<LeadOrdersEntity>().eq("bag_order_id", ordersEntity.getBagOrderIds()).eq("in_out", TradeType.IN.getCode()));
		if (inLeadOrdersEntity != null) {
			leadOut(inLeadOrdersEntity, ordersEntity);
		} else {
			FollowerOrdersEntity inFollowerOrdersEntity = followerOrdersService.getOne(new QueryWrapper<FollowerOrdersEntity>().eq("bag_order_id", ordersEntity.getBagOrderIds()).eq("in_out", TradeType.IN.getCode()));
			if (inFollowerOrdersEntity != null) {
				followerOut(inFollowerOrdersEntity, ordersEntity);
			}
		}
	}

	private void followerOut(FollowerOrdersEntity inFollowerOrder, OrdersEntity ordersEntity) {
		FollowerOrdersEntity followerOrder = followerOrdersService.getOne(new QueryWrapper<FollowerOrdersEntity>().eq("follower_id", inFollowerOrder.getFollowerId()).eq("trade_orders_id", ordersEntity.getId()));
		if (followerOrder != null && followerOrder.getProfitSharingAmount() != null) {
			log.warn("已记录平仓{}", followerOrder);
			return;
		}

		FollowerEntity followerEntity = followerService.getById(inFollowerOrder.getFollowerId());

		LeadEntity leadEntity = leadService.getById(inFollowerOrder.getLeadId());

		boolean isProfit = ordersEntity.getProfit().compareTo(new BigDecimal(0)) > 0;

		BigDecimal profitSharingSumAmount = isProfit ? ordersEntity.getProfit().divide(leadEntity.getProfitSharingRatio()) : new BigDecimal(0);
		FollowerOrdersEntity followerOrdersEntity = null;
		if (followerOrder != null) {
			followerOrdersEntity = FollowerOrdersEntity.editOutOrder(profitSharingSumAmount);
			followerOrdersEntity.setId(followerOrder.getId());
			followerOrdersService.updateById(followerOrdersEntity);
		} else {

			followerOrdersEntity = FollowerOrdersEntity.initOutOrder(ordersEntity, followerEntity);
			followerOrdersEntity.setProfitSharingAmount(profitSharingSumAmount);
			followerOrdersEntity.setProfitSharingTime(LocalDateTime.now());
			followerOrdersService.save(followerOrdersEntity);
		}

		if (profitSharingSumAmount.compareTo(new BigDecimal(0)) > 0) {
			ProfitSharingRecordEntity profitSharingRecordEntity = ProfitSharingRecordEntity.init(followerOrdersService.getById(followerOrdersEntity.getId()), null);
			profitSharingRecordService.save(profitSharingRecordEntity);
			SocialProfitVO followProfitVO = new SocialProfitVO();
			followProfitVO.setFollowAccountId(followerOrdersEntity.getTradeAccountId());
			followProfitVO.setLeadAccountId(leadEntity.getTradeAccountId());
			followProfitVO.setProfitMoney(profitSharingRecordEntity.getProfitSharingAmount());
			accountClient.followProfit(followProfitVO);
		}

		BigDecimal profitTotal = followerOrdersService.getProfitByLeadIdAndFollowerId(followerEntity.getLeadId(), followerEntity.getId(), followerEntity.getStartTime(), LocalDateTime.now());

		JSONObject followAccountJson = new JSONObject();
		followAccountJson.put("profit", profitTotal);
		followAccountJson.put("stopLoss", followerEntity.getStopLossRatio());
		followAccountJson.put("takeProfit", followerEntity.getProfitRatio());
		bladeRedis.getHashOps().put(RedisKey.FOLLOW_ACCOUNT_INFO, followerEntity.getTradeAccountId(), JSON.toJSONString(followAccountJson));
	}


	private void leadOut(LeadOrdersEntity inLeadOrdersEntity, OrdersEntity ordersEntity) {
		LeadEntity leadEntity = leadService.getById(inLeadOrdersEntity.getLeadId());
		boolean isLead = leadEntity != null && LeadAuditStatusEnum.APPROVED.eq(leadEntity.getAuditStatus()) && isTrue(leadEntity.getOpenFlag());
		if (!isLead) {
			log.warn("订单没有带单人{}", inLeadOrdersEntity);
			return;
		}
		//确认是否已记录下的单
		LeadOrdersEntity order = leadOrdersService.getOne(new QueryWrapper<LeadOrdersEntity>().eq("lead_id", leadEntity.getId()).eq("trade_orders_id", ordersEntity.getId()));
		if (order != null) {
			log.warn("已记录带单平仓{}", inLeadOrdersEntity);
			return;
		}
		//创建带单人的平仓
		leadOrdersService.save(LeadOrdersEntity.initOutOrder(leadEntity, ordersEntity));
		//查询有哪些跟单人
		List<FollowerOrdersEntity> followerOrdersEntities = followerOrdersService.list(new QueryWrapper<FollowerOrdersEntity>().eq("lead_id", leadEntity.getId()).eq("lead_order_id", inLeadOrdersEntity.getId()));
		if (CollectionUtils.isEmpty(followerOrdersEntities)) {
			log.warn("无跟单{}", ordersEntity);
			return;
		}
		for (FollowerOrdersEntity followerOrdersEntity : followerOrdersEntities) {
			FollowerEntity followerEntity = followerService.getById(followerOrdersEntity.getFollowerId());
			Long tradeOrderId = null;
			if (FollowerTypeEnum.FIXED_AMOUNT.eq(followerEntity.getType())) {
				//创建跟单
				OrdersEntity orders = createFollowerOrder(ordersEntity, followerEntity, followerEntity.getGuaranteedAmount());
				if (orders != null) {
					tradeOrderId = orders.getId();
				}
			} else {

				SymbolConfEntity symbolConfEntity = new Gson().fromJson(ordersEntity.getConf(), SymbolConfEntity.class);
				//交易手数
				BigDecimal orderVolume = ordersEntity.getOrderVolume().divide(followerEntity.getGuaranteedAmountRatio().divide(new BigDecimal(100)), symbolConfEntity.getMinTrade().scale(), RoundingMode.DOWN);
				if (orderVolume.compareTo(symbolConfEntity.getMinTrade()) < 0) {
					log.info("平仓跟单失败，原有跟单人手数小于最小交易手数，orderVolume：{}，MinTrade：{}", orderVolume, symbolConfEntity.getMinTrade());
					continue;
				}
				if (orderVolume.compareTo(symbolConfEntity.getMaxTrade()) > 0) {
					log.info("平仓跟单失败，原有跟单人手数大于最大交易手数，orderVolume：{}，MinTrade：{}", orderVolume, symbolConfEntity.getMaxTrade());
					continue;
				}


				//创建跟单
				OrdersEntity orders = createFollowerOrderVolume(ordersEntity, followerEntity, orderVolume);
				if (orders != null) {
					tradeOrderId = orders.getId();
				}
			}
			followerOrdersService.save(FollowerOrdersEntity.initOutOrder(ordersEntity, followerOrdersEntity, tradeOrderId));
		}

	}


	@Override
	public List<ProfitSharingVO> listProfitSharing(IPage page, Long leadId) {
		IPage<FollowerOrdersEntity> followerOrdersEntities = followerOrdersService.page(page, new QueryWrapper<FollowerOrdersEntity>().eq("lead_id", leadId).eq("in_out", TradeType.OUT.getCode()));

		Map<LocalDate, List<FollowerOrdersEntity>> groupedByProperty = followerOrdersEntities.getRecords().stream().collect(Collectors.groupingBy(FollowerOrdersEntity::getProfitSharingDate));
		List<ProfitSharingVO> profitSharingList = new ArrayList<>();
		for (Map.Entry<LocalDate, List<FollowerOrdersEntity>> entry : groupedByProperty.entrySet()) {
			ProfitSharingVO vo = new ProfitSharingVO();
			vo.setDate(entry.getKey());
			Integer followerNumber = entry.getValue().stream().collect((Collectors.groupingBy(FollowerOrdersEntity::getFollowerId))).size();
			vo.setFollowerNumber(followerNumber);
			vo.setProfitSharingAmountTotal(entry.getValue().stream().map(FollowerOrdersEntity::getProfitSharingAmount).reduce(BigDecimal.ZERO, BigDecimal::add));
			if (vo.getProfitSharingAmountTotal().compareTo(new BigDecimal(0)) > 0) {
				profitSharingList.add(vo);
			}
		}
		return profitSharingList;
	}

	@Override
	public List<ProfitSharingDetailVO> listProfitSharingDetail(IPage page, Long leadId, LocalDate date) {
		return followerOrdersService.listProfitSharingDetail(page, leadId, LocalDateTime.of(date, LocalTime.MIN), LocalDateTime.of(date, LocalTime.MAX));
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void closeLeadOrder(Long leadId) {
		leadService.close(leadId);
		List<FollowerEntity> followerEntities = followerService.list(new QueryWrapper<FollowerEntity>().eq("lead_id", leadId).eq("status", FollowerStatusEnum.IN_PROGRESS.getValue()));
		for (FollowerEntity followerEntity : followerEntities) {
			UpdateWrapper updateWrapper = new UpdateWrapper();
			updateWrapper.set("status", FollowerStatusEnum.COMPLETED.getValue());
			updateWrapper.set("update_time", LocalDateTime.now());
			updateWrapper.set("end_time", LocalDateTime.now());
			updateWrapper.eq("id", followerEntity.getId());
			followerService.update(updateWrapper);
			accountClient.closeFollow(followerEntity.getTradeAccountId());
			followerRecordService.save(FollowerRecordEntity.init(followerService.getById(followerEntity.getId()), null));
		}
	}

	@Override
	public List<LeadPlazaVO> getLeadPlaza(IPage page, Long tradeAccountId, LocalDate startTime, LocalDate endTime, String groupName) {
		QueryWrapper<LeadEntity> queryWrapper = new QueryWrapper();
		queryWrapper.eq("open_flag", TRUE.getValue());
		queryWrapper.eq("audit_status", LeadAuditStatusEnum.APPROVED.getValue());
		queryWrapper.eq("enabled_flag", FALSE.getValue());
		queryWrapper.like(StringUtils.isNotBlank(groupName), "account_group_name", groupName);
		IPage<LeadEntity> leadEntities = leadService.page(page, queryWrapper);
		if (CollectionUtils.isEmpty(leadEntities.getRecords())) {
			return Collections.emptyList();
		}

		List<FollowerEntity> followerEntities = followerService.list(new QueryWrapper<FollowerEntity>().eq("trade_account_id", tradeAccountId)
			.eq("status", "10"));


		Set<Long> ids = leadEntities.getRecords().stream().map(LeadEntity::getAccountGroupId).collect(Collectors.toSet());


		List<AccountGroupEntity> accountGroupEntities = otherMapper.listAccountGroupByIds(ids);
		Map<Long, AccountGroupEntity> accountGroupEntityMap = accountGroupEntities.stream().collect(Collectors.toMap(AccountGroupEntity::getId, entity -> entity));

		Map<Long, FollowerEntity> followerEntityMap = followerEntities.stream()
			.collect(Collectors.toMap(FollowerEntity::getLeadId, entity -> entity));


		List<LeadPlazaVO> leadPlazas = new ArrayList<>();
		for (LeadEntity leadEntity : leadEntities.getRecords()) {
			LeadPlazaVO vo = new LeadPlazaVO();
			BigDecimal startEarning = new BigDecimal(0);
			TradeAccountEarningEntity start = tradeAccountEarningService.getOne(new QueryWrapper<TradeAccountEarningEntity>()
				.eq("trade_account_id", leadEntity.getTradeAccountId()).eq("date", startTime != null ? startTime : LocalDate.now()));
			if (start != null) {
				startEarning = start.getEarningRate();
			}
			TradeAccountEarningEntity end = tradeAccountEarningService.getOne(new QueryWrapper<TradeAccountEarningEntity>()
				.eq("trade_account_id", leadEntity.getTradeAccountId()).eq("date", endTime != null ? endTime : LocalDate.now()));
			BigDecimal endEarning = new BigDecimal(0);
			if (end != null) {
				endEarning = end.getEarningRate();
			}
			vo.setLeadId(leadEntity.getId());
			vo.setSortEarningRate(endEarning.subtract(startEarning));
			vo.setSelfFlag(leadService.isLead(leadEntity.getId(), tradeAccountId) ? TRUE.getValue() : FALSE.getValue());
			vo.setLeadName(leadEntity.getProjectName());
			vo.setImageUrl(leadEntity.getImageUrl());
			Integer followerNumber = Math.toIntExact(followerService.getInProgressFollowerNumber(leadEntity.getId()));
			vo.setFollowerNumber(followerNumber);
			vo.setMaxSupportCount(leadEntity.getMaxSupportCount());
			TradeAccountVO account = leadService.getTradeAccount(leadEntity.getTradeAccountId(), leadEntity.getClientId(), leadEntity.getAccountGroupId());
			vo.setAccountGroupName(account.getGroupName());

			vo.setLeadProfit(getProfit(leadEntity.getId(), LocalDateTime.of(startTime, LocalTime.MIN), LocalDateTime.of(endTime, LocalTime.MAX)));
			vo.setTradeTotal(leadOrdersService.tradeCount(leadEntity.getId()));
			vo.setFollowerTotal(followerService.getFollowerTotal(leadEntity.getId()));
			vo.setProfitTotal(getProfit(leadEntity.getId(), null, null));
			vo.setWinRate(getWinRate(leadEntity.getId(), LocalDateTime.of(startTime, LocalTime.MIN), LocalDateTime.of(endTime, LocalTime.MAX)));
			vo.setTradeAccountId(leadEntity.getTradeAccountId());
			vo.setTags(leadEntity.getTags());

			if (leadEntity.getMaxSupportCount() != null && leadEntity.getMaxSupportCount() <= followerNumber) {
				vo.setStatus(LeadStatusEnum.FULL.getValue());
			} else {
				vo.setStatus(LeadStatusEnum.AVAILABLE.getValue());
			}
			if (followerEntityMap.get(leadEntity.getId()) != null) {
				vo.setStatus(LeadStatusEnum.FOLLOWED.getValue());
				vo.setFollowerId(followerEntityMap.get(leadEntity.getId()).getId());
			}

			List<EarningRateVO> earningRates = tradeAccountEarningService.list(leadEntity.getTradeAccountId(), LocalDateTime.of(startTime, LocalTime.MIN), LocalDateTime.of(endTime, LocalTime.MAX));
			vo.setEarningRates(earningRates);
			vo.setEarningRate(CollectionUtils.isEmpty(earningRates) ? new BigDecimal(0) : earningRates.stream().reduce((second, first) -> second).get().getEarningRate());

			AccountGroupEntity accountGroupEntity = accountGroupEntityMap.get(leadEntity.getAccountGroupId());

			vo.setGroupCode(accountGroupEntity.getGroupCode());

			leadPlazas.add(vo);
		}
		return leadPlazas;

	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void earningRateTask() {
		List<LeadEntity> leadEntities = leadService.list();
		for (LeadEntity leadEntity : leadEntities) {
			QueryWrapper<TradeAccountEarningEntity> query = new QueryWrapper();
			query.eq("trade_account_id", leadEntity.getTradeAccountId());
			query.eq("date", LocalDate.now());
			TradeAccountEarningEntity earningEntity = tradeAccountEarningService.getOne(query);
			if (earningEntity != null) {
				continue;
			}
			BigDecimal money = leadService.getAccountMoney(leadEntity.getTradeAccountId(), leadEntity.getClientId(), leadEntity.getAccountGroupId());
			QueryWrapper<TradeAccountEarningEntity> queryWrapper = new QueryWrapper();
			queryWrapper.eq("trade_account_id", leadEntity.getTradeAccountId());
			queryWrapper.eq("date", LocalDate.now().minusDays(1));
			TradeAccountEarningEntity tradeAccountEarningEntity = tradeAccountEarningService.getOne(queryWrapper);
			BigDecimal netValue = new BigDecimal(1);
			BigDecimal earningRate = new BigDecimal(0);
			if (tradeAccountEarningEntity != null) {
				//出金，暂时为0
				BigDecimal withdrawal = new BigDecimal(0);
				//入金，暂时为0
				BigDecimal deposit = new BigDecimal(0);
				money = money.subtract(withdrawal).add(deposit);
				BigDecimal shareProfitTotal = followerOrdersService.getProfitSharing(leadEntity.getId(), LocalDateTime.MIN, LocalDateTime.MAX);
				money = money.subtract(shareProfitTotal);
				netValue = money.divide(tradeAccountEarningEntity.getMoney(), 2, RoundingMode.HALF_DOWN).multiply(tradeAccountEarningEntity.getNetValue());
				earningRate = (netValue.subtract(new BigDecimal(1))).divide(new BigDecimal(1));
			}
			tradeAccountEarningEntity = new TradeAccountEarningEntity();
			tradeAccountEarningEntity.setMoney(money);
			tradeAccountEarningEntity.setTradeAccountId(leadEntity.getTradeAccountId());
			tradeAccountEarningEntity.setDate(LocalDate.now());
			tradeAccountEarningEntity.setEarningRate(earningRate);
			tradeAccountEarningEntity.setNetValue(netValue);
			tradeAccountEarningEntity.setCreateTime(LocalDateTime.now());
			tradeAccountEarningService.save(tradeAccountEarningEntity);
		}
	}

	@Override
	public List<FollowerInProgressBagVO> listInProgressBag(IPage page, Long tradeAccountId, Long clientId, Long accountGroupId) {
		IPage<FollowerEntity> followerEntities = followerService.page(page, new QueryWrapper<FollowerEntity>()
			.eq("client_id", clientId).eq("status", FollowerStatusEnum.IN_PROGRESS.getValue())
			.eq(tradeAccountId != null, "trade_account_id", tradeAccountId).eq(accountGroupId != null, "account_group_id", accountGroupId));
		List<FollowerInProgressBagVO> followerInProgressBags = new ArrayList<>();
		for (FollowerEntity followerEntity : followerEntities.getRecords()) {
			FollowerInProgressBagVO vo = new FollowerInProgressBagVO();
			vo.setFollowerId(followerEntity.getId());

			LeadEntity leadEntity = leadService.getById(followerEntity.getLeadId());


			vo.setProjectName(leadEntity.getProjectName());
			vo.setImageUrl(leadEntity.getImageUrl());
			vo.setGroupName(leadEntity.getAccountGroupName());
			BigDecimal profitTotal = followerOrdersService.getProfitByFollowerIdByLeadId(followerEntity.getId(), followerEntity.getLeadId());
			vo.setProfitLoss(profitTotal);
			BigDecimal profitSharingTotal = followerOrdersService.getProfitSharingTotal(followerEntity.getId(), followerEntity.getLeadId());
			vo.setNetProfitAndLoss(profitTotal.subtract(profitSharingTotal));

			BigDecimal orderMarginTotal = followerOrdersService.getOrderMarginTotal(followerEntity.getId(), followerEntity.getLeadId());
			vo.setFollowAmount(orderMarginTotal);

			vo.setProfitSharingAmount(profitSharingTotal);

			vo.setTradeAccountId(followerEntity.getTradeAccountId());
			vo.setLeadId(followerEntity.getLeadId());

			//todo 未实现盈亏待确认

			followerInProgressBags.add(vo);
		}
		return followerInProgressBags;
	}

	/**
	 * 获取累计盈亏
	 *
	 * @param leadId
	 * @param startDatetime
	 * @param endDatetime
	 * @return
	 */
	private BigDecimal getProfit(Long leadId, LocalDateTime startDatetime, LocalDateTime endDatetime) {
		List<LeadOrdersEntity> ordersEntities = leadOrdersService.listProfit(leadId, startDatetime, endDatetime);
		return ordersEntities.stream().map(LeadOrdersEntity::getProfit).reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	/**
	 * 带单人胜率
	 *
	 * @param leadId        带单人Id
	 * @param startDatetime
	 * @param endDatetime
	 * @return
	 */
	private BigDecimal getWinRate(Long leadId, LocalDateTime startDatetime, LocalDateTime endDatetime) {
		List<LeadOrdersEntity> ordersEntities = leadOrdersService.listProfit(leadId, startDatetime, endDatetime);
		Integer bagCount = ordersEntities.size();
		Long successProfitCount = ordersEntities.stream().filter(o -> o.getProfit().compareTo(BigDecimal.ZERO) > 0).count();
		if (new BigDecimal(bagCount).equals(BigDecimal.ZERO) || new BigDecimal(successProfitCount).equals(BigDecimal.ZERO)) {
			return BigDecimal.ZERO;
		}
		return BigDecimal.valueOf(successProfitCount).divide(BigDecimal.valueOf(bagCount), 2, BigDecimal.ROUND_HALF_UP).multiply(BigDecimal.valueOf(100));

	}


	/**
	 * 带单人分润总和
	 *
	 * @param leadId 带单人Id
	 * @return
	 */
	private BigDecimal getShareProfitTotal(Long leadId) {
		return followerOrdersService.getProfitSharing(leadId, null, null);
	}

	/**
	 * 今日带单人分润总和
	 *
	 * @param leadId 带单人Id
	 * @return
	 */
	public BigDecimal getShareProfitToday(Long leadId) {
		return followerOrdersService.getProfitSharing(leadId, LocalDateTime.of(LocalDate.now(), LocalTime.MIN), LocalDateTime.of(LocalDate.now(), LocalTime.MAX));
	}

	/**
	 * 昨日带单人分润总和
	 *
	 * @param leadId 带单人Id
	 * @return
	 */
	public BigDecimal getShareProfitYesterday(Long leadId) {
		return followerOrdersService.getProfitSharing(leadId, LocalDateTime.of(LocalDate.now().minusDays(1), LocalTime.MIN), LocalDateTime.of(LocalDate.now().minusDays(1), LocalTime.MAX));
	}

	/**
	 * 在线跟单人数
	 *
	 * @param leadId 带单人Id
	 * @return
	 */
	private Long getFollowerNumber(Long leadId) {
		return followerService.getInProgressFollowerNumber(leadId);
	}

	/**
	 * 带单人当前资产管理规模
	 *
	 * @param leadId 带单人Id
	 * @return
	 */
	private BigDecimal getAssetScaleTotal(Long leadId) {
		return followerService.getAssetScaleTotal(leadId);
	}

	/**
	 * 带单人总盈亏
	 *
	 * @param leadId
	 * @return
	 */
	private BigDecimal getProfitTotal(Long leadId) {
		List<LeadOrdersEntity> listProfit = leadOrdersService.listProfit(leadId, null, null);
		return listProfit.stream().map(LeadOrdersEntity::getProfit).reduce(BigDecimal.ZERO, BigDecimal::add);
	}


}
