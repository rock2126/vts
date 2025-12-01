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
package org.trade.agent.excel;


import lombok.Data;

import java.util.Date;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import java.io.Serializable;


/**
 * 客户端表 Excel实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class ClientExcel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 客户端id
	 */
	@ColumnWidth(20)
	@ExcelProperty("客户端id")
	private String clientId;
	/**
	 * 客户端密钥
	 */
	@ColumnWidth(20)
	@ExcelProperty("客户端密钥")
	private String clientSecret;
	/**
	 * 资源集合
	 */
	@ColumnWidth(20)
	@ExcelProperty("资源集合")
	private String resourceIds;
	/**
	 * 授权范围
	 */
	@ColumnWidth(20)
	@ExcelProperty("授权范围")
	private String scope;
	/**
	 * 授权类型
	 */
	@ColumnWidth(20)
	@ExcelProperty("授权类型")
	private String authorizedGrantTypes;
	/**
	 * 回调地址
	 */
	@ColumnWidth(20)
	@ExcelProperty("回调地址")
	private String webServerRedirectUri;
	/**
	 * 权限
	 */
	@ColumnWidth(20)
	@ExcelProperty("权限")
	private String authorities;
	/**
	 * 令牌过期秒数
	 */
	@ColumnWidth(20)
	@ExcelProperty("令牌过期秒数")
	private Integer accessTokenValidity;
	/**
	 * 刷新令牌过期秒数
	 */
	@ColumnWidth(20)
	@ExcelProperty("刷新令牌过期秒数")
	private Integer refreshTokenValidity;
	/**
	 * 附加说明
	 */
	@ColumnWidth(20)
	@ExcelProperty("附加说明")
	private String additionalInformation;
	/**
	 * 自动授权
	 */
	@ColumnWidth(20)
	@ExcelProperty("自动授权")
	private String autoapprove;
	/**
	 * 是否已删除
	 */
	@ColumnWidth(20)
	@ExcelProperty("是否已删除")
	private Integer isDeleted;

}
