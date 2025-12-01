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

import org.trade.core.entity.BagOrderEntity;
import org.trade.follow.entity.FollowerEntity;
import org.trade.follow.vo.FollowerVO;
import org.trade.follow.excel.FollowerExcel;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.trade.follow.vo.admin.FollowHistoryUserVO;
import org.trade.follow.vo.admin.FollowInProgressUserVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 跟单人 Mapper 接口
 *
 * @author BladeX
 * @since 2024-07-15
 */
public interface FollowerMapper extends BaseMapper<FollowerEntity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param follower
	 * @return
	 */
	List<FollowerVO> selectFollowerPage(IPage page, FollowerVO follower);


	/**
	 * 获取导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<FollowerExcel> exportFollower(@Param("ew") Wrapper<FollowerEntity> queryWrapper);

	BigDecimal getAccountMoney(@Param("accountId") Long accountId, @Param("clientId") Long clientId, @Param("accountGroupId") Long accountGroupId);


	List<org.trade.follow.vo.detail.FollowerVO> listFollower(IPage page,@Param("leadId") Long leadId);

	BigDecimal getAccountMoneyTotal(@Param("leadId") Long leadId);

	List<FollowInProgressUserVO> listFollowInProgressUser(Long leadId);

	List<FollowHistoryUserVO> listFollowHistoryUser(Long leadId);

	List<BagOrderEntity> listBagOrderList(Long tradeAccountId);
}
