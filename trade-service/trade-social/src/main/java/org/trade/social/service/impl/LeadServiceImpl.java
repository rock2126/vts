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
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.trade.core.entity.BagOrderEntity;
import org.trade.core.enums.OrderCreateReason;
import org.trade.core.enums.OrderMode;
import org.trade.core.enums.OrderType;
import org.trade.core.enums.TradeDirection;
import org.trade.core.feign.ITradeClient;
import org.trade.core.vo.save.OrderCreateVO;
import org.trade.social.constants.FlagEnum;
import org.trade.social.constants.FollowerStatusEnum;
import org.trade.social.constants.LeadAuditStatusEnum;
import org.trade.social.entity.FollowerEntity;
import org.trade.social.entity.LeadEntity;
import org.trade.social.excel.LeadExcel;
import org.trade.social.mapper.LeadMapper;
import org.trade.social.service.IFollowerOrdersService;
import org.trade.social.service.IFollowerService;
import org.trade.social.service.ILeadService;
import org.trade.social.util.AssertUtils;
import org.trade.social.vo.LeadVO;
import org.trade.social.vo.admin.AuditParam;
import org.trade.social.vo.admin.LeadProjectQuery;
import org.trade.social.vo.admin.LeadProjectSettingVO;
import org.trade.social.vo.admin.LeadProjectVO;
import org.trade.social.vo.detail.TradeAccountVO;
import org.trade.social.vo.save.LeadSaveVO;
import org.trade.social.vo.save.LeadSettingVO;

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
		return baseMapper.exportLead(queryWrapper);
	}

	private static final int DEFAULT_MAX_SUPPORT_COUNT_LIMIT = 100;
	private static final BigDecimal DEFAULT_ASSET_REQUIREMENT_LIMIT = new BigDecimal("10000");
	private static final BigDecimal DEFAULT_ASSET_SCALE_LIMIT = new BigDecimal("1000000");
	private static final BigDecimal DEFAULT_PROFIT_SHARING_RATIO_LIMIT = new BigDecimal("30");
	private static final BigDecimal DEFAULT_INITIAL_PROFIT_SHARING_RATIO = new BigDecimal("10");
	private static final BigDecimal DEFAULT_INITIAL_ASSET_REQUIREMENT = new BigDecimal("100");

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Boolean create(LeadSaveVO vo) {
		TradeAccountVO tradeAccount = baseMapper.getTradeAccount(vo.getTradeAccountId(), vo.getClientId(), vo.getAccountGroupId());
		AssertUtils.assertTrue(tradeAccount != null, "账户不存在");
		AssertUtils.assertTrue(!Boolean.TRUE.equals(tradeAccount.getIsSimulate()), "模拟账户不支持申请带单");

		long activeFollowCount = followerService.count(new QueryWrapper<FollowerEntity>()
			.eq("trade_account_id", vo.getTradeAccountId())
			.eq("status", FollowerStatusEnum.IN_PROGRESS.getValue()));
		AssertUtils.assertTrue(activeFollowCount == 0, "当前账户正在跟单中，请先结束跟单后再申请带单");

		QueryWrapper<LeadEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("client_id", vo.getClientId())
			.eq("account_group_id", vo.getAccountGroupId())
			.eq("trade_account_id", vo.getTradeAccountId());
		LeadEntity lead = getOne(queryWrapper);
		if (lead != null) {
			AssertUtils.assertTrue(FlagEnum.isFalse(lead.getEnabledFlag()), "当前账户已被禁用，无法申请带单");
			AssertUtils.assertTrue(!LeadAuditStatusEnum.PENDING.getValue().equals(lead.getAuditStatus()), "已提交带单申请，请等待审核");
			AssertUtils.assertTrue(!LeadAuditStatusEnum.APPROVED.getValue().equals(lead.getAuditStatus()), "当前账户已通过带单审核");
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
		// Initialize platform default limits so BladeX never serializes NULL as -1
		leadEntity.setMaxSupportCountLimit(DEFAULT_MAX_SUPPORT_COUNT_LIMIT);
		leadEntity.setAssetRequirementLimit(DEFAULT_ASSET_REQUIREMENT_LIMIT);
		leadEntity.setAssetScaleLimit(DEFAULT_ASSET_SCALE_LIMIT);
		leadEntity.setProfitSharingRatioLimit(DEFAULT_PROFIT_SHARING_RATIO_LIMIT);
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

		BigDecimal assetReqLimit = leadEntity.getAssetRequirementLimit() != null ? leadEntity.getAssetRequirementLimit() : DEFAULT_ASSET_REQUIREMENT_LIMIT;
		BigDecimal profitRatioLimit = leadEntity.getProfitSharingRatioLimit() != null ? leadEntity.getProfitSharingRatioLimit() : DEFAULT_PROFIT_SHARING_RATIO_LIMIT;
		int maxSupportLimit = leadEntity.getMaxSupportCountLimit() != null && leadEntity.getMaxSupportCountLimit() > 0
			? leadEntity.getMaxSupportCountLimit() : DEFAULT_MAX_SUPPORT_COUNT_LIMIT;
		BigDecimal assetScaleLimit = leadEntity.getAssetScaleLimit() != null && leadEntity.getAssetScaleLimit().compareTo(BigDecimal.ZERO) > 0
			? leadEntity.getAssetScaleLimit() : DEFAULT_ASSET_SCALE_LIMIT;

		AssertUtils.assertTrue(vo.getAssetRequirement() != null && vo.getAssetRequirement().compareTo(BigDecimal.ZERO) >= 0
			&& vo.getAssetRequirement().compareTo(assetReqLimit) <= 0, "资产要求超过限制");
		AssertUtils.assertTrue(vo.getProfitSharingRatio() != null && vo.getProfitSharingRatio().compareTo(BigDecimal.ZERO) >= 0
			&& vo.getProfitSharingRatio().compareTo(BigDecimal.valueOf(100)) <= 0
			&& vo.getProfitSharingRatio().compareTo(profitRatioLimit) <= 0, "利润分成比例超过限制");
		AssertUtils.assertTrue(vo.getMaxSupportCount() != null && vo.getMaxSupportCount() > 0
			&& vo.getMaxSupportCount() <= maxSupportLimit, "最大支持人数超过限制");
		AssertUtils.assertTrue(vo.getAssetScale() != null && vo.getAssetScale().compareTo(BigDecimal.ZERO) > 0
			&& vo.getAssetScale().compareTo(assetScaleLimit) <= 0, "资产规模超过限制");

		UpdateWrapper<LeadEntity> updateWrapper = new UpdateWrapper<>();
		updateWrapper.set(StringUtils.isNotBlank(vo.getProjectName()), "project_name", vo.getProjectName());
		updateWrapper.set(StringUtils.isNotBlank(vo.getImageUrl()), "image_url", vo.getImageUrl());
		updateWrapper.set(StringUtils.isNotBlank(vo.getDesc()), "project_desc", vo.getDesc());
		updateWrapper.set(vo.getTags() != null, "tags", vo.getTags());
		updateWrapper.set("asset_requirement", vo.getAssetRequirement());
		updateWrapper.set("max_support_count", vo.getMaxSupportCount());
		updateWrapper.set("profit_sharing_ratio", vo.getProfitSharingRatio());
		updateWrapper.set("asset_scale", vo.getAssetScale());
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

		if (vo.getMaxSupportCountLimit() != null) {
			AssertUtils.assertTrue(vo.getMaxSupportCountLimit() > 0, "带单人数限制必须大于0");
		}
		if (vo.getAssetRequirementLimit() != null) {
			AssertUtils.assertTrue(vo.getAssetRequirementLimit().compareTo(BigDecimal.ZERO) >= 0, "资产要求限制不能小于0");
		}
		if (vo.getAssetScaleLimit() != null) {
			AssertUtils.assertTrue(vo.getAssetScaleLimit().compareTo(BigDecimal.ZERO) > 0, "带单规模限制必须大于0");
		}
		if (vo.getProfitSharingRatioLimit() != null) {
			AssertUtils.assertTrue(vo.getProfitSharingRatioLimit().compareTo(BigDecimal.ZERO) >= 0
				&& vo.getProfitSharingRatioLimit().compareTo(BigDecimal.valueOf(100)) <= 0, "分润比例限制必须在0~100之间");
		}

		UpdateWrapper<LeadEntity> updateWrapper = new UpdateWrapper<>();
		BigDecimal assetRequirement = leadEntity.getAssetRequirement();
		if (vo.getAssetRequirementLimit() != null) {
			if (assetRequirement == null || assetRequirement.compareTo(BigDecimal.ZERO) < 0) {
				assetRequirement = DEFAULT_INITIAL_ASSET_REQUIREMENT.min(vo.getAssetRequirementLimit());
			} else if (assetRequirement.compareTo(vo.getAssetRequirementLimit()) > 0) {
				assetRequirement = vo.getAssetRequirementLimit();
			}
		}

		Integer maxSupportCount = leadEntity.getMaxSupportCount();
		if (vo.getMaxSupportCountLimit() != null) {
			if (maxSupportCount == null || maxSupportCount <= 0) {
				maxSupportCount = vo.getMaxSupportCountLimit();
			} else if (maxSupportCount > vo.getMaxSupportCountLimit()) {
				maxSupportCount = vo.getMaxSupportCountLimit();
			}
		}

		BigDecimal profitSharingRatio = leadEntity.getProfitSharingRatio();
		if (vo.getProfitSharingRatioLimit() != null) {
			if (profitSharingRatio == null || profitSharingRatio.compareTo(BigDecimal.ZERO) < 0) {
				profitSharingRatio = DEFAULT_INITIAL_PROFIT_SHARING_RATIO.min(vo.getProfitSharingRatioLimit());
			} else if (profitSharingRatio.compareTo(vo.getProfitSharingRatioLimit()) > 0) {
				profitSharingRatio = vo.getProfitSharingRatioLimit();
			}
		}

		BigDecimal assetScale = leadEntity.getAssetScale();
		if (vo.getAssetScaleLimit() != null) {
			if (assetScale == null || assetScale.compareTo(BigDecimal.ZERO) <= 0) {
				assetScale = vo.getAssetScaleLimit();
			} else if (assetScale.compareTo(vo.getAssetScaleLimit()) > 0) {
				assetScale = vo.getAssetScaleLimit();
			}
		}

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
		AssertUtils.assertTrue(LeadAuditStatusEnum.APPROVED.getValue().equals(param.getAuditStatus())
			|| LeadAuditStatusEnum.REJECTED.getValue().equals(param.getAuditStatus()), "审核状态不合法");
		boolean approved = LeadAuditStatusEnum.APPROVED.getValue().equals(param.getAuditStatus());

		UpdateWrapper<LeadEntity> updateWrapper = new UpdateWrapper<>();
		updateWrapper.set("audit_status", param.getAuditStatus());
		updateWrapper.set("update_time", LocalDateTime.now());
		updateWrapper.set("audit_reason", approved ? "" : param.getAuditReason());
		updateWrapper.set("open_flag", approved ? FlagEnum.TRUE.getValue() : FlagEnum.FALSE.getValue());
		updateWrapper.eq("id", param.getLeadId());
		update(updateWrapper);

		if (approved) {
			if (param.getMaxSupportCountLimit() == null || param.getMaxSupportCountLimit() <= 0) {
				param.setMaxSupportCountLimit(DEFAULT_MAX_SUPPORT_COUNT_LIMIT);
			}
			if (param.getAssetRequirementLimit() == null || param.getAssetRequirementLimit().compareTo(BigDecimal.ZERO) < 0) {
				param.setAssetRequirementLimit(DEFAULT_ASSET_REQUIREMENT_LIMIT);
			}
			if (param.getAssetScaleLimit() == null || param.getAssetScaleLimit().compareTo(BigDecimal.ZERO) <= 0) {
				param.setAssetScaleLimit(DEFAULT_ASSET_SCALE_LIMIT);
			}
			if (param.getProfitSharingRatioLimit() == null || param.getProfitSharingRatioLimit().compareTo(BigDecimal.ZERO) < 0) {
				param.setProfitSharingRatioLimit(DEFAULT_PROFIT_SHARING_RATIO_LIMIT);
			}
			settingLimit(param);
		}

		return true;
	}


	@Override
	public Boolean close(Long id) {
		LeadEntity leadEntity = getById(id);
		AssertUtils.assertTrue(leadEntity != null, "数据不存在");
		AssertUtils.assertTrue(FlagEnum.isTrue(leadEntity.getOpenFlag()), "带单已关闭");

		Integer count = baseMapper.getBagOrderCount(leadEntity.getTradeAccountId());
		AssertUtils.assertTrue(count < 1, "存在持仓订单，请先平仓");

		UpdateWrapper<LeadEntity> updateWrapper = new UpdateWrapper<>();
		updateWrapper.set("open_flag", FlagEnum.FALSE.getValue());
		updateWrapper.set("audit_status", LeadAuditStatusEnum.APPROVED.getValue());
		updateWrapper.set("update_time", LocalDateTime.now());
		updateWrapper.eq("id", id);
		baseMapper.update(null, updateWrapper);

		return true;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Boolean enabled(Long leadId) {
		LeadEntity leadEntity = getById(leadId);
		AssertUtils.assertTrue(leadEntity != null, "数据不存在");
		AssertUtils.assertTrue(FlagEnum.isFalse(leadEntity.getEnabledFlag()), "带单已禁用");
		Integer count = baseMapper.getBagOrderCount(leadEntity.getTradeAccountId());
		AssertUtils.assertTrue(count < 1, "存在持仓订单，请先平仓");

		// Release all active followers cleanly when disabling a lead project
		List<FollowerEntity> activeFollowers = followerService.list(new QueryWrapper<FollowerEntity>()
			.eq("lead_id", leadId)
			.eq("status", FollowerStatusEnum.IN_PROGRESS.getValue()));
		for (FollowerEntity follower : activeFollowers) {
			followerService.close(follower.getId());
		}

		UpdateWrapper<LeadEntity> updateWrapper = new UpdateWrapper<>();
		updateWrapper.set("open_flag", FlagEnum.FALSE.getValue());
		updateWrapper.set("enabled_flag", FlagEnum.TRUE.getValue());
		updateWrapper.set("update_time", LocalDateTime.now());
		updateWrapper.eq("id", leadId);
		baseMapper.update(null, updateWrapper);

		return true;
	}

	@Override
	public Boolean open(Long leadId) {
		LeadEntity leadEntity = getById(leadId);
		AssertUtils.assertTrue(leadEntity != null, "数据不存在");
		AssertUtils.assertTrue(FlagEnum.isTrue(leadEntity.getEnabledFlag()), "带单已启用");

		UpdateWrapper<LeadEntity> updateWrapper = new UpdateWrapper<>();
		updateWrapper.set("enabled_flag", FlagEnum.FALSE.getValue());
		if (LeadAuditStatusEnum.APPROVED.getValue().equals(leadEntity.getAuditStatus())) {
			updateWrapper.set("open_flag", FlagEnum.TRUE.getValue());
		}
		updateWrapper.set("update_time", LocalDateTime.now());
		updateWrapper.eq("id", leadId);
		baseMapper.update(null, updateWrapper);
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
		vo.setBuySell(bagOrderEntity.getBuySell() == TradeDirection.BUY ? TradeDirection.SELL : TradeDirection.BUY);
		vo.setType(OrderType.MARKET_ORDER);
		vo.setOrderVolume(bagOrderEntity.getOrderVolume());
		vo.setMarginType(bagOrderEntity.getMarginType());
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
