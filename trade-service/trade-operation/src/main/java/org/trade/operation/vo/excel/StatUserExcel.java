package org.trade.operation.vo.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Created by lwb on 2024/11/26.
 */
@Data
@ApiModel(value = "日统计用户对象Excel导出", description = "日统计用户对象Excel导出")
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class StatUserExcel {

	@ApiModelProperty(value = "显示时间")
	@ExcelProperty("显示时间")
	private String showDateStr;


	@ApiModelProperty(value = "新增用户数")
	@ExcelProperty("新增用户数")
	private Integer newUser;

	@ApiModelProperty(value = "新增实名认证客户数")
	@ExcelProperty("新增实名认证客户数")
	private Integer newKycUser;

	@ApiModelProperty(value = "新增首次入金用户数")
	@ExcelProperty("新增首次入金用户数")
	private Integer newAUser;

	@ApiModelProperty(value = "新增二次入金用户数")
	@ExcelProperty("新增二次入金用户数")
	private Integer secondAUser;

	@ApiModelProperty(value = "入金用户数")
	@ExcelProperty("入金用户数")
	private Integer aUserCount;

	@ApiModelProperty(value = "登录用户活跃")
	@ExcelProperty("登录用户活跃")
	private Integer activeUser;

	@ApiModelProperty(value = "交易活跃用户数")
	@ExcelProperty("交易活跃用户数")
	private Integer operationUser;

	@ApiModelProperty(value = "交易额")
	@ExcelProperty("交易额")
	private BigDecimal operationAmount;

	@ApiModelProperty(value = "总入金")
	@ExcelProperty("总入金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal totalAmount;

	@ApiModelProperty(value = "总出金")
	@ExcelProperty("总出金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal totalWithdraw;

	@ApiModelProperty(value = "净值")
	@ExcelProperty("净值")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal netValue;

	@ApiModelProperty(value = "每天用户总余额汇总")
	@ExcelProperty("每天用户总余额汇总")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal money;

	@ApiModelProperty(value = "保证金")
	@ExcelProperty("保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderMargin;

	@ApiModelProperty(value = "占用保证金")
	@ExcelProperty("占用保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal occupyOrderMargin;

	@ApiModelProperty(value = "隔夜利息")
	@ExcelProperty("隔夜利息")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal interestFees;

	@ApiModelProperty(value = "手续费")
	@ExcelProperty("手续费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal handlingFees;

	@ApiModelProperty(value = "盈亏")
	@ExcelProperty("盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;

	@ApiModelProperty(value = "浮动盈亏")
	@ExcelProperty("浮动盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal platformProfit;

	@ApiModelProperty(value = "回流用户")
	@ExcelProperty("回流用户")
	private Integer backflowUser;

//	@ApiModelProperty(value = "类型")
//	@ExcelProperty("产品名称")
//	private Integer type;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	@ExcelProperty("创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

}
