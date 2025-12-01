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
package org.trade.agent.dto;

import io.swagger.annotations.ApiModelProperty;
import org.trade.agent.entity.SettingsEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.agent.enums.LevelTypeEnum;
import org.trade.agent.enums.SettlementAccountEnum;
import org.trade.agent.enums.WithdrawAuditModeEnum;
import org.trade.agent.enums.WithdrawFrequencyEnum;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * 代理商设置表 数据传输对象实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SettingsDTO extends SettingsEntity {
	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "等级模式列表",hidden = true)
	private List<LevelConfigDTO> levelConfigDTOList;


	@ApiModelProperty(value = "多层级模式列表")
	@NotNull(message = "{param.not_null}")
	private List<CommonMultiLevelConfigDTO> commonMultiLevelConfigDTOList;

	/**
	 * 代理商等级模式 (0: 单等级, 1: 多等级)
	 */
	@ApiModelProperty(value = "代理商等级模式")
	@NotNull(message = "{param.not_null}")
	private LevelTypeEnum levelMode;

	/**
	 * 结算到账账户 (0: MT账户, 1: 平台钱包)
	 */
	@ApiModelProperty(value = "结算到账账户 (MT: MT账户, PLATFORM: 平台钱包)")
	@NotNull(message = "{param.not_null}")
	private SettlementAccountEnum settlementAccount;
	/**
	 * 提现频率 (0: 一天一次, 1: 一周一次, 2: 每月一次)
	 */
	@ApiModelProperty(value = "提现频率 (DAYONE: 一天一次, WEEKONE一周一次, MONTHONE 每月一次)")
	@NotNull(message = "{param.not_null}")
	private WithdrawFrequencyEnum withdrawFrequency;
	/**
	 * 提现审核模式 (0: 自动审核, 1: 手动审核)
	 */
	@ApiModelProperty(value = "提现审核模式 (AUTOAUDIT: 自动审核, MANUALAUDIT: 手动审核)")
	@NotNull(message = "{param.not_null}")
	private WithdrawAuditModeEnum withdrawAuditMode;
	/**
	 * 自动审核最大金额
	 */
	@ApiModelProperty(value = "自动审核最大金额")
	private BigDecimal maxAutoAuditAmount;
	/**
	 * 最低提现金额
	 */
	@ApiModelProperty(value = "最低提现金额")
	@NotNull(message = "{param.not_null}")
	private BigDecimal minWithdrawAmount;

}
