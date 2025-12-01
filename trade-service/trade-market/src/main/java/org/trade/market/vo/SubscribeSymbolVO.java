package org.trade.market.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel(value = "订阅交易品种", description = "订阅交易品种")
public class SubscribeSymbolVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 行情源
	 */
	@ApiModelProperty(value = "行情源")
	private String datasource;

	/**
	 * 行情源 - 订阅交易品种
	 */
	@ApiModelProperty(value = "行情源-订阅交易品种")
	private String subSymbol;

	/**
	 * 行情源 - 对应订阅别名
	 */
	@ApiModelProperty(value = "行情源-对应订阅别名")
	private String subAlias;

	/**
	 * 交易品种 - 对应行情源别名
	 */
	@ApiModelProperty(value = "交易品种-对应行情源别名")
	private String dsAlias;

	/**
	 * 交易品种 - 交易品种
	 */
	@ApiModelProperty(value = "交易品种-交易品种")
	private String symbol;

	/**
	 * 交易品种文件夹路径
	 */
	@ApiModelProperty(value = "交易品种文件夹路径")
	private String symbolPath;


}
