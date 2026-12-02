package org.springblade.common.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 品种深度 DTO
 *
 * @author trade
 * @since 2024-05-11
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SymbolDepthDTO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 时间
	 */
	private Long ts;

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
	 * Ask深度
	 */
	private List<DepthDataDTO> asks;

	/**
	 * Bid深度
	 */
	private List<DepthDataDTO> bids;
}
