package org.trade.operation.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;
import java.util.List;

/**
 * Created by lwb on 2024/9/7.
 */
@Data
@ApiModel(value = "客户资产变化对象", description = "客户资产变化")
public class AccountDayMoneyVO {

	@ApiModelProperty(value = "日期")
	private String dateStr;

	@ApiModelProperty(value = "金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal money;

}
