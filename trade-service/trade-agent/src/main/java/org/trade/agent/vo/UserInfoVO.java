package org.trade.agent.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.agent.entity.UsersEntity;

@Data
public class UserInfoVO extends UsersEntity {

	@ApiModelProperty(value = "代理等级序号")
	private Integer levelIndex;
}
