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
package org.trade.agent.mapper;

import org.trade.agent.entity.AgentTradeSymbolGroupEntity;
import org.trade.agent.vo.AgentTradeSymbolGroupVO;
import org.trade.agent.excel.TradeSymbolGroupExcel;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 交易品种组 Mapper 接口
 *
 * @author BladeX
 * @since 2025-04-09
 */
public interface TradeSymbolGroupMapper extends BaseMapper<AgentTradeSymbolGroupEntity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param tradeSymbolGroup
	 * @return
	 */
	List<AgentTradeSymbolGroupVO> selectTradeSymbolGroupPage(IPage page, AgentTradeSymbolGroupVO tradeSymbolGroup);


	/**
	 * 获取导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<TradeSymbolGroupExcel> exportTradeSymbolGroup(@Param("ew") Wrapper<AgentTradeSymbolGroupEntity> queryWrapper);

	List<AgentTradeSymbolGroupEntity> selectByParentId(@Param("parentId") Long parentId);
}
