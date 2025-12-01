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
package org.trade.core.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.trade.core.entity.AccountGroupEntity;
import org.trade.core.entity.SymbolConfEntity;
import org.trade.core.vo.AccountGroupVO;
import org.trade.core.vo.save.AccountGroupCloneVO;

/**
 * 交易账户组 服务类
 *
 * @author trade
 * @since 2024-04-25
 */
public interface IAccountGroupService extends IService<AccountGroupEntity> {

	/**
	 * 获取账户组信息
	 * @param accountGroupId
	 * @return
	 */
	AccountGroupEntity getAccountGroup(Long accountGroupId);

	/**
	 * 获取账户交易品种信息
	 * @param accountGroupId
	 * @param symbol
	 * @return
	 */
	SymbolConfEntity getSymbolConf(Long accountGroupId, String symbol);

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param accountGroup
	 * @return
	 */
	IPage<AccountGroupVO> selectAccountGroupPage(IPage<AccountGroupVO> page, AccountGroupVO accountGroup);

	/**
	 * 删除账户组和配置
	 * @param id
	 * @return
	 */
	Boolean deleteGroupAndConf(Long id);

	/**
	 * 账户组克隆
	 * @param accountGroupClone
	 * @return
	 */
	Boolean accountGroupClone(AccountGroupCloneVO accountGroupClone);
}
