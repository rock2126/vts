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
import org.trade.crm.entity.BankCardEntity;
import org.trade.crm.vo.BankCardVO;
import org.trade.crm.vo.ExamineVO;

/**
 * 银行卡 服务类
 *
 * @author trade
 * @since 2024-05-11
 */
public interface IBankCardService extends IService<BankCardEntity> {

	/**
	 * 审核
	 * @param examineVO
	 * @return
	 */
	Boolean examine(ExamineVO examineVO);

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param bankCard
	 * @return
	 */
	IPage<BankCardVO> selectBankCardPage(IPage<BankCardVO> page, BankCardVO bankCard);

}
