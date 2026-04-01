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
package org.trade.social.mapper;

import org.trade.social.entity.FollowerOrdersEntity;
import org.trade.social.vo.FollowerOrdersVO;
import org.trade.social.excel.FollowerOrdersExcel;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.trade.social.vo.detail.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 跟单人订单 Mapper 接口
 *
 * @author BladeX
 * @since 2024-07-15
 */
public interface FollowerOrdersMapper extends BaseMapper<FollowerOrdersEntity> {


	List<FollowerBagOrderVO> listBagOrders(IPage page, @Param("query") FollowerBagOrderQuery query);

	List<ProfitSharingDetailVO> listProfitSharingDetail(IPage page, @Param("leadId") Long leadId, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

	List<FollowerHistoryOrderVO> listHistoryOrders(IPage page, @Param("query") FollowerHistoryOrderQuery query);
}
