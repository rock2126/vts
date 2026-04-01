package org.trade.social.vo.detail;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class FollowerEndVO {

	@Schema(description = "项目名称")
	private String projectName;
	@Schema(description = "头像")
	private String imageUrl;

	@Schema(description = "净利润")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal netProfitAndLoss;

	@Schema(description = "已实现盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profitLoss;

	@Schema(description = "跟单金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal followAmount;

	@Schema(description = "跟随天数")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long followerDays;

	@Schema(description = "跟随开始时间")
	private LocalDateTime followerStartTime;
	@Schema(description = "跟随结束时间")
	private LocalDateTime followerEndTime;

	@Schema(description = "分润金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profitSharingAmount;
	@Schema(description = "跟单人Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long followerId;
	@Schema(description = "带单人Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long leadId;
	@Schema(description = "交易账户Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;
}
