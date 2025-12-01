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
import lombok.Data;
import org.trade.agent.enums.LevelTypeEnum;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 代理商用户 数据传输对象实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
public class AgentAddDTO {
	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "用户Uid")
	@NotNull(message = "{param.not_null}")
	private Long userUid;

	@ApiModelProperty(value = "代理等级ID",hidden = true)
	private Long levelId;

	@ApiModelProperty(value = "代理商等级模式",hidden = true)
	private LevelTypeEnum levelMode;

	@NotNull(message = "{param.not_null}")
	@ApiModelProperty(value = "多层级列表")
	private List<MultiLevelConfigDTO> multiLevelConfigDTOList;

}
