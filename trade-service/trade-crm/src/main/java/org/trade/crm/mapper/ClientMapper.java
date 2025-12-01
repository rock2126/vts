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
import org.trade.core.vo.AccountGroupVO;
import org.trade.crm.entity.ClientEntity;
import org.trade.crm.vo.page.ClientPageVO;
import org.trade.crm.vo.search.ClientSearchVO;

import java.util.List;

/**
 * 客户 Mapper 接口
 *
 * @author trade
 * @since 2024-05-20
 */
public interface ClientMapper extends BaseMapper<ClientEntity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param clientSearch
	 * @param operationId
	 * @return
	 */
	List<ClientPageVO> selectClientPage(IPage page, ClientSearchVO clientSearch, Long operationId);

	/**
	 * 客户交易账户组
	 * @param clientId
	 * @param isSimulate
	 * @return
	 */
	List<AccountGroupVO> clientAccountGroup(Long clientId, Boolean isSimulate);


	List<AccountGroupVO> clientAccountGroupByUserType(Long clientId, Boolean isSimulate);

}
