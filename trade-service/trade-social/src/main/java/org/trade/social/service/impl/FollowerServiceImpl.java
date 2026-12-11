/*
 *      Copyright (c) 2018-2028, Chill Zhuang All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the dreamlu.net developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: Chill 庄骞 (smallchill@163.com)
 */
package org.trade.social.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.trade.core.entity.BagOrderEntity;
import org.trade.core.enums.OrderCreateReason;
import org.trade.core.enums.OrderMode;
import org.trade.core.enums.OrderType;
import org.trade.core.enums.TradeDirection;
import org.trade.core.feign.IAccountClient;
import org.trade.core.feign.ITradeClient;
import org.trade.core.vo.AccountUnsealSocialVO;
import org.trade.core.vo.save.OrderCreateVO;
import org.trade.social.constants.FlagEnum;
import org.trade.social.constants.FollowerStatusEnum;
import org.trade.social.constants.FollowerTypeEnum;
import org.trade.social.constants.LeadAuditStatusEnum;
import org.trade.social.entity.FollowerEntity;
import org.trade.social.entity.FollowerRecordEntity;
import org.trade.social.entity.LeadEntity;
import org.trade.social.excel.FollowerExcel;
import org.trade.social.mapper.FollowerMapper;
import org.trade.social.service.IFollowerRecordService;
import org.trade.social.service.IFollowerService;
import org.trade.social.service.ILeadService;
import org.trade.social.util.AssertUtils;
import org.trade.social.vo.FollowerVO;
import org.trade.social.vo.admin.SocialHistoryUserVO;
import org.trade.social.vo.admin.SocialInProgressUserVO;
import org.trade.social.vo.detail.TradeAccountVO;
import org.trade.social.vo.save.FollowerSaveVO;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 跟单人 服务实现类
 *
 * @author BladeX
 * @since 2024-07-15
 */
@Service
public class FollowerServiceImpl extends ServiceImpl<FollowerMapper, FollowerEntity> implements IFollowerService {
	@Autowired
	@Lazy
	private ILeadService leadService;
	@Autowired
	private ITradeClient tradeClient;
	@Autowired
	private IAccountClient accountClient;

	@Autowired
	private IFollowerRecordService followerRecordService;

	@Override
	public IPage<FollowerVO> selectFollowerPage(IPage<FollowerVO> page, FollowerVO follower) {
		return page.setRecords(baseMapper.selectFollowerPage(page, follower));
	}


	@Override
	public List<FollowerExcel> exportFollower(Wrapper<FollowerEntity> queryWrapper) {
		return baseMapper.exportFollower(queryWrapper);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Long create(FollowerSaveVO vo) {
		TradeAccountVO tradeAccount = leadService.getTradeAccount(vo.getAccountId(), vo.getClientId(), vo.getAccountGroupId());
		AssertUtils.assertTrue(tradeAccount != null, "账户不存在");
		AssertUtils.assertTrue(!Boolean.TRUE.equals(tradeAccount.getIsSimulate()), "模拟账户不支持跟单");

		LeadEntity leadEntity = getLeadByLeadId(vo.getLeadId());
		AssertUtils.assertTrue(leadEntity != null, "带单人不存在或已关闭带单");
		AssertUtils.assertTrue(!vo.getAccountId().equals(leadEntity.getTradeAccountId()), "不能跟单自己的带单账户");
		AssertUtils.assertTrue(vo.getAccountGroupId() != null && vo.getAccountGroupId().equals(leadEntity.getAccountGroupId()), "请选择与带单员相同账户组的交易账户");

		int maxSupportCount = leadEntity.getMaxSupportCount() != null && leadEntity.getMaxSupportCount() > 0
			? leadEntity.getMaxSupportCount()
			: (leadEntity.getMaxSupportCountLimit() != null && leadEntity.getMaxSupportCountLimit() > 0 ? leadEntity.getMaxSupportCountLimit() : Integer.MAX_VALUE);
		AssertUtils.assertTrue(maxSupportCount > getInProgressFollowerNumber(vo.getLeadId()), "带单人跟单人数已满");

		BigDecimal maxAssetScale = leadEntity.getAssetScale() != null && leadEntity.getAssetScale().compareTo(BigDecimal.ZERO) > 0
			? leadEntity.getAssetScale()
			: leadEntity.getAssetScaleLimit();
		BigDecimal accountMoney = tradeAccount.getMoney() != null ? tradeAccount.getMoney() : BigDecimal.ZERO;
		if (maxAssetScale != null && maxAssetScale.compareTo(BigDecimal.ZERO) > 0) {
			AssertUtils.assertTrue(getAssetScaleTotal(vo.getLeadId()).add(accountMoney).compareTo(maxAssetScale) <= 0, "带单人资产规模已满");
		}

		FollowerEntity followerEntity = get(vo.getAccountId(), vo.getAccountGroupId(), vo.getClientId());
		boolean isFollower = followerEntity != null && FollowerStatusEnum.IN_PROGRESS.getValue().equals(followerEntity.getStatus());
		AssertUtils.assertTrue(!isFollower, "当前账户已在跟单中");

		BigDecimal money = baseMapper.getAccountMoney(vo.getAccountId(), vo.getClientId(), vo.getAccountGroupId());
		AssertUtils.assertTrue(money != null, "账户不存在");
		BigDecimal assetRequirement = leadEntity.getAssetRequirement() != null && leadEntity.getAssetRequirement().compareTo(BigDecimal.ZERO) > 0
			? leadEntity.getAssetRequirement() : BigDecimal.ZERO;
		AssertUtils.assertTrue(money.compareTo(assetRequirement) >= 0, "账户余额不能低于带单资产要求");

		if (FollowerTypeEnum.FIXED_AMOUNT.eq(vo.getType())) {
			AssertUtils.assertTrue(vo.getGuaranteedAmount() != null && vo.getGuaranteedAmount().compareTo(BigDecimal.ZERO) > 0, "每笔跟单保证金必须大于0");
			AssertUtils.assertTrue(vo.getGuaranteedAmount().compareTo(money) <= 0, "每笔跟单保证金不能大于账户余额");
		} else if (FollowerTypeEnum.FIXED_RATIO.eq(vo.getType())) {
			AssertUtils.assertTrue(vo.getGuaranteedAmountRatio() != null
				&& vo.getGuaranteedAmountRatio().compareTo(BigDecimal.ZERO) > 0
				&& vo.getGuaranteedAmountRatio().compareTo(BigDecimal.valueOf(500)) <= 0, "跟单比例必须在1%~500%之间");
		} else {
			AssertUtils.assertTrue(false, "不支持的跟单模式");
		}

		if (vo.getProfitRatio() != null) {
			AssertUtils.assertTrue(vo.getProfitRatio().compareTo(BigDecimal.ZERO) >= 0 && vo.getProfitRatio().compareTo(BigDecimal.valueOf(500)) <= 0, "止盈比例必须在0%~500%之间");
		}
		if (vo.getStopLossRatio() != null) {
			AssertUtils.assertTrue(vo.getStopLossRatio().compareTo(BigDecimal.ZERO) >= 0 && vo.getStopLossRatio().compareTo(BigDecimal.valueOf(95)) <= 0, "止损比例必须在0%~95%之间");
		}

		if (followerEntity != null) {
			UpdateWrapper<FollowerEntity> updateWrapper = new UpdateWrapper<>();
			updateWrapper.eq("id", followerEntity.getId())
				.set("lead_id", vo.getLeadId())
				.set("account_amount", money)
				.set("guaranteed_amount", vo.getGuaranteedAmount())
				.set("guaranteed_amount_ratio", vo.getGuaranteedAmountRatio())
				.set("profit_ratio", vo.getProfitRatio())
				.set("stop_loss_ratio", vo.getStopLossRatio())
				.set("type", vo.getType())
				.set("status", FollowerStatusEnum.IN_PROGRESS.getValue())
				.set("start_time", LocalDateTime.now())
				.set("end_time", null)
				.set("update_time", LocalDateTime.now());
			update(updateWrapper);
			followerEntity = getById(followerEntity.getId());
		} else {
			followerEntity = FollowerEntity.init(vo, tradeAccount);
			baseMapper.insert(followerEntity);
		}

		// Convert TP/SL percentage into USD thresholds so SocialJobHandler compares USD vs USD accurately
		BigDecimal takeProfitUsd = (vo.getProfitRatio() != null && vo.getProfitRatio().compareTo(BigDecimal.ZERO) > 0)
			? money.multiply(vo.getProfitRatio()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
			: BigDecimal.ZERO;
		BigDecimal stopLossUsd = (vo.getStopLossRatio() != null && vo.getStopLossRatio().compareTo(BigDecimal.ZERO) > 0)
			? money.multiply(vo.getStopLossRatio()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
			: BigDecimal.ZERO;

		AccountUnsealSocialVO accountUnsealFollowVO = new AccountUnsealSocialVO();
		accountUnsealFollowVO.setAccountId(followerEntity.getTradeAccountId());
		accountUnsealFollowVO.setTakeProfit(takeProfitUsd);
		accountUnsealFollowVO.setStopLoss(stopLossUsd);
		accountUnsealFollowVO.setProfit(BigDecimal.ZERO);
		accountClient.unsealFollow(accountUnsealFollowVO);
		return followerEntity.getId();
	}

	private LeadEntity getLeadByLeadId(Long leadId) {
		QueryWrapper<LeadEntity> leadEntityQueryWrapper = new QueryWrapper<>();
		leadEntityQueryWrapper.eq("id", leadId);
		leadEntityQueryWrapper.eq("audit_status", LeadAuditStatusEnum.APPROVED.getValue());
		leadEntityQueryWrapper.eq("open_flag", FlagEnum.TRUE.getValue());
		leadEntityQueryWrapper.eq("enabled_flag", FlagEnum.FALSE.getValue());
		return leadService.getOne(leadEntityQueryWrapper);
	}

	private FollowerEntity get(Long accountId, Long accountGroupId, Long clientId) {
		QueryWrapper<FollowerEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("trade_account_id", accountId);
		queryWrapper.eq("account_group_id", accountGroupId);
		queryWrapper.eq("client_id", clientId);
		return getOne(queryWrapper);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Boolean close(Long id) {
		FollowerEntity followerEntity = getById(id);
		AssertUtils.assertTrue(followerEntity != null, "不存在跟单");
		AssertUtils.assertTrue(FollowerStatusEnum.IN_PROGRESS.getValue().equals(followerEntity.getStatus()), "跟单状态有误");

		Integer count = leadService.getBagOrderCount(followerEntity.getTradeAccountId());
		AssertUtils.assertTrue(count < 1, "存在持仓订单，请先平仓");

		UpdateWrapper updateWrapper = new UpdateWrapper();
		updateWrapper.set("status", FollowerStatusEnum.COMPLETED.getValue());
		updateWrapper.set("update_time", LocalDateTime.now());
		updateWrapper.set("end_time", LocalDateTime.now());
		updateWrapper.eq("id", id);
		update(updateWrapper);

		accountClient.closeFollow(followerEntity.getTradeAccountId());

		followerRecordService.save(FollowerRecordEntity.init(getById(followerEntity.getId()), null));
		return true;
	}

	@Override
	public long getInProgressFollowerNumber(Long leadId) {
		QueryWrapper<FollowerEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("lead_id", leadId);
		queryWrapper.eq("status", FollowerStatusEnum.IN_PROGRESS.getValue());
		return count(queryWrapper);
	}

	@Override
	public long getFollowerTotal(Long leadId) {
		QueryWrapper<FollowerEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("lead_id", leadId);
		return count(queryWrapper);
	}

	@Override
	public BigDecimal getAssetScaleTotal(Long leadId) {
		QueryWrapper<FollowerEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("lead_id", leadId);
		queryWrapper.eq("status", FollowerStatusEnum.IN_PROGRESS.getValue());
		List<FollowerEntity> followerEntities = list(queryWrapper);
		return followerEntities.stream().map(FollowerEntity::getAccountAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
	}


	@Override
	public List<org.trade.social.vo.detail.FollowerVO> listFollower(IPage page, Long leadId) {
		return baseMapper.listFollower(page, leadId);
	}

	@Override
	public List<SocialInProgressUserVO> listFollowInProgressUser(Long leadId) {
		return baseMapper.listFollowInProgressUser(leadId);
	}

	@Override
	public List<SocialHistoryUserVO> listFollowHistoryUser(Long leadId) {
		return baseMapper.listFollowHistoryUser(leadId);
	}

	@Override
	public FollowerEntity getByTradeAccountIdAndLeadId(Long tradeAccountId, Long leadId) {
		QueryWrapper<FollowerEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("trade_account_id", tradeAccountId);
		queryWrapper.eq("lead_id", leadId);
		return this.getOne(queryWrapper);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Boolean autoClosePosition(Long followerId) {
		FollowerEntity followerEntity = getById(followerId);
		AssertUtils.assertTrue(followerEntity != null, "数据不存在");
		AssertUtils.assertTrue(FollowerStatusEnum.IN_PROGRESS.getValue().equals(followerEntity.getStatus()), "当前并非跟单中");
		List<BagOrderEntity> bagOrderEntities = baseMapper.listBagOrderList(followerEntity.getTradeAccountId());
		if (CollectionUtils.isEmpty(bagOrderEntities)) {
			return true;
		}
		bagOrderEntities.forEach(bagOrderEntity -> {
			createFollowerOrder(bagOrderEntity, followerEntity);
		});
		return true;
	}

	private Long createFollowerOrder(BagOrderEntity bagOrderEntity, FollowerEntity followerEntity) {
		OrderCreateVO vo = new OrderCreateVO();
		vo.setTradeAccountId(followerEntity.getTradeAccountId());
		vo.setSymbol(bagOrderEntity.getSymbol());
		vo.setBuySell(bagOrderEntity.getBuySell() == TradeDirection.BUY ? TradeDirection.SELL : TradeDirection.BUY);
		vo.setType(OrderType.MARKET_ORDER);
		vo.setOrderVolume(bagOrderEntity.getOrderVolume());
		vo.setMarginType(bagOrderEntity.getMarginType());
		vo.setCreateReason(OrderCreateReason.FOLLOW_AUTO_POSITION);
		vo.setExecuteOrderId(bagOrderEntity.getId());
		tradeClient.createOrder(vo);
		return 0L;
	}

}
