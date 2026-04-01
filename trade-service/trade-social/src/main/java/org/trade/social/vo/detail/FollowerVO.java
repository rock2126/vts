package org.trade.social.vo.detail;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class FollowerVO implements Serializable {

	@Schema(description = "交易账户Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;
	@Schema(description = "收益总额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profitTotal;

	@Schema(description = "跟单金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal money;
	@Schema(description = "跟随天数")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long followerDays;


}
