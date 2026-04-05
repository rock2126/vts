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
		List<FollowerExcel> followerList = baseMapper.exportFollower(queryWrapper);
		//followerList.forEach(follower -> {
		//	follower.setTypeName(DictCache.getValue(DictEnum.YES_NO, Follower.getType()));
		//});
		return followerList;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Long create(FollowerSaveVO vo) {
		TradeAccountVO tradeAccount = leadService.getTradeAccount(vo.getAccountId(), vo.getClientId(), vo.getAccountGroupId());
		AssertUtils.assertTrue(tradeAccount != null, "账户不存在");
		// AssertUtils.assertTrue(OrderMode.LOCKED_POSITION.getCode().equals(tradeAccount.getOrderMode()), "只能锁仓模式才能带单");


		LeadEntity leadEntity = getLeadByLeadId(vo.getLeadId());

		AssertUtils.assertTrue(leadEntity != null, "带单人不存在");

		AssertUtils.assertTrue(leadEntity.getMaxSupportCount() != null && leadEntity.getMaxSupportCount() > getInProgressFollowerNumber(vo.getLeadId()), "带单人限制已满");

		AssertUtils.assertTrue(getAssetScaleTotal(vo.getLeadId()).add(tradeAccount.getMoney()).compareTo(leadEntity.getAssetScale()) > 0, "带单人资产规模已满");

		FollowerEntity followerEntity = get(vo.getAccountId(), vo.getAccountGroupId(), vo.getClientId());
		boolean isFollower = followerEntity != null && FollowerStatusEnum.IN_PROGRESS.getValue().equals(followerEntity.getStatus());
		AssertUtils.assertTrue(!isFollower, "已申请跟单");
		BigDecimal money = baseMapper.getAccountMoney(vo.getAccountId(), vo.getClientId(), vo.getAccountGroupId());
		AssertUtils.assertTrue(money != null, "账户不存在");
		AssertUtils.assertTrue(money.compareTo(leadEntity.getAssetRequirement()) >= 0, "账户余额必须大于资产要求");
		if (FollowerTypeEnum.FIXED_AMOUNT.eq(vo.getType())) {
			boolean isFixedAmount = vo.getGuaranteedAmount() != null && vo.getGuaranteedAmount().compareTo(money) < 1;
			AssertUtils.assertTrue(isFixedAmount, "保证金不能大于账户余额");
		}
		if (followerEntity != null) {
			FollowerEntity follower = FollowerEntity.editConfig(vo);
			follower.setId(followerEntity.getId());
			baseMapper.updateById(follower);
		} else {
			followerEntity = FollowerEntity.init(vo, tradeAccount);
			baseMapper.insert(followerEntity);
		}


		AccountUnsealSocialVO accountUnsealFollowVO = new AccountUnsealSocialVO();
		accountUnsealFollowVO.setAccountId(followerEntity.getTradeAccountId());
		accountUnsealFollowVO.setTakeProfit(vo.getProfitRatio().divide(new BigDecimal(100)));
		accountUnsealFollowVO.setStopLoss(vo.getStopLossRatio().divide(new BigDecimal(100)));
		accountUnsealFollowVO.setProfit(new BigDecimal(0));
		accountClient.unsealFollow(accountUnsealFollowVO);
		return followerEntity.getId();
	}

	private LeadEntity getLeadByLeadId(Long leadId) {
		QueryWrapper<LeadEntity> leadEntityQueryWrapper = new QueryWrapper<>();
		leadEntityQueryWrapper.eq("id", leadId);
		leadEntityQueryWrapper.eq("audit_status", LeadAuditStatusEnum.APPROVED.getValue());
		leadEntityQueryWrapper.eq("open_flag", FlagEnum.TRUE.getValue());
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
		vo.setBuySell(bagOrderEntity.getBuySell());
		vo.setType(OrderType.MARKET_ORDER);
		vo.setOrderVolume(bagOrderEntity.getOrderVolume());
		vo.setMarginType(bagOrderEntity.getMarginType());
		vo.setTakeProfit(bagOrderEntity.getTakeProfit());
		vo.setStopLoss(bagOrderEntity.getStopLoss());
		vo.setCreateReason(OrderCreateReason.FOLLOW_AUTO_POSITION);
		vo.setExecuteOrderId(bagOrderEntity.getId());
		tradeClient.createOrder(vo);
		return 0L;
	}

}
