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
 * Created by lwb on 2024/11/27.
 */
@Data
@ApiModel(value = "渠道报表Excel导出", description = "渠道报表Excel导出")
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class StatChannelExcel {

	@ApiModelProperty(value = "日期")
	@ExcelProperty("日期")
	private String dateStr;


	@ApiModelProperty(value = "活动")
	@ExcelProperty("活动")
	private String active;

	@ApiModelProperty(value = "组")
	@ExcelProperty("组")
	private String group;

	@ApiModelProperty(value = "注册人数")
	@ExcelProperty("注册人数")
	private Integer regUserCount;


	@ApiModelProperty(value = "实名人数")
	@ExcelProperty("实名人数")
	private Integer kycAuthCount;


	@ApiModelProperty(value = "首次入金总额")
	@ExcelProperty("首次入金总额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal totalFirstAMoney;

	@ApiModelProperty(value = "客单价")
	@ExcelProperty("客单价")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal customerPrice;

	public BigDecimal getCustomerPrice(){
		if(regUserCount == 0 || totalFirstAMoney.compareTo(BigDecimal.ZERO) == 0){
			return new BigDecimal(0);
		}
		try{
			return this.totalFirstAMoney.divide(new BigDecimal(regUserCount),4,BigDecimal.ROUND_HALF_UP);
		}catch (Exception e){
			e.printStackTrace();
			return new BigDecimal(0);
		}
	}

}
