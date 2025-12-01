package org.trade.operation.vo.excel;


import com.alibaba.excel.annotation.ExcelIgnore;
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

@Data
@ApiModel(value = "产品交易排行Excel导出", description = "产品交易排行Excel导出")
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class StatSymbolExcel {

	@ApiModelProperty(value = "产品名称")
	@ExcelProperty("产品名称")
	private String symbol;

	@ApiModelProperty(value = "交易量（开仓）")
	@ExcelProperty("交易量（开仓）")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal openVolume;

	@ApiModelProperty(value = "多（开仓）")
	@ExcelProperty("多（开仓）")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal openBullish;

	@ApiModelProperty(value = "空（开仓）")
	@ExcelProperty("空（开仓）")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal openShortSelling;

	@ApiModelProperty(value = "合约价值（开仓）")
	@ExcelProperty("合约价值（开仓）")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal openWeight;

	@ApiModelProperty(value = "交易量（平仓）")
	@ExcelProperty("交易量（平仓)")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal closeVolume;

	@ApiModelProperty(value = "多（平仓）")
	@ExcelProperty("多（平仓）")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal closeBullish;

	@ApiModelProperty(value = "空（平仓）")
	@ExcelProperty("空（平仓）")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal closeShortSelling;

	@ApiModelProperty(value = "合约价值（平仓）")
	@ExcelProperty("合约价值（平仓）")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal closeWeight;

	@ApiModelProperty(value = "交易额（开仓）")
	@ExcelProperty("交易额（开仓）")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal openGvm;

	@ApiModelProperty(value = "交易额（平仓）")
	@ExcelProperty("交易额（平仓）")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal closeGvm;

	@ApiModelProperty(value = "交易量总合")
	@ExcelProperty("交易量总合")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal totalVolume;
	public BigDecimal getTotalVolume(){
		return this.openVolume.add(this.closeVolume);
	}

	@ApiModelProperty(value = "交易额总合")
	@ExcelProperty("交易额总合")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal totalGvm;
	public BigDecimal getTotalGvm(){
		return this.openGvm.add(this.closeGvm);
	}

}
