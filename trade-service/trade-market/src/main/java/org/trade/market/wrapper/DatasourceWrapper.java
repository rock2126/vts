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
import org.trade.market.entity.DatasourceEntity;
import org.trade.market.vo.DatasourceVO;
import java.util.Objects;

/**
 * 行情源配置 包装类,返回视图层所需的字段
 *
 * @author BladeX
 * @since 2025-03-31
 */
public class DatasourceWrapper extends BaseEntityWrapper<DatasourceEntity, DatasourceVO>  {

	public static DatasourceWrapper build() {
		return new DatasourceWrapper();
 	}

	@Override
	public DatasourceVO entityVO(DatasourceEntity datasource) {
		DatasourceVO datasourceVO = Objects.requireNonNull(BeanUtil.copy(datasource, DatasourceVO.class));

		//User createUser = UserCache.getUser(datasource.getCreateUser());
		//User updateUser = UserCache.getUser(datasource.getUpdateUser());
		//datasourceVO.setCreateUserName(createUser.getName());
		//datasourceVO.setUpdateUserName(updateUser.getName());

		return datasourceVO;
	}


}
