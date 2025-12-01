package org.trade.operation.vo.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;
import java.util.Date;

@Data
@ApiModel(value = "客户详情Excel导出", description = "客户详情Excel导出")
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class StatAccountExcel {

	@ApiModelProperty(value = "用户ID")
	@ExcelProperty("用户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long clientId;

	@ApiModelProperty(value = "账号")
	@ExcelProperty("账号")
	private String account;

	@ApiModelProperty(value = "姓(姓氏)")
	@ExcelProperty("姓(姓氏)")
	private String lastName;

	@ApiModelProperty(value = "名(名字)")
	@ExcelProperty("名(名字)")
	private String firstName;

	@ApiModelProperty(value = "真名")
	@ExcelProperty("真名")
	private String realName;

	@ApiModelProperty(value = "渠道ID")
	@ExcelProperty("渠道ID")
	private String channelId;

	@ApiModelProperty(value = "入金")
	@ExcelProperty("入金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal deposit;

	@ApiModelProperty(value = "手续费")
	@ExcelProperty("手续费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal handlingFees;

	@ApiModelProperty(value = "隔夜利息")
	@ExcelProperty("隔夜利息")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal interestFees;

	@ApiModelProperty(value = "出金")
	@ExcelProperty("出金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal withdrawal;

	@ApiModelProperty(value = "净入金")
	@ExcelProperty("净入金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal netIncome;

	@ApiModelProperty(value = "交易量")
	@ExcelProperty("交易量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradingVolume;

	@ApiModelProperty(value = "注册时间")
	@ExcelProperty("注册时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

	@ApiModelProperty(value = "首次入金时间")
	@ExcelProperty("首次入金时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date firstAtime;

	@ApiModelProperty(value = "上次上线时间")
	@ExcelProperty("上次上线时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date lastLoginTime;

	@ApiModelProperty(value = "盈亏")
	@ExcelProperty("盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;

	@ApiModelProperty(value = "余额")
	@ExcelProperty("余额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal money;


}
