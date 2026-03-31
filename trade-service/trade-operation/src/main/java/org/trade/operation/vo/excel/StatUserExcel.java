package org.trade.operation.vo.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Created by lwb on 2024/11/26.
 */
@Data
@Schema(description = "日统计用户对象Excel导出", description = "日统计用户对象Excel导出")
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class StatUserExcel {

	@Schema(description = "显示时间")
	@ExcelProperty("显示时间")
	private String showDateStr;


	@Schema(description = "新增用户数")
	@ExcelProperty("新增用户数")
	private Integer newUser;

	@Schema(description = "新增实名认证客户数")
	@ExcelProperty("新增实名认证客户数")
	private Integer newKycUser;

	@Schema(description = "新增首次入金用户数")
	@ExcelProperty("新增首次入金用户数")
	private Integer newAUser;

	@Schema(description = "新增二次入金用户数")
	@ExcelProperty("新增二次入金用户数")
	private Integer secondAUser;

	@Schema(description = "入金用户数")
	@ExcelProperty("入金用户数")
	private Integer aUserCount;

	@Schema(description = "登录用户活跃")
	@ExcelProperty("登录用户活跃")
	private Integer activeUser;

	@Schema(description = "交易活跃用户数")
	@ExcelProperty("交易活跃用户数")
	private Integer operationUser;

	@Schema(description = "交易额")
	@ExcelProperty("交易额")
	private BigDecimal operationAmount;

	@Schema(description = "总入金")
	@ExcelProperty("总入金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal totalAmount;

	@Schema(description = "总出金")
	@ExcelProperty("总出金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal totalWithdraw;

	@Schema(description = "净值")
	@ExcelProperty("净值")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal netValue;

	@Schema(description = "每天用户总余额汇总")
	@ExcelProperty("每天用户总余额汇总")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal money;

	@Schema(description = "保证金")
	@ExcelProperty("保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderMargin;

	@Schema(description = "占用保证金")
	@ExcelProperty("占用保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal occupyOrderMargin;

	@Schema(description = "隔夜利息")
	@ExcelProperty("隔夜利息")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal interestFees;

	@Schema(description = "手续费")
	@ExcelProperty("手续费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal handlingFees;

	@Schema(description = "盈亏")
	@ExcelProperty("盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;

	@Schema(description = "浮动盈亏")
	@ExcelProperty("浮动盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal platformProfit;

	@Schema(description = "回流用户")
	@ExcelProperty("回流用户")
	private Integer backflowUser;

//	@Schema(description = "类型")
//	@ExcelProperty("产品名称")
//	private Integer type;
	/**
	 * 创建时间
	 */
	@Schema(description = "创建时间")
	@ExcelProperty("创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

}
