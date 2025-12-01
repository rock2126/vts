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
package org.trade.follow.excel;


import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import java.io.Serializable;


/**
 * 带单人 Excel实体类
 *
 * @author BladeX
 * @since 2024-07-15
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class LeadExcel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 客户端id
	 */
	@ColumnWidth(20)
	@ExcelProperty("客户端id")
	private Long clientId;
	/**
	 * 交易账户组Id
	 */
	@ColumnWidth(20)
	@ExcelProperty("交易账户组Id")
	private Long accountGroupId;
	/**
	 * 交易账户Id
	 */
	@ColumnWidth(20)
	@ExcelProperty("交易账户Id")
	private Long accountId;
	/**
	 * 项目名称
	 */
	@ColumnWidth(20)
	@ExcelProperty("项目名称")
	private String projectName;
	/**
	 * 描述
	 */
	@ColumnWidth(20)
	@ExcelProperty("描述")
	private String desc;
	/**
	 * 合约证明
	 */
	@ColumnWidth(20)
	@ExcelProperty("合约证明")
	private String contractProof;
	/**
	 * 头像
	 */
	@ColumnWidth(20)
	@ExcelProperty("头像")
	private String imageUrl;
	/**
	 * 审核状态：0待审核  1=已审核 2=审核拒绝
	 */
	@ColumnWidth(20)
	@ExcelProperty("审核状态：0待审核  1=已审核 2=审核拒绝")
	private Integer auditStatus;
	/**
	 * 利润分成比例
	 */
	@ColumnWidth(20)
	@ExcelProperty("利润分成比例")
	private BigDecimal profitSharingRatio;
	/**
	 * 标签
	 */
	@ColumnWidth(20)
	@ExcelProperty("标签")
	private String tags;
	/**
	 * 资产要求
	 */
	@ColumnWidth(20)
	@ExcelProperty("资产要求")
	private Long assetRequirement;
	/**
	 * 最大支持人数
	 */
	@ColumnWidth(20)
	@ExcelProperty("最大支持人数")
	private Integer maxSupportCount;
	/**
	 * 资产规模
	 */
	@ColumnWidth(20)
	@ExcelProperty("资产规模")
	private Long assetScale;
	/**
	 * 是否开启带单：1=开启 0=关闭
	 */
	@ColumnWidth(20)
	@ExcelProperty("是否开启带单：1=开启 0=关闭")
	private Integer openFlag;
	/**
	 * 利润分成比例限制
	 */
	@ColumnWidth(20)
	@ExcelProperty("利润分成比例限制")
	private BigDecimal profitSharingRatioLimit;
	/**
	 * 最大支持人数限制
	 */
	@ColumnWidth(20)
	@ExcelProperty("最大支持人数限制")
	private Integer maxSupportCountLimit;
	/**
	 * 资产要求限制
	 */
	@ColumnWidth(20)
	@ExcelProperty("资产要求限制")
	private Long assetRequirementLimit;
	/**
	 * 资产规模限制
	 */
	@ColumnWidth(20)
	@ExcelProperty("资产规模限制")
	private Long assetScaleLimit;
	/**
	 * 创建时间
	 */
	@ColumnWidth(20)
	@ExcelProperty("创建时间")
	private Date createDatetime;
	/**
	 * 更新时间
	 */
	@ColumnWidth(20)
	@ExcelProperty("更新时间")
	private Date updateDatetime;

}
