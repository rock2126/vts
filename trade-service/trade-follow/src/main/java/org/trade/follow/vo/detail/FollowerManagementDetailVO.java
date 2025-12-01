package org.trade.follow.vo.detail;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class FollowerManagementDetailVO implements Serializable {

	@ApiModelProperty(value = "跟单人Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long followerId;
	@ApiModelProperty(value = "全部跟单保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradeAmountTotal;
	@ApiModelProperty(value = "账户总资产")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal accountMoney;
	@ApiModelProperty(value = "累计盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profitTotal;
	@ApiModelProperty(value = "净盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal netProfitLoss;
	@ApiModelProperty(value = "交易账户Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;
	@ApiModelProperty(value = "状态：10=进行中  20=已结束")
	private String status;

}
