package org.trade.follow.vo.save;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class FollowerSaveVO implements Serializable {

	@ApiModelProperty(value = "带单人Id")
	@NotNull(message = "带单人不能为空")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long leadId;

	/**
	 * 客户Id
	 */
	@ApiModelProperty(value = "客户Id")
	@NotNull(message = "客户Id不能为空")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long clientId;
	/**
	 * 交易分组Id
	 */
	@ApiModelProperty(value = "交易账户分组Id")
	@NotNull(message = "交易账户分组Id不能为空")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long accountGroupId;
	/**
	 * 交易账户Id
	 */
	@NotNull(message = "交易账户Id不能为空")
	@ApiModelProperty(value = "交易账户Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long accountId;


	@ApiModelProperty(value = "保证金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal guaranteedAmount;


	@ApiModelProperty(value = "保证金额比例")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal guaranteedAmountRatio;


	@ApiModelProperty(value = "止盈比例")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profitRatio;

	@ApiModelProperty(value = "止损比例")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal stopLossRatio;

	@ApiModelProperty(value = "类型：10 表示固定金额，20 表示固定比例")
	@NotBlank(message = "类型不能为空")
	private String type;

}
