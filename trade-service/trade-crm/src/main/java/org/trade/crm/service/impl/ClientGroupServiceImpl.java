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
package org.trade.crm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.base.BaseServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.trade.crm.entity.ClientGroupEntity;
import org.trade.crm.mapper.ClientGroupMapper;
import org.trade.crm.service.IClientGroupService;
import org.trade.crm.vo.ClientGroupVO;
import org.trade.crm.vo.detail.ClientGroupDetailVO;

import javax.management.Query;

/**
 * 客户用户组 服务实现类
 *
 * @author trade
 * @since 2024-05-20
 */
@Service
public class ClientGroupServiceImpl extends BaseServiceImpl<ClientGroupMapper, ClientGroupEntity> implements IClientGroupService {

	@Override
	public IPage<ClientGroupVO> selectClientGroupPage(IPage<ClientGroupVO> page, ClientGroupVO clientGroup) {
		return page.setRecords(baseMapper.selectClientGroupPage(page, clientGroup));
	}

	@Override
	public ClientGroupDetailVO getByCode(String code) {
		QueryWrapper<ClientGroupEntity> clientGroupQy = new QueryWrapper<>();
		clientGroupQy.eq("code", code);
		ClientGroupEntity clientGroup = super.getOne(clientGroupQy);
		ClientGroupDetailVO clientGroupDetail = new ClientGroupDetailVO();
		if (clientGroup != null) BeanUtils.copyProperties(clientGroup, clientGroupDetail);
		return clientGroupDetail;
	}

}
