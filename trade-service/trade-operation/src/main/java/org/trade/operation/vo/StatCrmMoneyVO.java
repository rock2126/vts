package org.trade.operation.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;

/**
 * Created by lwb on 2024/9/1.
 */
@Data
@Schema(description = "crm首页统计", description = "crm首页统计")
public class StatCrmMoneyVO {

	@Schema(description = "注册人数")
	private Integer regUserCount;

	@Schema(description = "入金人数")
	private Integer depositUserCount;

	@Schema(description = "登录活跃")
	private Integer loginUserCount;

	@Schema(description = "交易活跃")
	private Integer activeUserCount;

	@Schema(description = "总入金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal totalAmount;

	@Schema(description = "总出金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal totalWithdraw;

	@Schema(description = "净值")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal netValue;

	@Schema(description = "保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderMargin;

	@Schema(description = "盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;

	@Schema(description = "手续费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal handlingFees;

	@Schema(description = "隔夜利息")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal interestFees;

	@Schema(description = "总余额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal money;

}
