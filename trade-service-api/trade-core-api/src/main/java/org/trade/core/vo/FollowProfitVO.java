package org.trade.core.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Schema(description = "跟单分润", description = "跟单分润 ")
public class FollowProfitVO implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 带单账号ID
	 */
	@NotNull
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "带单账号ID", requiredMode = Schema.RequiredMode.REQUIRED)
	private Long leadAccountId;

	/**
	 * 跟单账号ID
	 */
	@NotNull
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "跟单账号ID", requiredMode = Schema.RequiredMode.REQUIRED)
	private Long followAccountId;

	/**
	 * 跟单分润金额
	 */
	@NotNull
	@Schema(description = "跟单分润金额", requiredMode = Schema.RequiredMode.REQUIRED)
	private BigDecimal profitMoney;

	/**
	 * 备注
	 */
	@Schema(description = "备注")
	private String remark;
}
