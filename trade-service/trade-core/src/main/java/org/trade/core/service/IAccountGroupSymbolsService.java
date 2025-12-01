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
import org.trade.core.entity.AccountGroupSymbolsEntity;
import org.trade.core.vo.AccountGroupSymbolsVO;
import org.trade.core.vo.save.AccountGroupSymbolConfSaveVO;

/**
 * 交易账户组关联产品 服务类
 *
 * @author trade
 * @since 2024-04-25
 */
public interface IAccountGroupSymbolsService extends IService<AccountGroupSymbolsEntity> {

	/**
	 * 交易账户组关联产品配置 修改
	 * @param accountGroupSymbolConfSave
	 * @return
	 */
	Boolean confEdit(AccountGroupSymbolConfSaveVO accountGroupSymbolConfSave);

	/**
	 * 清理并更新交易品种配置
	 */
	void clearOrUpdateRedisSymbolConf();

	/**
	 * 更新交易品种配置
	 */
	void updateRedisSymbolConf();

	/**
	 * 账户组品种配置
	 *
	 * @param page
	 * @param accountGroupSymbols
	 * @return
	 */
	IPage<AccountGroupSymbolsVO> selectAccountGroupSymbolsPage(IPage<AccountGroupSymbolsVO> page, AccountGroupSymbolsVO accountGroupSymbols);

}
