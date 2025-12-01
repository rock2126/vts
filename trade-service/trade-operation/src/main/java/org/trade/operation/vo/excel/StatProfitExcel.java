package org.trade.operation.vo.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;

/**
 * Created by lwb on 2024/11/26.
 */
@Data
@ApiModel(value = "盈利产品排行Excel导出", description = "盈利产品排行Excel导出")
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class StatProfitExcel {

	@ApiModelProperty(value = "产品名称")
	@ExcelProperty("产品名称")
	private String symbol;

	@ApiModelProperty(value = "交易次数")
	@ExcelProperty("交易次数")
	private Integer tradeCount;

	@ApiModelProperty(value = "交易手数")
	@ExcelProperty("交易手数")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradingVolume;

	@ApiModelProperty(value = "盈亏金额")
	@ExcelProperty("盈亏金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;

	@ApiModelProperty(value = "交易人次")
	@ExcelProperty("交易人次")
	private Integer personCount;
}
