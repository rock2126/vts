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
package org.trade.payment.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.trade.payment.dto.*;
import org.trade.payment.entity.ChannelConfigEntity;
import org.trade.payment.excel.ChannelConfigExcel;
import org.trade.payment.vo.*;

import java.util.List;

/**
 * 渠道管理配置表 服务类
 *
 * @author sam
 * @since 2024-12-10
 */
public interface IChannelConfigService extends IService<ChannelConfigEntity> {
	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param channelConfig
	 * @return
	 */
	IPage<ChannelConfigPageVO> selectChannelConfigPage(IPage<ChannelConfigPageVO> page, ChannelConfigSearchDTO channelConfig);


	/**
	 * 导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<ChannelConfigExcel> exportChannelConfig(Wrapper<ChannelConfigEntity> queryWrapper);

	/**
	 * 支付方式列表
	 * @return
	 */
	List<PaymentTypeVO> paymentTypeList(Integer fundsType);

	List<PaymentTypeVO> withdrawalTypeList();

	Boolean saveChannelConfig(ChannelConfigAddDTO channelConfigAddDTO);

	Boolean updateChannelConfig(ChannelConfigUpdateDTO channelConfigUpdateDTO);

	IPage<PaymentMethodVO> fundsMethodPageList(IPage<PaymentMethodVO> page, PaymentMethodDTO paymentMethodDTO);

	Boolean updateStatus(ChannelStatusUpdateDTO channelStatusUpdateDTO);
}
