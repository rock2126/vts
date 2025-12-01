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
package org.springblade.system.excel;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import java.io.Serializable;


/**
 * 国家 Excel实体类
 *
 * @author BladeX
 * @since 2024-07-05
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class CountryExcel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ColumnWidth(20)
	@JsonSerialize(using = ToStringSerializer.class)
	@ExcelProperty("国家数字代码")
	private Long id;
	/**
	 * 缩码
	 */
	@ColumnWidth(20)
	@ExcelProperty("缩码")
	private String abbr;
	/**
	 * 国家(地区)名(英文)
	 */
	@ColumnWidth(20)
	@ExcelProperty("国家(地区)名(英文)")
	private String nameEn;
	/**
	 * 国家(地区)名(简体)
	 */
	@ColumnWidth(20)
	@ExcelProperty("国家(地区)名(简体)")
	private String nameCn;
	/**
	 * 国家(地区)名(繁体)
	 */
	@ColumnWidth(20)
	@ExcelProperty("国家(地区)名(繁体)")
	private String nameTw;
	/**
	 * 国际电话区号
	 */
	@ColumnWidth(20)
	@ExcelProperty("国际电话区号")
	private String areaCode;
	/**
	 * 排序
	 */
	@ColumnWidth(20)
	@ExcelProperty("排序")
	private Integer sort;
	/**
	 * 备注
	 */
	@ColumnWidth(20)
	@ExcelProperty("备注")
	private String remark;

}
