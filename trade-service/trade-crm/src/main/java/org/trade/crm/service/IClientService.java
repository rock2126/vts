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
import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.RequestBody;
import org.trade.core.vo.AccountGroupVO;
import org.trade.crm.entity.ClientEntity;
import org.trade.crm.vo.UserDetailVO;
import org.trade.crm.vo.save.*;
import org.trade.crm.vo.detail.ClientDetailVO;
import org.trade.crm.vo.detail.ClientUserVO;
import org.trade.crm.vo.page.ClientPageVO;
import org.trade.crm.vo.search.ClientSearchVO;

import javax.validation.Valid;
import java.util.List;

/**
 * 客户 服务类
 *
 * @author trade
 * @since 2024-05-20
 */
public interface IClientService extends IService<ClientEntity> {

	/**
	 * 客户用户信息
	 * @param id
	 * @return
	 */
	ClientUserVO clientUser(Long id);

	/**
	 * 详情
	 * @param clientId
	 * @return
	 */
	ClientDetailVO detail(Long clientId);

	/**
	 * 保存
	 * @param clientSaveVO
	 * @return
	 */
	String clientSave(ClientSaveVO clientSaveVO);

	/**
	 * 修改
	 * @param clientUpdateVO
	 * @return
	 */
	Boolean clientUpdate(ClientUpdateVO clientUpdateVO);

	/**
	 * 删除
	 * @param ids
	 * @return
	 */
	Boolean clientDelete(String ids);

	/**
	 * 客户交易账户组
	 * @param isSimulate
	 * @return
	 */
	List<AccountGroupVO> clientAccountGroup(Boolean isSimulate);

	/**
	 * 客户交易账户组
	 * @param clientId
	 * @param isSimulate
	 * @return
	 */
	List<AccountGroupVO> clientAccountGroup(Long clientId, Boolean isSimulate);

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param clientSearch
	 * @return
	 */
	IPage<ClientPageVO> selectClientPage(IPage<ClientPageVO> page, ClientSearchVO clientSearch);

	/**
	 * 客户用户-绑定手机号
	 * @param clientPhoneBindVO
	 * @return
	 */
	Boolean bindPhone(ClientPhoneBindVO clientPhoneBindVO);

	/**
	 * 客户用户-绑定邮箱
	 * @param clientEmailBindVO
	 * @return
	 */
	Boolean bindEmail(ClientEmailBindVO clientEmailBindVO);

	/**
	 * 客户用户-更换手机号
	 * @param clientPhoneEditVO
	 * @return
	 */
	Boolean editPhone(ClientPhoneEditVO clientPhoneEditVO);

	/**
	 * 客户用户-更换邮箱
	 * @param clientEmailEditVO
	 * @return
	 */
	Boolean editEmail(ClientEmailEditVO clientEmailEditVO);

	ClientEntity getClientInfo(Long clientId);

	R<UserDetailVO> getUserDetailList(List<Long> userIdList);

	Boolean getUserKycFlag(Long userId);
}
