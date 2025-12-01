package org.trade.follow.vo.detail;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class FollowerManagementVO implements Serializable {

	@ApiModelProperty(value = "跟单人Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long followerId;

	@ApiModelProperty(value = "项目名称")
	private String projectName;
	@ApiModelProperty(value = "头像")
	private String imageUrl;
	@ApiModelProperty(value = "分组名称")
	private String groupName;
	@ApiModelProperty(value = "账户保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradeAmountTotal;
	@ApiModelProperty(value = "账户余额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal accountMoney;

	@ApiModelProperty(value = "累计盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profitTotal;

	@ApiModelProperty(value = "净盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal netProfitLoss;

	@ApiModelProperty(value = "交易账户Id")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private Long tradeAccountId;

}
