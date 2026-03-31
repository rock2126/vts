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
import org.trade.operation.enums.RecordsType;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Created by lwb on 2024/11/27.
 */
@Data
@Schema(description = "资金记录Excel导出", description = "资金记录Excel导出")
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class TradeMoneyRecordsExcel {

	@Schema(description = "账户ID")
	@ExcelProperty("账户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long accountId;

	@Schema(description = "账号ID")
	@ExcelProperty("账号ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long clientId;

	@Schema(description = "用户组名称")
	@ExcelProperty("用户组名称")
	private String groupName;

	@Schema(description = "账户名")
	@ExcelProperty("账户名")
	private String name;

	@Schema(description = "用户分组ID")
	@ExcelProperty("用户分组ID")
	private String accountGroupId;

	@Schema(description = "类型")
	@ExcelProperty("类型")
	private String type;

	@Schema(description = "金额")
	@ExcelProperty("金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal money;

	@Schema(description = "新余额")
	@ExcelProperty("新余额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal newBalance;

	@Schema(description = "旧余额")
	@ExcelProperty("旧余额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal oldBalance;

	@Schema(description = "备注")
	@ExcelProperty("备注")
	private String remark;

	@Schema(description = "操作人")
	@ExcelProperty("操作人")
	private String operationUser;

	@Schema(description = "创建时间")
	@ExcelProperty("创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

}
