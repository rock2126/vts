package org.trade.social.vo.admin;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;

@Data
public class SocialInProgressUserVO {
	@Schema(description = "跟单人uuid")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long followerId;
	@Schema(description = "交易账户Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;
	@Schema(description = "类型 10=固定金额 20=固定比例")
	private Integer type;
	@Schema(description = "账户余额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal money;
	@Schema(description = "净盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal netProfitAndLoss;


	@Schema(description = "已实现盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profitLoss;

	@Schema(description = "分润金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profitSharingAmount;
	@Schema(description = "跟单天数")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long followerDays;
}
