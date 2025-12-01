package org.trade.operation.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by lwb on 2024/9/29.
 */
@Data
@ApiModel(value = "用户渠道OV", description = "用户渠道OV")
public class StatCrmClientGroup {

	@ApiModelProperty(value = "id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long id;

	@ApiModelProperty(value = "组名称")
	private String groupName;

	@ApiModelProperty(value = "识别码")
	private String code;

	@ApiModelProperty(value = "渠道ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long channelId;
}
