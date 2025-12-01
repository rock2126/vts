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
package org.trade.crm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.trade.crm.dto.ManagerDTO;
import org.trade.crm.entity.ManagerEntity;
import org.trade.crm.vo.search.ManagerSearchVO;

import java.util.List;

/**
 * 经理用户 Mapper 接口
 *
 * @author trade
 * @since 2024-05-19
 */
public interface ManagerMapper extends BaseMapper<ManagerEntity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param managerSearch
	 * @return
	 */
	List<ManagerDTO> selectManagerPage(IPage page, ManagerSearchVO managerSearch);

	/**
	 * managerId 是否有操作 clientId 的权限
	 * @param clientId
	 * @param managerId
	 * @return
	 */
	Integer operateAuth(Long clientId, Long managerId);
}
