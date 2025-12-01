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
package org.springblade.plugin.message.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.plugin.message.entity.MessageSendRecordsEntity;
import org.springblade.plugin.message.enums.MessageStatusEnum;
import org.springblade.plugin.message.enums.RecipientTypeEnum;

import java.io.Serializable;
import java.util.Date;


@Data
@ApiModel(value = "MessageSendRecordsVO对象", description = "发送站内信")
public class MessageSendRecordsVO extends MessageSendRecordsEntity {

	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "操作人")
	private String account;


}
