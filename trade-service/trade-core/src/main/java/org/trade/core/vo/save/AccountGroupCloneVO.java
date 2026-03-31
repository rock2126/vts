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
package org.trade.core.vo.save;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.trade.core.enums.AccountFundTransfer;
import org.trade.core.enums.OrderMode;
import org.trade.core.enums.UsableAdvanceCharge;
import org.trade.core.serialize.BigDecimalSerialize;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 交易账户组克隆 视图实体类
 *
 * @author trade
 * @since 2024-04-25
 */
@Data
public class AccountGroupCloneVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@NotNull
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主键")
	private Long id;

	/**
	 * 组别
	 */
	@NotBlank
	@Schema(description = "组别")
	private String groupCode;
	/**
	 * 组名称
	 */
	@NotBlank
	@Schema(description = "组名称")
	private String groupName;
	/**
	 * 是否模拟
	 */
	@NotNull
	@Schema(description = "是否模拟")
	private Boolean isSimulate;
	/**
	 * 备注
	 */
	@Schema(description = "备注")
	private String remark;


}
