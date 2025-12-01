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
import org.trade.operation.enums.RecordsType;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Created by lwb on 2024/11/27.
 */
@Data
@ApiModel(value = "资金记录Excel导出", description = "资金记录Excel导出")
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class TradeMoneyRecordsExcel {

	@ApiModelProperty(value = "账户ID")
	@ExcelProperty("账户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long accountId;

	@ApiModelProperty(value = "账号ID")
	@ExcelProperty("账号ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long clientId;

	@ApiModelProperty(value = "用户组名称")
	@ExcelProperty("用户组名称")
	private String groupName;

	@ApiModelProperty(value = "账户名")
	@ExcelProperty("账户名")
	private String name;

	@ApiModelProperty(value = "用户分组ID")
	@ExcelProperty("用户分组ID")
	private String accountGroupId;

	@ApiModelProperty(value = "类型")
	@ExcelProperty("类型")
	private String type;

	@ApiModelProperty(value = "金额")
	@ExcelProperty("金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal money;

	@ApiModelProperty(value = "新余额")
	@ExcelProperty("新余额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal newBalance;

	@ApiModelProperty(value = "旧余额")
	@ExcelProperty("旧余额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal oldBalance;

	@ApiModelProperty(value = "备注")
	@ExcelProperty("备注")
	private String remark;

	@ApiModelProperty(value = "操作人")
	@ExcelProperty("操作人")
	private String operationUser;

	@ApiModelProperty(value = "创建时间")
	@ExcelProperty("创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

}
