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
import org.trade.core.enums.BagOrderStatus;
import org.trade.core.enums.MarginType;
import org.trade.core.enums.OrderMode;
import org.trade.core.enums.TradeDirection;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Created by lwb on 2024/11/27.
 */
@Data
@Schema(description = "订单列表Excel导出", description = "订单列表Excel导出")
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class TradeBagOrderExcel {

//	@JsonSerialize(using = ToStringSerializer.class)
//	@Schema(description = "主键")
//	@TableId(value = "id", type = IdType.ASSIGN_ID)
//	private Long id; //bigint(20) NOT NULL COMMENT '订单号',
//
//	@Schema(description = "交易账户ID")
//	@JsonSerialize(using = ToStringSerializer.class)
//	private Long  tradeAccountId; //bigint(20) NOT NULL COMMENT '交易账户ID',
//
//	@Schema(description = "用户分组ID")
//	private String accountGroupId;

	@Schema(description = "用户组名称")
	@ExcelProperty("用户组名称")
	private String groupName;

	@Schema(description = "账户名")
	@ExcelProperty("账户名")
	private String name;

	@Schema(description = "交易品种")
	@ExcelProperty("交易品种")
	private String symbol;

	@Schema(description = "订单模式")
	@ExcelProperty("订单模式")
	private String mode;


	@Schema(description = "订单方向:20:卖出、10：买入")
	@ExcelProperty("订单方向")
	private String buySell;

	@Schema(description = "保证金类型:10 全仓，20 逐仓")
	@ExcelProperty("保证金类型")
	private String marginType;


	@Schema(description = "订单保证金")
	@ExcelProperty("订单保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderMargin;

	@Schema(description = "基础保证金")
	@ExcelProperty("基础保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderBaseMargin;

	@Schema(description = "订单数量")
	@ExcelProperty("订单数量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderVolume;

	@Schema(description = "开仓价格")
	@ExcelProperty("开仓价格")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal startPrice;

	@Schema(description = "平仓价格")
	@ExcelProperty("平仓价格")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal closePrice;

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
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal leverageMultiple;

	@Schema(description = "手续费")
	@ExcelProperty("手续费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal handlingFees;

	@Schema(description = "库存费")
	@ExcelProperty("库存费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal interestFees;

	@Schema(description = "盈亏")
	@ExcelProperty("盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;

	@Schema(description = "状态")
	private String status;


	@Schema(description = "备注")
	@ExcelProperty("备注")
	private String  remark;

//	@Schema(description = "配置")
//	private String  conf; // varchar(4096) NOT NULL COMMENT '配置',

	@Schema(description = "创建时间")
	@ExcelProperty("创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

//	@Schema(description = "更新时间")
//	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
//	private Date  updateTime; // timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
//
//	@Schema(description = "完成时间")
//	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
//	private Date finishTime; // timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '完成时间',
//
//	@Schema(description = "订阅symbol")
//	private String subSymbol;
//
//	@Schema(description = "品种小数位")
//	private Integer symbolDecimal;

}
