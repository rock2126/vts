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
 * 代理商用户 Excel实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class UsersExcel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 等级模式ID
	 */
	@ColumnWidth(20)
	@ExcelProperty("等级模式ID")
	private Long levelId;
	/**
	 * 用户类型(1普通用户，2代理商)
	 */
	@ColumnWidth(20)
	@ExcelProperty("用户类型(1普通用户，2代理商)")
	private Integer userType;
	/**
	 * 所属代理商ID
	 */
	@ColumnWidth(20)
	@ExcelProperty("所属代理商ID")
	private Long agentId;
	/**
	 * 账号
	 */
	@ColumnWidth(20)
	@ExcelProperty("账号")
	private String userUid;
	/**
	 * 密码
	 */
	@ColumnWidth(20)
	@ExcelProperty("密码")
	private String password;
	/**
	 * 姓名
	 */
	@ColumnWidth(20)
	@ExcelProperty("姓名")
	private String userName;
	/**
	 * 邮箱
	 */
	@ColumnWidth(20)
	@ExcelProperty("邮箱")
	private String email;
	/**
	 * 手机号码区域代码
	 */
	@ColumnWidth(20)
	@ExcelProperty("手机号码区域代码")
	private String phoneAreaCode;
	/**
	 * 手机
	 */
	@ColumnWidth(20)
	@ExcelProperty("手机")
	private String phone;
	/**
	 * 钱包余额
	 */
	@ColumnWidth(20)
	@ExcelProperty("钱包余额")
	private Long money;
	/**
	 * 是否已删除
	 */
	@ColumnWidth(20)
	@ExcelProperty("是否已删除")
	private Integer isDeleted;

}
