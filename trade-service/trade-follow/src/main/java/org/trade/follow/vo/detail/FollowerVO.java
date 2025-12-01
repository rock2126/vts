package org.trade.follow.vo.detail;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class FollowerVO implements Serializable {

	@ApiModelProperty(value = "交易账户Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;
	@ApiModelProperty(value = "收益总额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profitTotal;

	@ApiModelProperty(value = "跟单金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal money;
	@ApiModelProperty(value = "跟随天数")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long followerDays;


}
