package org.trade.follow.vo.detail;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.core.enums.MarginType;
import org.trade.core.enums.OrderMode;
import org.trade.core.enums.TradeDirection;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class LeadBagOrderVO implements Serializable {

	@ApiModelProperty(value = "带单Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long leadOrderId;

	@ApiModelProperty(value = "交易品种")
	private String symbol;

	@ApiModelProperty(value = "带单人Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long leadId;
	@ApiModelProperty(value = "交易账户Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;
	@ApiModelProperty(value = "分组名称")
	private String groupName;
	@ApiModelProperty(value = "组别")
	private String groupCode;
	@ApiModelProperty(value = "项目名称")
	private String projectName;

	/**
	 * 订单保证金
	 */
	@ApiModelProperty(value = "订单保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderMargin;

	@ApiModelProperty(value = "开仓均价")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal startPrice;
	/**
	 * 订单数量
	 */
	@ApiModelProperty(value = "订单数量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderVolume;
	/**
	 * 盈亏
	 */
	@ApiModelProperty(value = "盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;
	/**
	 * 杠杆倍数
	 */
	@ApiModelProperty(value = "杠杆倍数")
	private Integer leverageMultiple;
	/**
	 * 手续费
	 */
	@ApiModelProperty(value = "手续费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal handlingFees;
	/**
	 * 库存费
	 */
	@ApiModelProperty(value = "库存费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal interestFees;
	/**
	 * 平仓价格
	 */
	@ApiModelProperty(value = "平仓价格")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal closePrice;
	/**
	 * 止盈
	 */
	@TableField(fill = FieldFill.INSERT_UPDATE)
	@ApiModelProperty(value = "止盈")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal takeProfit;
	/**
	 * 止损
	 */
	@TableField(fill = FieldFill.INSERT_UPDATE)
	@ApiModelProperty(value = "止损")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal stopLoss;
	/**
	 * 订单基础保证金
	 */
	@ApiModelProperty(value = "订单基础保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderBaseMargin;
	/**
	 * 订单模式
	 */
	@ApiModelProperty(value = "订单模式")
	private String mode;
	/**
	 * 订单方向
	 */
	@ApiModelProperty(value = "订单方向")
	private String buySell;
	/**
	 * 保证金类型
	 */
	@ApiModelProperty(value = "保证金类型")
	private String marginType;

	/**
	 * 配置
	 */
	@ApiModelProperty(value = "配置")
	private String conf;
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
	 * 品种配置ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "品种组配置ID")
	private Long symbolConfId;
	/**
	 * 数据源code
	 */
	@ApiModelProperty(value = "数据源code")
	private String dataSourceCode;
	/**
	 * 数据源Symbol
	 */
	@ApiModelProperty(value = "数据源Symbol")
	private String dataSourceSymbol;
	/**
	 * 品种小数位
	 */
	@ApiModelProperty(value = "品种小数位")
	private Integer symbolDecimal;
	/**
	 * 分类
	 */
	@ApiModelProperty(value = "分类")
	private String classify;
	/**
	 * 图标
	 */
	@ApiModelProperty(value = "图标")
	private String imgUrl;


	@ApiModelProperty(value = "跟单人数")
	private Integer followerNumber;

	@ApiModelProperty(value = "创建时间")
	private LocalDateTime createTime;

}
