package org.trade.operation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.core.enums.*;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Created by lwb on 2024/8/30.
 */
@Data
@TableName("trade_orders")
@ApiModel(value = "委托单", description = "委托单")
public class TradeOrdersEntity {

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "交易账户ID")
	private Long tradeAccountId;

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "账号ID")
	private Long clientId;

	@ApiModelProperty(value = "用户组名称")
	private String groupName;

	@ApiModelProperty(value = "账户名")
	private String name;

	@ApiModelProperty(value = "持仓ID")
	private String bagOrderIds;

	@ApiModelProperty(value = "用户分组ID")
	private String accountGroupId;

	@ApiModelProperty(value = "执行订单ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long executeOrderId;

	@ApiModelProperty(value = "交易品种")
	private String symbol;

	@ApiModelProperty(value = "订单模式")
	private OrderMode mode;

	@ApiModelProperty(value = "订单方向")
	private TradeDirection buySell;

	@ApiModelProperty(value = "订单类型")
	private OrderType type;

	@ApiModelProperty(value = "保证金类型")
	private MarginType marginType;

	@ApiModelProperty(value = "订单保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderMargin;

	@ApiModelProperty(value = "订单数量/手数")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderVolume;

	@ApiModelProperty(value = "成交量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradingVolume;

	@ApiModelProperty(value = "止盈")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal takeProfit;

	@ApiModelProperty(value = "止损")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal stopLoss;

	@ApiModelProperty(value = "杠杆倍数")
	private Integer leverageMultiple;

	@ApiModelProperty(value = "成交价格")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradePrice;

	@ApiModelProperty(value = "限价价格/挂单价")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal limitPrice;

	@ApiModelProperty(value = "手续费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal handlingFees;

	@ApiModelProperty(value = "盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;

	@ApiModelProperty(value = "状态")
	private OrderStatus status;

	@ApiModelProperty(value = "成交方向")
	private TradeType inOut;

	@ApiModelProperty(value = "过期时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date expirationTime;

	@ApiModelProperty(value = "备注")
	private String remark;

	@ApiModelProperty(value = "配置")
	private String conf;//varchar(4096) NOT NULL配置

	@ApiModelProperty(value = "创建原因")
	private String createReason;

	@ApiModelProperty(value = "操作人ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long operatorId;

	@ApiModelProperty(value = "创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

	@ApiModelProperty(value = "更新时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date updateTime;//timestamp NULL更新时间

	@ApiModelProperty(value = "完成时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date finishTime;//timestamp NULL完成时间

	@ApiModelProperty(value = "订阅symbol")
	private String subSymbol;

	@ApiModelProperty(value = "品种小数位")
	private Integer symbolDecimal;
}
