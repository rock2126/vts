package org.trade.activity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class MyActivityListDTO {

	@ApiModelProperty(value = "true进行中，false已结束,空为全部")
	private Boolean status;

	@ApiModelProperty(value = "用户ID",hidden = true)
	private Long userId;

	@ApiModelProperty(value = "结束时间",hidden = true)
	private Date endTime;
}
