package org.springblade.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 深度信息 DTO
 *
 * @author trade
 * @since 2024-05-11
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DepthDataDTO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 价格
	 */
	private BigDecimal price;

	/**
	 * 数量
	 */
	private BigDecimal amount;
}
