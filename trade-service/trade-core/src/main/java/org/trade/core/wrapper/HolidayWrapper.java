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
package org.trade.core.wrapper;

import org.springblade.core.mp.support.BaseEntityWrapper;
import org.springblade.core.tool.utils.BeanUtil;
import org.trade.core.entity.HolidayEntity;
import org.trade.core.vo.HolidayVO;
import java.util.Objects;

/**
 * 假期日历 包装类,返回视图层所需的字段
 *
 * @author trade
 * @since 2024-04-24
 */
public class HolidayWrapper extends BaseEntityWrapper<HolidayEntity, HolidayVO>  {

	public static HolidayWrapper build() {
		return new HolidayWrapper();
 	}

	@Override
	public HolidayVO entityVO(HolidayEntity holiday) {
		HolidayVO holidayVO = Objects.requireNonNull(BeanUtil.copy(holiday, HolidayVO.class));

		//User createUser = UserCache.getUser(holiday.getCreateUser());
		//User updateUser = UserCache.getUser(holiday.getUpdateUser());
		//holidayVO.setCreateUserName(createUser.getName());
		//holidayVO.setUpdateUserName(updateUser.getName());

		return holidayVO;
	}


}
