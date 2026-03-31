package org.trade.activity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

@Data
public class MyActivityListDTO {

	@Schema(description = "true进行中，false已结束,空为全部")
	private Boolean status;

	@Schema(description = "用户ID",hidden = true)
	private Long userId;

	@Schema(description = "结束时间",hidden = true)
	private Date endTime;
}
