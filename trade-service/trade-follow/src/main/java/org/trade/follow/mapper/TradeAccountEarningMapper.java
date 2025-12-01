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
package org.trade.follow.mapper;

import org.trade.follow.entity.TradeAccountEarningEntity;
import org.trade.follow.vo.TradeAccountEarningVO;
import org.trade.follow.excel.TradeAccountEarningExcel;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 交易账户收益率 Mapper 接口
 *
 * @author BladeX
 * @since 2024-07-22
 */
public interface TradeAccountEarningMapper extends BaseMapper<TradeAccountEarningEntity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param tradeAccountEarning
	 * @return
	 */
	List<TradeAccountEarningVO> selectTradeAccountEarningPage(IPage page, TradeAccountEarningVO tradeAccountEarning);


	/**
	 * 获取导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<TradeAccountEarningExcel> exportTradeAccountEarning(@Param("ew") Wrapper<TradeAccountEarningEntity> queryWrapper);

}
