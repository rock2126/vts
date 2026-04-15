package org.trade.operation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "委托单")
public class TradeOrdersEntity {

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "交易账户ID")
	private Long tradeAccountId;

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "账号ID")
	private Long clientId;

	@Schema(description = "用户组名称")
	private String groupName;

	@Schema(description = "账户名")
	private String name;

	@Schema(description = "持仓ID")
	private String bagOrderIds;

	@Schema(description = "用户分组ID")
	private String accountGroupId;

	@Schema(description = "执行订单ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long executeOrderId;

	@Schema(description = "交易品种")
	private String symbol;

	@Schema(description = "订单模式")
	private OrderMode mode;

	@Schema(description = "订单方向")
	private TradeDirection buySell;

	@Schema(description = "订单类型")
	private OrderType type;

	@Schema(description = "保证金类型")
	private MarginType marginType;

	@Schema(description = "订单保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderMargin;

	@Schema(description = "订单数量/手数")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderVolume;

	@Schema(description = "成交量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradingVolume;

	@Schema(description = "止盈")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal takeProfit;

	@Schema(description = "止损")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal stopLoss;

	@Schema(description = "杠杆倍数")
	private Integer leverageMultiple;

	@Schema(description = "成交价格")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradePrice;

	@Schema(description = "限价价格/挂单价")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal limitPrice;

	@Schema(description = "手续费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal handlingFees;

	@Schema(description = "盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;

	@Schema(description = "状态")
	private OrderStatus status;

	@Schema(description = "成交方向")
	private TradeType inOut;

	@Schema(description = "过期时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date expirationTime;

	@Schema(description = "备注")
	private String remark;

	@Schema(description = "配置")
	private String conf;//varchar(4096) NOT NULL配置

	@Schema(description = "创建原因")
	private String createReason;

	@Schema(description = "操作人ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long operatorId;

	@Schema(description = "创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

	@Schema(description = "更新时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date updateTime;//timestamp NULL更新时间

	@Schema(description = "完成时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date finishTime;//timestamp NULL完成时间

	@Schema(description = "订阅symbol")
	private String subSymbol;

	@Schema(description = "品种小数位")
	private Integer symbolDecimal;

	// A-Book 对冲字段
	@Schema(description = "LP 订单ID")
	private String lpOrderId;

	@Schema(description = "LP 名称/数据源编码")
	private String lpName;

	@Schema(description = "LP 执行状态")
	@TableField("hedge_status")
	private String lpStatus;

	@Schema(description = "LP 成交价格")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal lpExecPrice;

	@Schema(description = "LP 返回原始报文")
	private String lpResponse;
}
