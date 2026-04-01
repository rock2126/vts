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
package org.trade.social.wrapper;

import org.springblade.core.mp.support.BaseEntityWrapper;
import org.springblade.core.tool.utils.BeanUtil;
import org.trade.social.entity.ProfitSharingRecordEntity;
import org.trade.social.vo.LeadProfitDistributionVO;
import java.util.Objects;

/**
 * 分润表 包装类,返回视图层所需的字段
 *
 * @author BladeX
 * @since 2024-07-15
 */
public class LeadProfitDistributionWrapper extends BaseEntityWrapper<ProfitSharingRecordEntity, LeadProfitDistributionVO>  {

	public static LeadProfitDistributionWrapper build() {
		return new LeadProfitDistributionWrapper();
 	}

	@Override
	public LeadProfitDistributionVO entityVO(ProfitSharingRecordEntity leadProfitDistribution) {
		LeadProfitDistributionVO leadProfitDistributionVO = Objects.requireNonNull(BeanUtil.copy(leadProfitDistribution, LeadProfitDistributionVO.class));

		//User createUser = UserCache.getUser(leadProfitDistribution.getCreateUser());
		//User updateUser = UserCache.getUser(leadProfitDistribution.getUpdateUser());
		//leadProfitDistributionVO.setCreateUserName(createUser.getName());
		//leadProfitDistributionVO.setUpdateUserName(updateUser.getName());

		return leadProfitDistributionVO;
	}


}
