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
package org.trade.crm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.base.BaseService;
import org.trade.crm.entity.ClientGroupEntity;
import org.trade.crm.vo.ClientGroupVO;
import org.trade.crm.vo.detail.ClientGroupDetailVO;

/**
 * 客户用户组 服务类
 *
 * @author trade
 * @since 2024-05-20
 */
public interface IClientGroupService extends BaseService<ClientGroupEntity> {
	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param clientGroup
	 * @return
	 */
	IPage<ClientGroupVO> selectClientGroupPage(IPage<ClientGroupVO> page, ClientGroupVO clientGroup);

	/**
	 * 根据 code 查询客户组信息
	 * @param code
	 * @return
	 */
	ClientGroupDetailVO getByCode(String code);

}
