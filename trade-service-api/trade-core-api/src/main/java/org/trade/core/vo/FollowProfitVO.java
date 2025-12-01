package org.trade.core.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@ApiModel(value = "跟单分润", description = "跟单分润 ")
public class FollowProfitVO implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 带单账号ID
	 */
	@NotNull
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "带单账号ID", required = true)
	private Long leadAccountId;

	/**
	 * 跟单账号ID
	 */
	@NotNull
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "跟单账号ID", required = true)
	private Long followAccountId;

	/**
	 * 跟单分润金额
	 */
	@NotNull
	@ApiModelProperty(value = "跟单分润金额", required = true)
	private BigDecimal profitMoney;

	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;
}
