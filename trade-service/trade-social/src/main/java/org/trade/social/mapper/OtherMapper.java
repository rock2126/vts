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

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.trade.core.entity.AccountGroupEntity;
import org.trade.core.entity.BagOrderEntity;
import org.trade.core.entity.OrdersEntity;

import java.util.List;
import java.util.Set;

/**
 * 跟单用户配置 Mapper 接口
 *
 * @author BladeX
 * @since 2024-07-15
 */
public interface OtherMapper extends BaseMapper {

	List<AccountGroupEntity> listAccountGroupByIds(@Param("ids") Set<Long> ids);

	AccountGroupEntity getAccountGroupById(Long id);


	OrdersEntity getByOrderId(Long id);

	BagOrderEntity getBagOrderById(@Param("id") Long id);
}
