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
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.trade.core.enums.*;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Created by lwb on 2024/11/27.
 */
@Data
@Schema(description = "委托单Excel导出", description = "委托单Excel导出")
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class TradeOrdersExcel {

//	@JsonSerialize(using = ToStringSerializer.class)
//	@Schema(description = "主键")
//	@TableId(value = "id", type = IdType.ASSIGN_ID)
//	private Long id;

//	@JsonSerialize(using = ToStringSerializer.class)
//	@Schema(description = "交易账户ID")
//	@ExcelProperty("交易账户ID")
//	private Long tradeAccountId;

//	@JsonSerialize(using = ToStringSerializer.class)
//	@Schema(description = "账号ID")
//	@ExcelProperty("账号ID")
//	private Long clientId;

	@Schema(description = "用户组名称")
	@ExcelProperty("用户组名称")
	private String groupName;

	@Schema(description = "账户名")
	@ExcelProperty("账户名")
	private String name;

	@Schema(description = "持仓ID")
	@ExcelProperty("持仓ID")
	private String bagOrderIds;

//	@Schema(description = "用户分组ID")
//	@ExcelProperty("用户分组ID")
//	private String accountGroupId;

	@Schema(description = "执行订单ID")
	@JsonSerialize(using = ToStringSerializer.class)
	@ExcelProperty("执行订单ID")
	private Long executeOrderId;

	@Schema(description = "交易品种")
	@ExcelProperty("交易品种")
	private String symbol;

	@Schema(description = "订单模式")
	@ExcelProperty("订单模式")
	private String mode;

	@Schema(description = "订单方向")
	@ExcelProperty("订单方向")
	private String buySell;

	@Schema(description = "订单类型")
	@ExcelProperty("订单类型")
	private String type;

	@Schema(description = "保证金类型")
	@ExcelProperty("保证金类型")
	private String marginType;

	@Schema(description = "订单保证金")
	@ExcelProperty("订单保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderMargin;

	@Schema(description = "订单数量/手数")
	@ExcelProperty("订单数量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderVolume;

	@Schema(description = "成交量")
	@ExcelProperty("成交量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradingVolume;

	@Schema(description = "止盈")
	@ExcelProperty("止盈")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal takeProfit;

	@Schema(description = "止损")
	@ExcelProperty("止损")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal stopLoss;

	@Schema(description = "杠杆倍数")
	@ExcelProperty("杠杆倍数")
	private Integer leverageMultiple;

	@Schema(description = "成交价格")
	@ExcelProperty("成交价格")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradePrice;

	@Schema(description = "限价价格/挂单价")
	@ExcelProperty("限价价格")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal limitPrice;

	@Schema(description = "手续费")
	@ExcelProperty("手续费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal handlingFees;

	@Schema(description = "盈亏")
	@ExcelProperty("盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;

	@Schema(description = "状态")
	@ExcelProperty("状态")
	private String status;

	@Schema(description = "成交方向")
	@ExcelProperty("成交方向")
	private String inOut;

	@Schema(description = "过期时间")
	@ExcelProperty("过期时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date expirationTime;

	@Schema(description = "备注")
	@ExcelProperty("备注")
	private String remark;

//	@Schema(description = "配置")
//	private String conf;//varchar(4096) NOT NULL配置

	@Schema(description = "创建原因")
	@ExcelProperty("创建原因")
	private String createReason;

	@Schema(description = "操作人ID")
	@ExcelProperty("操作人ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long operatorId;

	@Schema(description = "创建时间")
	@ExcelProperty("创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;


}
