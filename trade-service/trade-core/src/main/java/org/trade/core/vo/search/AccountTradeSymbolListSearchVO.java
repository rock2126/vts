package org.trade.core.vo.search;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 账户交易品种搜索对象
 *
 * @author trade
 * @since 2024-04-24
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "账户交易品种搜索对象", description = "账户交易品种搜索对象")
public class AccountTradeSymbolListSearchVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 交易账户ID
	 */
	@NotNull(message = "{param.not_null}")
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "交易账户ID")
	private Long accountId;

	/**
	 * 交易品种
	 */
	@Schema(description = "交易品种")
	private String symbol;

	/**
	 * 交易品种路径
	 */
	@Schema(description = "交易品种路径")
	private String symbolPath;

	/**
	 * 交易品种分类
	 */
	@Schema(description = "交易品种分类")
	private String classify;
}
