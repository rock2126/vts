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
package org.springblade.plugin.license.excel;


import lombok.Data;

import java.util.Date;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import java.io.Serializable;


/**
 * 官网留言咨询 Excel实体类
 *
 * @author BladeX
 * @since 2025-05-22
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class WebsiteConsultExcel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 姓
	 */
	@ColumnWidth(20)
	@ExcelProperty("姓")
	private String surname;
	/**
	 * 名
	 */
	@ColumnWidth(20)
	@ExcelProperty("名")
	private String name;
	/**
	 * 邮箱
	 */
	@ColumnWidth(20)
	@ExcelProperty("邮箱")
	private String email;
	/**
	 * 手机
	 */
	@ColumnWidth(20)
	@ExcelProperty("手机")
	private String phone;
	/**
	 * 公司
	 */
	@ColumnWidth(20)
	@ExcelProperty("公司")
	private String company;
	/**
	 * 咨询内容
	 */
	@ColumnWidth(20)
	@ExcelProperty("咨询内容")
	private String consultation;
	/**
	 * 请求IP
	 */
	@ColumnWidth(20)
	@ExcelProperty("请求IP")
	private String ip;

}
