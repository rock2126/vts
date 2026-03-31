package org.trade.follow.vo.detail;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;

@Data
public class FollowerInProgressBagVO {

	@Schema(description = "项目名称")
	private String projectName;
	@Schema(description = "账户组")
	private String groupName;

	@Schema(description = "头像")
	private String imageUrl;

	@Schema(description = "净利润")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal netProfitAndLoss;

	@Schema(description = "跟单金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal followAmount;


	@Schema(description = "账户保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradeAmountTotal;


	@Schema(description = "已实现盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profitLoss;

	@Schema(description = "分润金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profitSharingAmount;

	@Schema(description = "跟单人Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long followerId;

	@Schema(description = "跟单人交易账户Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;

	@Schema(description = "带单人Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long leadId;
}
