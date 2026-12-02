package org.springblade.common.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 品种价格 DTO
 *
 * @author trade
 * @since 2024-05-11
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SymbolPriceDTO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 行情源
	 */
	private String quoteSourceCode;

	/**
	 * 交易品种
	 */
	private String symbol;

	/**
	 * 账户组id
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	private Long accountGroupId;

	/**
	 * 价格信息
	 */
	private PriceDataDTO priceData;
}
