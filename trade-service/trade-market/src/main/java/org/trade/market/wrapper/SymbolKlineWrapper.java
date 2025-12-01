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
package org.trade.market.wrapper;

import org.springblade.core.mp.support.BaseEntityWrapper;
import org.springblade.core.tool.utils.BeanUtil;
import org.trade.market.entity.SymbolKlineEntity;
import org.trade.market.vo.SymbolKlineVO;
import java.util.Objects;

/**
 * 产品K线数据 包装类,返回视图层所需的字段
 *
 * @author wynn
 * @since 2025-05-15
 */
public class SymbolKlineWrapper extends BaseEntityWrapper<SymbolKlineEntity, SymbolKlineVO>  {

	public static SymbolKlineWrapper build() {
		return new SymbolKlineWrapper();
 	}

	@Override
	public SymbolKlineVO entityVO(SymbolKlineEntity symbolKline) {
		SymbolKlineVO symbolKlineVO = Objects.requireNonNull(BeanUtil.copy(symbolKline, SymbolKlineVO.class));

		//User createUser = UserCache.getUser(symbolKline.getCreateUser());
		//User updateUser = UserCache.getUser(symbolKline.getUpdateUser());
		//symbolKlineVO.setCreateUserName(createUser.getName());
		//symbolKlineVO.setUpdateUserName(updateUser.getName());

		return symbolKlineVO;
	}


}
