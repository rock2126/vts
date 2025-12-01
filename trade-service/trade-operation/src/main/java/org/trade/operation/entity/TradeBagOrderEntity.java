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
 * Created by lwb on 2024/8/28.
 */
@Data
@TableName("trade_bag_order")
@ApiModel(value = "持仓订单", description = "持仓订单")
public class TradeBagOrderEntity {

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id; //bigint(20) NOT NULL COMMENT '订单号',

	@ApiModelProperty(value = "交易账户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long  tradeAccountId; //bigint(20) NOT NULL COMMENT '交易账户ID',

	@ApiModelProperty(value = "用户分组ID")
	private String accountGroupId;

	@ApiModelProperty(value = "用户组名称")
	private String groupName;

	@ApiModelProperty(value = "账户名")
	private String name;

	@ApiModelProperty(value = "交易品种")
	private String symbol; // varchar(64) NOT NULL COMMENT '交易品种',

	@ApiModelProperty(value = "订单模式")
	private OrderMode  mode; // varchar(32) NOT NULL COMMENT '订单模式',

	@ApiModelProperty(value = "订单方向:20:卖出、10：买入")
	private TradeDirection buySell; // varchar(32) NOT NULL COMMENT '订单方向',

	@ApiModelProperty(value = "保证金类型:10 全仓，20 逐仓")
	private MarginType marginType; // varchar(32) NOT NULL COMMENT '保证金类型',

	@ApiModelProperty(value = "订单保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderMargin; // decimal(24,8) DEFAULT NULL COMMENT '订单保证金',

	@ApiModelProperty(value = "基础保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderBaseMargin; // decimal(24,8) DEFAULT NULL COMMENT '基础保证金',

	@ApiModelProperty(value = "订单数量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderVolume; // decimal(24,8) NOT NULL COMMENT '订单数量',

	@ApiModelProperty(value = "开仓价格")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal startPrice; // decimal(24,8) NOT NULL COMMENT '开仓价格',

	@ApiModelProperty(value = "平仓价格")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal closePrice; // decimal(24,8) DEFAULT NULL COMMENT '平仓价格',

	@ApiModelProperty(value = "止盈")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal takeProfit; // decimal(24,8) DEFAULT NULL COMMENT '止盈',

	@ApiModelProperty(value = "止损")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal stopLoss; // decimal(24,8) DEFAULT NULL COMMENT '止损',

	@ApiModelProperty(value = "杠杆倍数")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal leverageMultiple; // int(11) DEFAULT NULL COMMENT '杠杆倍数',

	@ApiModelProperty(value = "手续费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal handlingFees; // decimal(24,8) DEFAULT '0.00000000' COMMENT '手续费',

	@ApiModelProperty(value = "库存费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal interestFees; // decimal(24,8) DEFAULT '0.00000000' COMMENT '库存费',

	@ApiModelProperty(value = "盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit; // decimal(24,8) DEFAULT NULL COMMENT '盈亏',

	@ApiModelProperty(value = "状态")
	private BagOrderStatus status; // varchar(32) NOT NULL COMMENT '状态',

	@ApiModelProperty(value = "备注")
	private String  remark; // varchar(1024) DEFAULT NULL COMMENT '备注',

	@ApiModelProperty(value = "配置")
	private String  conf; // varchar(4096) NOT NULL COMMENT '配置',

	@ApiModelProperty(value = "创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime; // timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',

	@ApiModelProperty(value = "更新时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date  updateTime; // timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',

	@ApiModelProperty(value = "完成时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date finishTime; // timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '完成时间',

	@ApiModelProperty(value = "订阅symbol")
	private String subSymbol;

	@ApiModelProperty(value = "品种小数位")
	private Integer symbolDecimal;

}
