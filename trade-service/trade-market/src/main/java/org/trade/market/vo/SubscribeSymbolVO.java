package org.trade.market.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "订阅交易品种")
public class SubscribeSymbolVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 行情源
	 */
	@Schema(description = "行情源")
	private String quoteSourceCode;

	/**
	 * 行情源 - 订阅交易品种
	 */
	@Schema(description = "行情源-订阅交易品种")
	private String subSymbol;

	/**
	 * 行情源 - 对应订阅别名
	 */
	@Schema(description = "行情源-对应订阅别名")
	private String subAlias;

	/**
	 * 交易品种 - 对应行情源别名
	 */
	@Schema(description = "交易品种-对应行情源别名")
	private String quoteSourceAlias;

	/**
	 * 交易品种 - 交易品种
	 */
	@Schema(description = "交易品种-交易品种")
	private String symbol;

	/**
	 * 交易品种文件夹路径
	 */
	@Schema(description = "交易品种文件夹路径")
	private String symbolPath;

	/** 行情源或平台品种上已显式指定合约名，自动匹配不得覆盖。 */
	private Boolean explicitMapping;

}
