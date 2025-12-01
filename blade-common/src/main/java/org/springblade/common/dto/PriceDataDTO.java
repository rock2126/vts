package org.springblade.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 报价信息 DTO
 *
 * @author trade
 * @since 2024-05-11
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PriceDataDTO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 时间
	 */
	private Long id;

	/**
	 * Ask价格
	 */
	private BigDecimal sell;

	/**
	 * Ask数量
	 */
	private BigDecimal sellSize;

	/**
	 * Bid价格
	 */
	private BigDecimal buy;

	/**
	 * Bid数量
	 */
	private BigDecimal buySize;
}
