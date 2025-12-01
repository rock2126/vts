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
import org.trade.market.entity.DatasourceSubAliasEntity;
import org.trade.market.vo.DatasourceSubAliasVO;
import java.util.Objects;

/**
 * 行情源订阅别名 包装类,返回视图层所需的字段
 *
 * @author BladeX
 * @since 2025-04-01
 */
public class DatasourceSubAliasWrapper extends BaseEntityWrapper<DatasourceSubAliasEntity, DatasourceSubAliasVO>  {

	public static DatasourceSubAliasWrapper build() {
		return new DatasourceSubAliasWrapper();
 	}

	@Override
	public DatasourceSubAliasVO entityVO(DatasourceSubAliasEntity datasourceSubAlias) {
		DatasourceSubAliasVO datasourceSubAliasVO = Objects.requireNonNull(BeanUtil.copy(datasourceSubAlias, DatasourceSubAliasVO.class));

		//User createUser = UserCache.getUser(datasourceSubAlias.getCreateUser());
		//User updateUser = UserCache.getUser(datasourceSubAlias.getUpdateUser());
		//datasourceSubAliasVO.setCreateUserName(createUser.getName());
		//datasourceSubAliasVO.setUpdateUserName(updateUser.getName());

		return datasourceSubAliasVO;
	}


}
