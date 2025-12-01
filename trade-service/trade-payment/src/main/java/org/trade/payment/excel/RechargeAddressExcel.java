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
package org.trade.payment.excel;


import lombok.Data;

import java.util.Date;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import java.io.Serializable;


/**
 * 用户充值地址表 Excel实体类
 *
 * @author BladeX
 * @since 2024-12-11
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class RechargeAddressExcel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 交易账户ID
	 */
	@ColumnWidth(20)
	@ExcelProperty("交易账户ID")
	private Long tradeAccountId;
	/**
	 * 交易账户组ID
	 */
	@ColumnWidth(20)
	@ExcelProperty("交易账户组ID")
	private Long accountGroupId;
	/**
	 * 链名称标识（扩展字段）
	 */
	@ColumnWidth(20)
	@ExcelProperty("链名称标识（扩展字段）")
	private String chainName;
	/**
	 * 币种标识
	 */
	@ColumnWidth(20)
	@ExcelProperty("币种标识")
	private String symbol;
	/**
	 * 充值二维码地址
	 */
	@ColumnWidth(20)
	@ExcelProperty("充值二维码地址")
	private String qrCode;
	/**
	 * 钱包充值地址
	 */
	@ColumnWidth(20)
	@ExcelProperty("钱包充值地址")
	private String address;
	/**
	 * 是否删除
	 */
	@ColumnWidth(20)
	@ExcelProperty("是否删除")
	private Integer isDeleted;

}
