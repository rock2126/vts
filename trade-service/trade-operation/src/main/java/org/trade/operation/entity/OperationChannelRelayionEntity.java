package org.trade.operation.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;


@Data
@TableName("operation_channel_relayion")
@Schema(description = "渠道关系表", description = "渠道关系表")
public class OperationChannelRelayionEntity {

	@Schema(description = "用户ID")
	private Long clientId;

	@Schema(description = "渠道ID")
	private Long channelId;

	@Schema(description = "渠道名称")
	private String channelName;

	@Schema(description = "创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

}
