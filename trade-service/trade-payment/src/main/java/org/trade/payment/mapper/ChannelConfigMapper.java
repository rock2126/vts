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
package org.trade.payment.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.trade.payment.dto.ChannelConfigSearchDTO;
import org.trade.payment.dto.PaymentMethodDTO;
import org.trade.payment.entity.ChannelConfigEntity;
import org.trade.payment.excel.ChannelConfigExcel;
import org.trade.payment.vo.ChannelConfigPageVO;
import org.trade.payment.vo.PaymentMethodVO;

import java.util.List;

/**
 * 渠道管理配置表 Mapper 接口
 *
 * @author sam
 * @since 2024-12-10
 */
public interface ChannelConfigMapper extends BaseMapper<ChannelConfigEntity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param channelConfigSearchDTO
	 * @return
	 */
	List<ChannelConfigPageVO> selectChannelConfigPage(IPage page, @Param("dto") ChannelConfigSearchDTO channelConfigSearchDTO);


	/**
	 * 获取导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<ChannelConfigExcel> exportChannelConfig(@Param("ew") Wrapper<ChannelConfigEntity> queryWrapper);

	IPage<PaymentMethodVO> fundsMethodPageList(IPage<PaymentMethodVO> page, @Param("dto") PaymentMethodDTO paymentMethodDTO);
}
