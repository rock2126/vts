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
import org.trade.core.enums.OrderMode;
import org.trade.core.enums.TradeDirection;
import org.trade.core.enums.TradeType;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Created by lwb on 2024/11/27.
 */
@Data
@Schema(description = "成交历史Excel导出", description = "成交历史Excel导出")
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class TradeRecordsExcel {

	@Schema(description = "用户组名称")
	@ExcelProperty("用户组名称")
	private String groupName;

	@Schema(description = "账户名")
	@ExcelProperty("账户名")
	private String name;


	/**
	 * 交易账户ID
	 */
	@Schema(description = "交易账户ID")
	@ExcelProperty("交易账户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;
	/**
	 * 订单ID
	 */
	@Schema(description = "订单ID")
	@ExcelProperty("订单ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long orderId;
	/**
	 * 持仓订单ID
	 */
	@Schema(description = "持仓订单ID")
	@ExcelProperty("持仓订单ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long bagOrderId;
	/**
	 * 交易品种
	 */
	@Schema(description = "交易品种")
	@ExcelProperty("交易品种")
	private String symbol;
	/**
	 * 订单模式
	 */
	@Schema(description = "订单模式")
	@ExcelProperty("订单模式")
	private String mode;
	/**
	 * 订单方向
	 */
	@Schema(description = "订单方向")
	@ExcelProperty("订单方向")
	private String buySell;
	/**
	 * 成交量
	 */
	@Schema(description = "成交量")
	@ExcelProperty("成交量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradingVolume;
	/**
	 * 交易额
	 */
	@Schema(description = "交易额")
	@ExcelProperty("交易额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradeAmount;
	/**
	 * 开仓价格
	 */
	@Schema(description = "开仓价格")
	@ExcelProperty("开仓价格")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal startPrice;
	/**
	 * 成交价格
	 */
	@Schema(description = "成交价格")
	@ExcelProperty("成交价格")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradePrice;
	/**
	 * 价格id
	 */
	@Schema(description = "价格id")
	@ExcelProperty("价格id")
	private String priceValueId;
	/**
	 * 成交方向
	 */
	@Schema(description = "成交方向")
	@ExcelProperty("成交方向")
	private String inOut;
	/**
	 * 杠杆倍数
	 */
	@Schema(description = "杠杆倍数")
	@ExcelProperty("杠杆倍数")
	private Integer leverageMultiple;
	/**
	 * 盈亏
	 */
	@Schema(description = "盈亏")
	@ExcelProperty("盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;
	/**
	 * 汇率
	 */
	@Schema(description = "汇率")
	@ExcelProperty("汇率")
	private String exchangeRate;
	/**
	 * 手续费
	 */
	@Schema(description = "手续费")
	@ExcelProperty("手续费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal handlingFees;
	/**
	 * 库存费
	 */
	@Schema(description = "库存费")
	@ExcelProperty("库存费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal interestFees;
	/**
	 * 备注
	 */
	@Schema(description = "备注")
	@ExcelProperty("备注")
	private String remark;
	/**
	 * 创建时间
	 */
	@Schema(description = "创建时间")
	@ExcelProperty("创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;
}
