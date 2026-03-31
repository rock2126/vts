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
package org.springblade.system.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.system.entity.AppVersionManagement;
import org.springblade.system.entity.CountryEntity;
import org.springblade.system.enums.AppUpdateSatusEnum;
import org.springblade.system.enums.DevieTypeEnum;

import java.util.Date;


@Data
public class AppVersionManagementVO{
	private static final long serialVersionUID = 1L;

	@Schema(description = "唯一标识")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long id;

	@Schema(description = "应用名称")
	private String name;

	@Schema(description = "平台")
	private String platform;

	@Schema(description = "版本号")
	private String versionNumber;

	@Schema(description = "渠道号")
	private String channelNumber;

	@Schema(description = "设备类型 (ios, android)")
	private DevieTypeEnum device;

	@Schema(description = "更新状态（1: 强制更新, 2: 更新提示, 3: 不提示更新）")
	private AppUpdateSatusEnum status;

	@Schema(description = "更新内容")
	private String updateContent;

	@Schema(description = "下载地址")
	private String downloadUrl;

	@Schema(description = "屏蔽地区（省市编号）")
	private String blockedRegions;

	@Schema(description = "屏蔽地区（省市中文）")
	private String blockedRegionsName;

	@Schema(description = "AB面控制开关（false: 关, true: 开）")
	private Boolean abControl;

	@Schema(description = "备注")
	private String remark;

	@Schema(description = "创建时间")
	private Date createTime;

	@Schema(description = "更新时间")
	private Date updateTime;

	@Schema(description = "创建用户")
	private String createdUser;

	@Schema(description = "更新用户")
	private String updatedUser;

}
