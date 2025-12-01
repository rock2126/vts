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

import org.trade.payment.dto.DepositFillOrderSearchDTO;
import org.trade.payment.entity.DepositFillOrderEntity;
import org.trade.payment.vo.DepositFillOrderPageVO;
import org.trade.payment.excel.DepositFillOrderExcel;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 入金补单表 Mapper 接口
 *
 * @author sam
 * @since 2024-12-12
 */
public interface DepositFillOrderMapper extends BaseMapper<DepositFillOrderEntity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param depositFillOrderSearchDTO
	 * @return
	 */
	List<DepositFillOrderPageVO> selectDepositFillOrderPage(IPage page, @Param("dto") DepositFillOrderSearchDTO depositFillOrderSearchDTO);


	/**
	 * 获取导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<DepositFillOrderExcel> exportDepositFillOrder(@Param("ew") Wrapper<DepositFillOrderEntity> queryWrapper);

}
