package org.trade.operation.vo.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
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
 * Created by lwb on 2024/11/27.
 */
@Data
@ApiModel(value = "委托单Excel导出", description = "委托单Excel导出")
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class TradeOrdersExcel {

//	@JsonSerialize(using = ToStringSerializer.class)
//	@ApiModelProperty(value = "主键")
//	@TableId(value = "id", type = IdType.ASSIGN_ID)
//	private Long id;

//	@JsonSerialize(using = ToStringSerializer.class)
//	@ApiModelProperty(value = "交易账户ID")
//	@ExcelProperty("交易账户ID")
//	private Long tradeAccountId;

//	@JsonSerialize(using = ToStringSerializer.class)
//	@ApiModelProperty(value = "账号ID")
//	@ExcelProperty("账号ID")
//	private Long clientId;

	@ApiModelProperty(value = "用户组名称")
	@ExcelProperty("用户组名称")
	private String groupName;

	@ApiModelProperty(value = "账户名")
	@ExcelProperty("账户名")
	private String name;

	@ApiModelProperty(value = "持仓ID")
	@ExcelProperty("持仓ID")
	private String bagOrderIds;

//	@ApiModelProperty(value = "用户分组ID")
//	@ExcelProperty("用户分组ID")
//	private String accountGroupId;

	@ApiModelProperty(value = "执行订单ID")
	@JsonSerialize(using = ToStringSerializer.class)
	@ExcelProperty("执行订单ID")
	private Long executeOrderId;

	@ApiModelProperty(value = "交易品种")
	@ExcelProperty("交易品种")
	private String symbol;

	@ApiModelProperty(value = "订单模式")
	@ExcelProperty("订单模式")
	private String mode;

	@ApiModelProperty(value = "订单方向")
	@ExcelProperty("订单方向")
	private String buySell;

	@ApiModelProperty(value = "订单类型")
	@ExcelProperty("订单类型")
	private String type;

	@ApiModelProperty(value = "保证金类型")
	@ExcelProperty("保证金类型")
	private String marginType;

	@ApiModelProperty(value = "订单保证金")
	@ExcelProperty("订单保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderMargin;

	@ApiModelProperty(value = "订单数量/手数")
	@ExcelProperty("订单数量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderVolume;

	@ApiModelProperty(value = "成交量")
	@ExcelProperty("成交量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradingVolume;

	@ApiModelProperty(value = "止盈")
	@ExcelProperty("止盈")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal takeProfit;

	@ApiModelProperty(value = "止损")
	@ExcelProperty("止损")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal stopLoss;

	@ApiModelProperty(value = "杠杆倍数")
	@ExcelProperty("杠杆倍数")
	private Integer leverageMultiple;

	@ApiModelProperty(value = "成交价格")
	@ExcelProperty("成交价格")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradePrice;

	@ApiModelProperty(value = "限价价格/挂单价")
	@ExcelProperty("限价价格")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal limitPrice;

	@ApiModelProperty(value = "手续费")
	@ExcelProperty("手续费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal handlingFees;

	@ApiModelProperty(value = "盈亏")
	@ExcelProperty("盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;

	@ApiModelProperty(value = "状态")
	@ExcelProperty("状态")
	private String status;

	@ApiModelProperty(value = "成交方向")
	@ExcelProperty("成交方向")
	private String inOut;

	@ApiModelProperty(value = "过期时间")
	@ExcelProperty("过期时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date expirationTime;

	@ApiModelProperty(value = "备注")
	@ExcelProperty("备注")
	private String remark;

//	@ApiModelProperty(value = "配置")
//	private String conf;//varchar(4096) NOT NULL配置

	@ApiModelProperty(value = "创建原因")
	@ExcelProperty("创建原因")
	private String createReason;

	@ApiModelProperty(value = "操作人ID")
	@ExcelProperty("操作人ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long operatorId;

	@ApiModelProperty(value = "创建时间")
	@ExcelProperty("创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;


}
