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
package org.trade.crm.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import org.springblade.system.entity.User;
import org.trade.crm.entity.ManagerEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.crm.enums.GoogleEnum;
import org.trade.crm.enums.UsableStatus;

import java.util.Date;

/**
 * 经理用户 数据传输对象实体类
 *
 * @author trade
 * @since 2024-05-19
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ManagerDTO extends User {
	private static final long serialVersionUID = 1L;

	/**
	 * 角色别名
	 */
	@ApiModelProperty(value = "角色别名")
	private String roleAlias;

	/**
	 * 主键
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	private Long id;


	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "用户ID")
	private Long userId;

	/**
	 * 密码
	 */
	@JsonIgnore
	@ApiModelProperty(value = "密码")
	private String password;
	/**
	 * 客户组
	 */
	@ApiModelProperty(value = "客户组")
	private String clientGroup;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;

	@ApiModelProperty(value = "IP白名单")
	private String ipWhitelist;

	@ApiModelProperty(value = "谷歌验证状态")
	private Integer googleStatus;

}
