package org.trade.operation.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Created by lwb on 2024/9/29.
 */
@Data
@Schema(description = "用户渠道OV", description = "用户渠道OV")
public class StatCrmClientGroup {

	@Schema(description = "id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long id;

	@Schema(description = "组名称")
	private String groupName;

	@Schema(description = "识别码")
	private String code;

	@Schema(description = "渠道ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long channelId;
}
