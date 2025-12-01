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
package org.trade.crm.vo.page;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.system.entity.CountryEntity;
import org.springblade.system.entity.User;
import org.trade.crm.entity.ClientEntity;
import org.trade.crm.enums.ClientStatusEnum;
import org.trade.crm.vo.BankCardVO;
import org.trade.crm.vo.KycAuthVO;

import java.util.List;

/**
 * 客户 视图实体类
 *
 * @author trade
 * @since 2024-05-20
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ClientPageVO extends ClientEntity {
	private static final long serialVersionUID = 1L;

	/**
	 * 用户信息
	 */
	@ApiModelProperty(value = "用户信息")
	private User userInfo;

	/**
	 * 国家信息
	 */
	@ApiModelProperty(value = "国家信息")
	private CountryEntity countryInfo;

	/**
	 * 客户交易账户
	 */
	@ApiModelProperty(value = "客户交易账户")
	private List<ClientAccountListVO> accountList;

	/**
	 * KYC认证信息
	 */
	@ApiModelProperty(value = "KYC认证信息")
	private List<KycAuthVO> kycAuth;

	@ApiModelProperty(value = "PASS认证通过，WAIT待审核")
	private ClientStatusEnum status;

	/**
	 * 银行卡认证信息
	 */
	@ApiModelProperty(value = "银行卡认证信息")
	private List<BankCardVO> bankCardAuth;

	@ApiModelProperty(value = "业务线名称")
	private String groupName;
}
