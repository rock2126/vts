package org.trade.follow.vo.detail;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class FollowerManagementDetailVO implements Serializable {

	@Schema(description = "跟单人Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long followerId;
	@Schema(description = "全部跟单保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradeAmountTotal;
	@Schema(description = "账户总资产")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal accountMoney;
	@Schema(description = "累计盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profitTotal;
	@Schema(description = "净盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal netProfitLoss;
	@Schema(description = "交易账户Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;
	@Schema(description = "状态：10=进行中  20=已结束")
	private String status;

}
