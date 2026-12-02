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
import org.trade.market.entity.QuoteSourceSubAliasEntity;
import org.trade.market.vo.QuoteSourceSubAliasVO;
import java.util.Objects;

/**
 * 行情源订阅别名 包装类,返回视图层所需的字段
 *
 * @author BladeX
 * @since 2025-04-01
 */
public class QuoteSourceSubAliasWrapper extends BaseEntityWrapper<QuoteSourceSubAliasEntity, QuoteSourceSubAliasVO>  {

	public static QuoteSourceSubAliasWrapper build() {
		return new QuoteSourceSubAliasWrapper();
 	}

	@Override
	public QuoteSourceSubAliasVO entityVO(QuoteSourceSubAliasEntity quoteSourceSubAlias) {
		QuoteSourceSubAliasVO quoteSourceSubAliasVO = Objects.requireNonNull(BeanUtil.copy(quoteSourceSubAlias, QuoteSourceSubAliasVO.class));

		//User createUser = UserCache.getUser(quoteSourceSubAlias.getCreateUser());
		//User updateUser = UserCache.getUser(quoteSourceSubAlias.getUpdateUser());
		//quoteSourceSubAliasVO.setCreateUserName(createUser.getName());
		//quoteSourceSubAliasVO.setUpdateUserName(updateUser.getName());

		return quoteSourceSubAliasVO;
	}


}
