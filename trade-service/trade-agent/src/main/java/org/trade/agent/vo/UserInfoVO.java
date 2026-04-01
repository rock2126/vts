package org.trade.agent.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.agent.entity.UsersEntity;

@Data
@EqualsAndHashCode(callSuper = false)
public class UserInfoVO extends UsersEntity {

	@Schema(description = "代理等级序号")
	private Integer levelIndex;
}
