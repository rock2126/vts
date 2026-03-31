package org.trade.operation.vo.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;

/**
 * Created by lwb on 2024/11/26.
 */
@Data
@Schema(description = "盈利产品排行Excel导出", description = "盈利产品排行Excel导出")
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class StatProfitExcel {

	@Schema(description = "产品名称")
	@ExcelProperty("产品名称")
	private String symbol;

	@Schema(description = "交易次数")
	@ExcelProperty("交易次数")
	private Integer tradeCount;

	@Schema(description = "交易手数")
	@ExcelProperty("交易手数")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradingVolume;

	@Schema(description = "盈亏金额")
	@ExcelProperty("盈亏金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;

	@Schema(description = "交易人次")
	@ExcelProperty("交易人次")
	private Integer personCount;
}
