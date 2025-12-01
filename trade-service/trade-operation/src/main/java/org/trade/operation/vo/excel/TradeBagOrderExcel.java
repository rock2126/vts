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
@ApiModel(value = "订单列表Excel导出", description = "订单列表Excel导出")
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class TradeBagOrderExcel {

//	@JsonSerialize(using = ToStringSerializer.class)
//	@ApiModelProperty(value = "主键")
//	@TableId(value = "id", type = IdType.ASSIGN_ID)
//	private Long id; //bigint(20) NOT NULL COMMENT '订单号',
//
//	@ApiModelProperty(value = "交易账户ID")
//	@JsonSerialize(using = ToStringSerializer.class)
//	private Long  tradeAccountId; //bigint(20) NOT NULL COMMENT '交易账户ID',
//
//	@ApiModelProperty(value = "用户分组ID")
//	private String accountGroupId;

	@ApiModelProperty(value = "用户组名称")
	@ExcelProperty("用户组名称")
	private String groupName;

	@ApiModelProperty(value = "账户名")
	@ExcelProperty("账户名")
	private String name;

	@ApiModelProperty(value = "交易品种")
	@ExcelProperty("交易品种")
	private String symbol;

	@ApiModelProperty(value = "订单模式")
	@ExcelProperty("订单模式")
	private String mode;


	@ApiModelProperty(value = "订单方向:20:卖出、10：买入")
	@ExcelProperty("订单方向")
	private String buySell;

	@ApiModelProperty(value = "保证金类型:10 全仓，20 逐仓")
	@ExcelProperty("保证金类型")
	private String marginType;


	@ApiModelProperty(value = "订单保证金")
	@ExcelProperty("订单保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderMargin;

	@ApiModelProperty(value = "基础保证金")
	@ExcelProperty("基础保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderBaseMargin;

	@ApiModelProperty(value = "订单数量")
	@ExcelProperty("订单数量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderVolume;

	@ApiModelProperty(value = "开仓价格")
	@ExcelProperty("开仓价格")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal startPrice;

	@ApiModelProperty(value = "平仓价格")
	@ExcelProperty("平仓价格")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal closePrice;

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
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal leverageMultiple;

	@ApiModelProperty(value = "手续费")
	@ExcelProperty("手续费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal handlingFees;

	@ApiModelProperty(value = "库存费")
	@ExcelProperty("库存费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal interestFees;

	@ApiModelProperty(value = "盈亏")
	@ExcelProperty("盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;

	@ApiModelProperty(value = "状态")
	private String status;


	@ApiModelProperty(value = "备注")
	@ExcelProperty("备注")
	private String  remark;

//	@ApiModelProperty(value = "配置")
//	private String  conf; // varchar(4096) NOT NULL COMMENT '配置',

	@ApiModelProperty(value = "创建时间")
	@ExcelProperty("创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

//	@ApiModelProperty(value = "更新时间")
//	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
//	private Date  updateTime; // timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
//
//	@ApiModelProperty(value = "完成时间")
//	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
//	private Date finishTime; // timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '完成时间',
//
//	@ApiModelProperty(value = "订阅symbol")
//	private String subSymbol;
//
//	@ApiModelProperty(value = "品种小数位")
//	private Integer symbolDecimal;

}
