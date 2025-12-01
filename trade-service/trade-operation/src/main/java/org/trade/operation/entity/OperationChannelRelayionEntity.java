package org.trade.operation.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;


@Data
@TableName("operation_channel_relayion")
@ApiModel(value = "渠道关系表", description = "渠道关系表")
public class OperationChannelRelayionEntity {

	@ApiModelProperty(value = "用户ID")
	private Long clientId;

	@ApiModelProperty(value = "渠道ID")
	private Long channelId;

	@ApiModelProperty(value = "渠道名称")
	private String channelName;

	@ApiModelProperty(value = "创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

}
