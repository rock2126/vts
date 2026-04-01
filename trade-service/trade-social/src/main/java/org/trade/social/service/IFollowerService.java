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
package org.trade.social.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.trade.social.entity.FollowerEntity;
import org.trade.social.excel.FollowerExcel;
import org.trade.social.vo.FollowerVO;
import org.trade.social.vo.admin.SocialHistoryUserVO;
import org.trade.social.vo.admin.SocialInProgressUserVO;
import org.trade.social.vo.detail.FollowerHistoryOrderVO;
import org.trade.social.vo.save.FollowerSaveVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 跟单人 服务类
 *
 * @author BladeX
 * @since 2024-07-15
 */
public interface IFollowerService extends IService<FollowerEntity> {
	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param follower
	 * @return
	 */
	IPage<FollowerVO> selectFollowerPage(IPage<FollowerVO> page, FollowerVO follower);


	/**
	 * 导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<FollowerExcel> exportFollower(Wrapper<FollowerEntity> queryWrapper);

	/**
	 * 创建跟单人
	 *
	 * @param vo
	 * @return
	 */
	Long create(FollowerSaveVO vo);

	/**
	 * 关闭跟单
	 *
	 * @param id 跟单人Id
	 * @return
	 */

	Boolean close(Long id);


	/**
	 * 根据带单人Id获取进行中跟单人数量
	 *
	 * @param leadId 带单人Id
	 * @return
	 */
	long getInProgressFollowerNumber(Long leadId);

	/**
	 * 根据带单人Id获取跟单人总数
	 *
	 * @param leadId 带单人Id
	 * @return
	 */
	long getFollowerTotal(Long leadId);

	/**
	 * 根据带单人Id当前资产管理规模
	 *
	 * @param leadId
	 * @return
	 */
	BigDecimal getAssetScaleTotal(Long leadId);

	/**
	 * 根据带单人Id获取跟单人
	 *
	 * @param leadId 带单人Id
	 * @return
	 */
	List<org.trade.social.vo.detail.FollowerVO> listFollower(IPage page, Long leadId);

	/**
	 * 根据交易账户Id和带单人Id找到带单人
	 *
	 * @param tradeAccountId
	 * @param leadId
	 * @return
	 */
	FollowerEntity getByTradeAccountIdAndLeadId(Long tradeAccountId, Long leadId);

	List<SocialInProgressUserVO> listFollowInProgressUser(Long leadId);

	List<SocialHistoryUserVO> listFollowHistoryUser(Long leadId);

	/**
	 * 自动平仓
	 *
	 * @param followerId
	 * @return
	 */
	Boolean autoClosePosition(Long followerId);

}
