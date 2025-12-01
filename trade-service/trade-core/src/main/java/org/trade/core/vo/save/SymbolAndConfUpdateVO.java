package org.trade.core.vo.save;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.core.enums.*;
import org.trade.core.serialize.BigDecimalSerialize;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@ApiModel(value = "修改品种", description = "修改品种 ")
public class SymbolAndConfUpdateVO implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 品种主键
	 */
	@NotNull(message = "{param.not_null}")
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "品种主键")
	private Long id;
	/**
	 * 品种名称
	 */
	@ApiModelProperty(value = "品种名称", required = true)
	private String symbol;
	/**
	 * 别名
	 */
	@ApiModelProperty(value = "别名")
	private String alias;
	/**
	 * 品种组ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "品种组ID")
	private Long symbolGroupId;
	/**
	 * 订阅Symbol
	 */
	@ApiModelProperty(value = "订阅Symbol")
	private String subSymbol;
	/**
	 * 分类
	 */
	@ApiModelProperty(value = "分类")
	private String classify;
	/**
	 * 品种小数位
	 */
	@ApiModelProperty(value = "品种小数位")
	private Integer symbolDecimal;
	/**
	 * 图标
	 */
	@ApiModelProperty(value = "图标")
	private String imgUrl;
	/**
	 * 状态
	 */
	@ApiModelProperty(value = "状态")
	private UsableStatus status;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;

	/******************************** 配置表 ********************************/

	/**
	 * 常规-市场深度
	 */
	@ApiModelProperty(value = "常规-市场深度")
	private Integer depthOfMarket;
	/**
	 * 常规-点差配置（JSON）
	 */
	@ApiModelProperty(value = "常规-点差配置（JSON）")
	private String spreadConf;
	/**
	 * 货币-基础货币
	 */
	@ApiModelProperty(value = "货币-基础货币")
	private String baseCurrency;
	/**
	 * 货币-基础货币小数位
	 */
	@ApiModelProperty(value = "货币-基础货币小数位")
	private Integer baseCurrencyDecimal;
	/**
	 * 货币-盈利货币
	 */
	@ApiModelProperty(value = "货币-盈利货币")
	private String profitCurrency;
	/**
	 * 货币-盈利货币小数位
	 */
	@ApiModelProperty(value = "货币-盈利货币小数位")
	private Integer profitCurrencyDecimal;
	/**
	 * 货币-预付款货币
	 */
	@ApiModelProperty(value = "货币-预付款货币")
	private String prepaymentCurrency;
	/**
	 * 货币-预付款货币小数位
	 */
	@ApiModelProperty(value = "货币-预付款货币小数位")
	private Integer prepaymentCurrencyDecimal;
	/**
	 * 交易-合约大小
	 */
	@ApiModelProperty(value = "交易-合约大小")
	private Integer contractSize;
	/**
	 * 交易-计算类型
	 */
	@ApiModelProperty(value = "交易-计算类型")
	private SymbolCalculationType calculationType;
	/**
	 * 交易-报价大小
	 */
	@ApiModelProperty(value = "交易-报价大小")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal quotationSize;
	/**
	 * 交易-交易许可
	 */
	@ApiModelProperty(value = "交易-交易许可")
	private TradeLicense tradeLicense;
	/**
	 * 交易-订单类型
	 */
	@ApiModelProperty(value = "交易-订单类型")
	private String orderType;
	/**
	 * 交易-交易方向
	 */
	@ApiModelProperty(value = "交易-交易方向")
	private TradeDirection tradeBuySell;
	/**
	 * 交易-GTC
	 */
	@ApiModelProperty(value = "交易-GTC")
	private SymbolGTC gtc;
	/**
	 * 交易-限价和停损级别
	 */
	@ApiModelProperty(value = "交易-限价和停损级别")
	private Integer limitStopLevel;
	/**
	 * 交易-最高报价延迟
	 */
	@ApiModelProperty(value = "交易-最高报价延迟")
	private Integer quotationDelay;
	/**
	 * 交易量-最小单量
	 */
	@ApiModelProperty(value = "交易量-最小单量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal minTrade;
	/**
	 * 交易量-最大单量
	 */
	@ApiModelProperty(value = "交易量-最大单量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal maxTrade;
	/**
	 * 交易量-步长
	 */
	@ApiModelProperty(value = "交易量-步长")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradeStep;
	/**
	 * 交易量-限制
	 */
	@ApiModelProperty(value = "交易量-限制")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradeLimit;
	/**
	 * 交易量-最大名义价值
	 */
	@ApiModelProperty(value = "交易量-最大名义价值")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal nominalValue;
	/**
	 * 预付款配置（JSON）
	 */
	@ApiModelProperty(value = "预付款配置（JSON）")
	private String prepaymentConf;
	/**
	 * 启用库存费
	 */
	@ApiModelProperty(value = "启用库存费")
	private Boolean enableHoldingCost;
	/**
	 * 库存费配置（JSON）
	 */
	@ApiModelProperty(value = "库存费配置（JSON）")
	private String holdingCostConf;
	/**
	 * 交易时间（JSON）
	 */
	@ApiModelProperty(value = "交易时间（JSON）")
	private String tradeTimeConf;
	/**
	 * 报价配置（JSON）
	 */
	@ApiModelProperty(value = "报价配置（JSON）")
	private String quotationConf;
	/**
	 * 手续费配置（JSON）
	 */
	@ApiModelProperty(value = "手续费配置（JSON）")
	private String transactionFeeConf;
}
