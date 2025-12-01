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
package org.trade.follow.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.trade.core.entity.BagOrderEntity;
import org.trade.core.enums.OrderCreateReason;
import org.trade.core.enums.OrderMode;
import org.trade.core.enums.OrderType;
import org.trade.core.feign.ITradeClient;
import org.trade.core.vo.save.OrderCreateVO;
import org.trade.follow.constants.FlagEnum;
import org.trade.follow.constants.LeadAuditStatusEnum;
import org.trade.follow.entity.LeadEntity;
import org.trade.follow.excel.LeadExcel;
import org.trade.follow.mapper.LeadMapper;
import org.trade.follow.service.IFollowerOrdersService;
import org.trade.follow.service.IFollowerService;
import org.trade.follow.service.ILeadService;
import org.trade.follow.util.AssertUtils;
import org.trade.follow.vo.LeadVO;
import org.trade.follow.vo.admin.AuditParam;
import org.trade.follow.vo.admin.LeadProjectQuery;
import org.trade.follow.vo.admin.LeadProjectSettingVO;
import org.trade.follow.vo.admin.LeadProjectVO;
import org.trade.follow.vo.detail.TradeAccountVO;
import org.trade.follow.vo.save.LeadSaveVO;
import org.trade.follow.vo.save.LeadSettingVO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 带单人 服务实现类
 *
 * @author BladeX
 * @since 2024-07-15
 */
@Service
public class LeadServiceImpl extends ServiceImpl<LeadMapper, LeadEntity> implements ILeadService {


	@Autowired
	private IFollowerOrdersService followerOrdersService;
	@Autowired
	private IFollowerService followerService;

	@Autowired
	private ITradeClient tradeClient;


	@Override
	public IPage<LeadVO> selectLeadPage(IPage<LeadVO> page, LeadVO lead) {
		return page.setRecords(baseMapper.selectLeadPage(page, lead));
	}


	@Override
	public List<LeadExcel> exportLead(Wrapper<LeadEntity> queryWrapper) {
		List<LeadExcel> leadList = baseMapper.exportLead(queryWrapper);
		//leadList.forEach(lead -> {
		//	lead.setTypeName(DictCache.getValue(DictEnum.YES_NO, Lead.getType()));
		//});
		return leadList;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Boolean create(LeadSaveVO vo) {
		TradeAccountVO tradeAccount = baseMapper.getTradeAccount(vo.getTradeAccountId(), vo.getClientId(), vo.getAccountGroupId());
		AssertUtils.assertTrue(tradeAccount != null, "账户不存在");
		//	AssertUtils.assertTrue(OrderMode.LOCKED_POSITION.getCode().equals(tradeAccount.getOrderMode()), "只能锁仓模式才能带单");

		QueryWrapper<LeadEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("client_id", vo.getClientId())
			.eq("account_group_id", vo.getAccountGroupId())
			.eq("trade_account_id", vo.getTradeAccountId());
		LeadEntity lead = getOne(queryWrapper);
		if (lead != null) {
			AssertUtils.assertTrue(FlagEnum.isFalse(lead.getEnabledFlag()), "当前账户已经不能申请带单");

			boolean applying = (LeadAuditStatusEnum.PENDING.getValue().equals(lead.getAuditStatus()));
			AssertUtils.assertTrue(!applying, "已申请带单");
		}
		LeadEntity leadEntity = new LeadEntity();
		leadEntity.setAccountGroupId(vo.getAccountGroupId());
		leadEntity.setClientId(vo.getClientId());
		leadEntity.setAccountGroupName(tradeAccount.getGroupName());
		leadEntity.setTradeAccountId(vo.getTradeAccountId());
		leadEntity.setProjectDesc(vo.getDesc());
		leadEntity.setImageUrl(vo.getImageUrl());
		leadEntity.setProjectName(vo.getProjectName());
		leadEntity.setContractProof(vo.getContractProof());
		leadEntity.setAuditStatus(LeadAuditStatusEnum.PENDING.getValue());
		leadEntity.setOpenFlag(FlagEnum.FALSE.getValue());
		leadEntity.setUpdateTime(LocalDateTime.now());
		leadEntity.setEnabledFlag(FlagEnum.FALSE.getValue());
		if (lead != null) {
			leadEntity.setId(lead.getId());
			baseMapper.updateById(leadEntity);
		} else {
			leadEntity.setCreateTime(LocalDateTime.now());
			baseMapper.insert(leadEntity);
		}

		return true;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Boolean setting(LeadSettingVO vo) {
		LeadEntity leadEntity = getById(vo.getLeadId());
		AssertUtils.assertTrue(leadEntity != null, "数据不存在");
		AssertUtils.assertTrue(LeadAuditStatusEnum.APPROVED.getValue().equals(leadEntity.getAuditStatus()), "带单状态不对");
		AssertUtils.assertTrue(FlagEnum.isFalse(leadEntity.getEnabledFlag()), "账户已被禁用");
		AssertUtils.assertTrue(vo.getAssetRequirement() != null && vo.getAssetRequirement().compareTo(leadEntity.getAssetRequirementLimit()) <= 1, "资产要求超过限制");
		AssertUtils.assertTrue(vo.getProfitSharingRatio() != null && vo.getProfitSharingRatio().compareTo(leadEntity.getProfitSharingRatioLimit()) <= 1, "利润分成比例超过限制");
		AssertUtils.assertTrue(vo.getMaxSupportCount() != null && vo.getMaxSupportCount() <= leadEntity.getMaxSupportCountLimit(), "最大支持人数超过限制");
		AssertUtils.assertTrue(vo.getAssetScale() != null && vo.getAssetScale().compareTo(leadEntity.getAssetScaleLimit()) <= 1, "资产规模超过限制");

		UpdateWrapper updateWrapper = new UpdateWrapper();
		updateWrapper.set(StringUtils.isNotBlank(vo.getProjectName()), "project_name", vo.getProjectName());
		updateWrapper.set(StringUtils.isNotBlank(vo.getImageUrl()), "image_url", vo.getImageUrl());
		updateWrapper.set(vo.getAssetRequirement() != null, "asset_requirement", vo.getAssetRequirement());
		updateWrapper.set(vo.getMaxSupportCount() != null, "max_support_count", vo.getMaxSupportCount());
		updateWrapper.set(vo.getProfitSharingRatio() != null, "profit_sharing_ratio", vo.getProfitSharingRatio());
		updateWrapper.set(vo.getAssetScale() != null, "asset_scale", vo.getAssetScale());
		updateWrapper.set("open_flag", FlagEnum.TRUE.getValue());
		updateWrapper.set("update_time", LocalDateTime.now());
		updateWrapper.eq("id", vo.getLeadId());

		update(updateWrapper);
		return true;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Boolean settingLimit(LeadProjectSettingVO vo) {
		LeadEntity leadEntity = getById(vo.getLeadId());
		AssertUtils.assertTrue(leadEntity != null, "数据不存在");

		UpdateWrapper updateWrapper = new UpdateWrapper();
		BigDecimal assetRequirement = vo.getAssetRequirementLimit() != null && leadEntity.getAssetRequirement() != null &&
			leadEntity.getAssetRequirement().compareTo(vo.getAssetRequirementLimit()) > 0 ? vo.getAssetRequirementLimit() : leadEntity.getAssetRequirement();

		Integer maxSupportCount = vo.getMaxSupportCountLimit() != null && leadEntity.getMaxSupportCount() != null && leadEntity.getMaxSupportCount() > vo.getMaxSupportCountLimit() ?
			vo.getMaxSupportCountLimit() : leadEntity.getMaxSupportCount();

		BigDecimal profitSharingRatio = vo.getProfitSharingRatioLimit() != null && leadEntity.getProfitSharingRatio() != null
			&& leadEntity.getProfitSharingRatio().compareTo(vo.getProfitSharingRatioLimit()) > 0 ?
			vo.getProfitSharingRatioLimit() : leadEntity.getProfitSharingRatio();

		BigDecimal assetScale = vo.getAssetScaleLimit() != null && leadEntity.getAssetScale() != null && leadEntity.getAssetScale().compareTo(vo.getAssetScaleLimit()) > 0 ?
			vo.getAssetScaleLimit() : leadEntity.getAssetScale();

		updateWrapper.set(assetRequirement != null, "asset_requirement", assetRequirement);
		updateWrapper.set(maxSupportCount != null, "max_support_count", maxSupportCount);
		updateWrapper.set(profitSharingRatio != null, "profit_sharing_ratio", profitSharingRatio);
		updateWrapper.set(assetScale != null, "asset_scale", assetScale);
		updateWrapper.set(vo.getProfitSharingRatioLimit() != null, "profit_sharing_ratio_limit", vo.getProfitSharingRatioLimit());
		updateWrapper.set(vo.getMaxSupportCountLimit() != null, "max_support_count_limit", vo.getMaxSupportCountLimit());
		updateWrapper.set(vo.getAssetRequirementLimit() != null, "asset_requirement_limit", vo.getAssetRequirementLimit());
		updateWrapper.set(vo.getAssetScaleLimit() != null, "asset_scale_limit", vo.getAssetScaleLimit());

		updateWrapper.set("update_time", LocalDateTime.now());
		updateWrapper.eq("id", vo.getLeadId());

		update(updateWrapper);
		return true;
	}

	@Override
	public BigDecimal getAccountMoney(Long tradeAccountId, Long clientId, Long accountGroupId) {
		TradeAccountVO vo = getTradeAccount(tradeAccountId, clientId, accountGroupId);
		return vo.getMoney();
	}

	@Override
	public TradeAccountVO getTradeAccount(Long tradeAccountId, Long clientId, Long accountGroupId) {
		return baseMapper.getTradeAccount(tradeAccountId, clientId, accountGroupId);
	}

	@Override
	public boolean isLead(Long leadId, Long tradeAccountId) {
		QueryWrapper<LeadEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("id", leadId)
			.eq("trade_account_id", tradeAccountId);
		return this.getOne(queryWrapper) != null;
	}

	@Override
	public LeadEntity getByTradeAccountId(Long tradeAccountId) {
		QueryWrapper<LeadEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("trade_account_id", tradeAccountId);
		return this.getOne(queryWrapper);
	}


	@Override
	public IPage<LeadProjectVO> listLeadProject(IPage page, LeadProjectQuery query) {
		return page.setRecords(baseMapper.listLeadProject(page, query));
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean audit(AuditParam param) {
		LeadEntity leadEntity = getById(param.getLeadId());
		AssertUtils.assertTrue(leadEntity != null, "数据不存在");
		UpdateWrapper updateWrapper = new UpdateWrapper();
		updateWrapper.set("audit_status", param.getAuditStatus());
		updateWrapper.set("update_time", LocalDateTime.now());
		updateWrapper.set("audit_reason", param.getAuditReason());
		updateWrapper.set(LeadAuditStatusEnum.APPROVED.getValue().equals(param.getAuditStatus()), "open_flag", FlagEnum.TRUE.getValue());
		updateWrapper.eq("id", param.getLeadId());
		update(updateWrapper);
		settingLimit(param);

		return true;
	}


	@Override
	public Boolean close(Long id) {
		LeadEntity leadEntity = getById(id);
		AssertUtils.assertTrue(leadEntity != null, "数据不存在");
		AssertUtils.assertTrue(FlagEnum.isTrue(leadEntity.getOpenFlag()), "带单已关闭");

		Integer count = baseMapper.getBagOrderCount(leadEntity.getTradeAccountId());
		AssertUtils.assertTrue(count < 1, "存在持仓订单，请先平仓");

		UpdateWrapper updateWrapper = new UpdateWrapper();
		updateWrapper.set("open_flag", FlagEnum.FALSE.getValue());
		updateWrapper.set("audit_status", LeadAuditStatusEnum.APPROVED.getValue());
		updateWrapper.set("update_time", LocalDateTime.now());
		updateWrapper.eq("id", id);
		baseMapper.update(updateWrapper);

		return true;
	}

	@Override
	public Boolean enabled(Long leadId) {
		LeadEntity leadEntity = getById(leadId);
		AssertUtils.assertTrue(leadEntity != null, "数据不存在");
		AssertUtils.assertTrue(FlagEnum.isFalse(leadEntity.getEnabledFlag()), "带单已禁用");
		Integer count = baseMapper.getBagOrderCount(leadEntity.getTradeAccountId());
		AssertUtils.assertTrue(count < 1, "存在持仓订单，请先平仓");

		UpdateWrapper updateWrapper = new UpdateWrapper();
		updateWrapper.set("open_flag", FlagEnum.FALSE.getValue());
		updateWrapper.set("enabled_flag", FlagEnum.TRUE.getValue());
		updateWrapper.set("audit_status", LeadAuditStatusEnum.PENDING.getValue());
		updateWrapper.set("update_time", LocalDateTime.now());
		updateWrapper.eq("id", leadId);
		baseMapper.update(updateWrapper);

		return true;
	}

	@Override
	public Boolean open(Long leadId) {
		LeadEntity leadEntity = getById(leadId);
		AssertUtils.assertTrue(leadEntity != null, "数据不存在");
		AssertUtils.assertTrue(FlagEnum.isTrue(leadEntity.getEnabledFlag()), "带单已启用");

		UpdateWrapper updateWrapper = new UpdateWrapper();
		updateWrapper.set("enabled_flag", FlagEnum.FALSE.getValue());
		updateWrapper.set("update_time", LocalDateTime.now());
		updateWrapper.eq("id", leadId);
		baseMapper.update(updateWrapper);
		return true;
	}


	@Override
	public Boolean getLeadBagOrder(Long id) {
		LeadEntity leadEntity = getById(id);
		AssertUtils.assertTrue(leadEntity != null, "数据不存在");
		return baseMapper.getBagOrderCount(leadEntity.getTradeAccountId()) > 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Boolean autoClosePosition(Long leadId) {
		LeadEntity leadEntity = getById(leadId);
		AssertUtils.assertTrue(leadEntity != null, "数据不存在");
		AssertUtils.assertTrue(FlagEnum.isTrue(leadEntity.getOpenFlag()), "当前并非带单中");
		List<BagOrderEntity> bagOrderEntities = baseMapper.listBagOrderList(leadEntity.getTradeAccountId());
		if (CollectionUtils.isEmpty(bagOrderEntities)) {
			return true;
		}
		bagOrderEntities.forEach(bagOrderEntity -> {
			createFollowerOrder(bagOrderEntity, leadEntity);
		});
		return true;
	}


	private Long createFollowerOrder(BagOrderEntity bagOrderEntity, LeadEntity leadEntity) {
		OrderCreateVO vo = new OrderCreateVO();
		vo.setTradeAccountId(leadEntity.getTradeAccountId());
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

	@Override
	public Integer getBagOrderCount(Long tradeAccountId) {
		return baseMapper.getBagOrderCount(tradeAccountId);
	}


}
