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
package org.trade.follow.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import org.trade.follow.entity.LeadEntity;
import org.trade.follow.vo.LeadVO;
import org.trade.follow.excel.LeadExcel;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.trade.follow.vo.admin.AuditParam;
import org.trade.follow.vo.admin.LeadProjectQuery;
import org.trade.follow.vo.admin.LeadProjectSettingVO;
import org.trade.follow.vo.admin.LeadProjectVO;
import org.trade.follow.vo.detail.*;
import org.trade.follow.vo.save.LeadSaveVO;
import org.trade.follow.vo.save.LeadSettingVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 带单人 服务类
 *
 * @author BladeX
 * @since 2024-07-15
 */
public interface ILeadService extends IService<LeadEntity> {
	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param lead
	 * @return
	 */
	IPage<LeadVO> selectLeadPage(IPage<LeadVO> page, LeadVO lead);


	/**
	 * 导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<LeadExcel> exportLead(Wrapper<LeadEntity> queryWrapper);

	/**
	 * 创建带单人
	 *
	 * @param vo
	 * @return
	 */
	Boolean create(LeadSaveVO vo);

	/**
	 * 设置带单人配置
	 *
	 * @param vo
	 * @return
	 */
	Boolean setting(LeadSettingVO vo);

	/**
	 * 设置带单人配置
	 *
	 * @param vo
	 * @return
	 */
	Boolean settingLimit(LeadProjectSettingVO vo);

	/**
	 * 关闭带单
	 *
	 * @param id
	 * @return
	 */
	Boolean close(Long id);

	/**
	 * 禁用带单
	 *
	 * @param leadId
	 * @return
	 */
	Boolean enabled(Long leadId);

	/**
	 * 启用带单
	 *
	 * @param leadId
	 * @return
	 */
	Boolean open(Long leadId);

	/**
	 * 是否有平仓订单
	 *
	 * @param id
	 * @return
	 */
	Boolean getLeadBagOrder(Long id);

	/**
	 * 自动平仓
	 *
	 * @param leadId
	 * @return
	 */
	Boolean autoClosePosition(Long leadId);

	/**
	 * 获取持仓订单数量
	 *
	 * @param tradeAccountId
	 * @return
	 */
	Integer getBagOrderCount(Long tradeAccountId);

	/**
	 * 获取交易账户余额
	 *
	 * @param tradeAccountId 交易账户Id
	 * @param clientId       客户端Id
	 * @param accountGroupId 交易账户组Id
	 * @return
	 */
	BigDecimal getAccountMoney(Long tradeAccountId, Long clientId, Long accountGroupId);

	/**
	 * 获取交易账户信息
	 *
	 * @param tradeAccountId 交易账户Id
	 * @param clientId       客户端Id
	 * @param accountGroupId 交易账户组Id
	 * @return
	 */
	TradeAccountVO getTradeAccount(Long tradeAccountId, Long clientId, Long accountGroupId);

	/**
	 * 是否带单人
	 *
	 * @param leadId
	 * @param tradeAccountId
	 * @return
	 */
	boolean isLead(Long leadId, Long tradeAccountId);

	/**
	 * 获取带单人
	 *
	 * @param tradeAccountId
	 * @return
	 */
	LeadEntity getByTradeAccountId(Long tradeAccountId);

	IPage<LeadProjectVO> listLeadProject(IPage page, LeadProjectQuery query);

	boolean audit(AuditParam param);

}
