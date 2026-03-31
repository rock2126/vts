package org.trade.follow.vo.detail;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class FollowerManagementVO implements Serializable {

	@Schema(description = "跟单人Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long followerId;

	@Schema(description = "项目名称")
	private String projectName;
	@Schema(description = "头像")
	private String imageUrl;
	@Schema(description = "分组名称")
	private String groupName;
	@Schema(description = "账户保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradeAmountTotal;
	@Schema(description = "账户余额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal accountMoney;

	@Schema(description = "累计盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profitTotal;

	@Schema(description = "净盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal netProfitLoss;

	@Schema(description = "交易账户Id")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private Long tradeAccountId;

}
