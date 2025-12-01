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
package org.trade.core.vo;

import io.swagger.annotations.ApiModelProperty;
import org.trade.core.entity.AccountGroupSymbolsEntity;
import org.springblade.core.tool.node.INode;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.core.entity.SymbolConfEntity;
import org.trade.core.entity.SymbolsEntity;

/**
 * 交易账户组关联产品 视图实体类
 *
 * @author trade
 * @since 2024-04-25
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AccountGroupSymbolsVO extends AccountGroupSymbolsEntity {
	private static final long serialVersionUID = 1L;

	/**
	 * 配置信息
	 */
	@ApiModelProperty(value = "主键")
	private SymbolConfEntity symbolConf;

}
