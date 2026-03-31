package org.trade.operation.vo.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Schema(description = "客户详情Excel导出", description = "客户详情Excel导出")
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class StatAccountExcel {

	@Schema(description = "用户ID")
	@ExcelProperty("用户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long clientId;

	@Schema(description = "账号")
	@ExcelProperty("账号")
	private String account;

	@Schema(description = "姓(姓氏)")
	@ExcelProperty("姓(姓氏)")
	private String lastName;

	@Schema(description = "名(名字)")
	@ExcelProperty("名(名字)")
	private String firstName;

	@Schema(description = "真名")
	@ExcelProperty("真名")
	private String realName;

	@Schema(description = "渠道ID")
	@ExcelProperty("渠道ID")
	private String channelId;

	@Schema(description = "入金")
	@ExcelProperty("入金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal deposit;

	@Schema(description = "手续费")
	@ExcelProperty("手续费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal handlingFees;

	@Schema(description = "隔夜利息")
	@ExcelProperty("隔夜利息")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal interestFees;

	@Schema(description = "出金")
	@ExcelProperty("出金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal withdrawal;

	@Schema(description = "净入金")
	@ExcelProperty("净入金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal netIncome;

	@Schema(description = "交易量")
	@ExcelProperty("交易量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradingVolume;

	@Schema(description = "注册时间")
	@ExcelProperty("注册时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

	@Schema(description = "首次入金时间")
	@ExcelProperty("首次入金时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date firstAtime;

	@Schema(description = "上次上线时间")
	@ExcelProperty("上次上线时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date lastLoginTime;

	@Schema(description = "盈亏")
	@ExcelProperty("盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;

	@Schema(description = "余额")
	@ExcelProperty("余额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal money;


}
