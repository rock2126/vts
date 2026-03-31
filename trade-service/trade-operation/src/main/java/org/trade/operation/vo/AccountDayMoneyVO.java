package org.trade.operation.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;
import java.util.List;

/**
 * Created by lwb on 2024/9/7.
 */
@Data
@Schema(description = "客户资产变化对象", description = "客户资产变化")
public class AccountDayMoneyVO {

	@Schema(description = "日期")
	private String dateStr;

	@Schema(description = "金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal money;

}
