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
package org.trade.agent.wrapper;

import org.springblade.core.mp.support.BaseEntityWrapper;
import org.springblade.core.tool.utils.BeanUtil;
import org.trade.agent.entity.AgentTradeRecordsEntity;
import org.trade.agent.vo.TradeRecordsVO;
import java.util.Objects;

/**
 * 交易记录表 包装类,返回视图层所需的字段
 *
 * @author BladeX
 * @since 2025-04-09
 */
public class TradeRecordsWrapper extends BaseEntityWrapper<AgentTradeRecordsEntity, TradeRecordsVO>  {

	public static TradeRecordsWrapper build() {
		return new TradeRecordsWrapper();
 	}

	@Override
	public TradeRecordsVO entityVO(AgentTradeRecordsEntity tradeRecords) {
		TradeRecordsVO tradeRecordsVO = Objects.requireNonNull(BeanUtil.copy(tradeRecords, TradeRecordsVO.class));

		//User createUser = UserCache.getUser(tradeRecords.getCreateUser());
		//User updateUser = UserCache.getUser(tradeRecords.getUpdateUser());
		//tradeRecordsVO.setCreateUserName(createUser.getName());
		//tradeRecordsVO.setUpdateUserName(updateUser.getName());

		return tradeRecordsVO;
	}


}
