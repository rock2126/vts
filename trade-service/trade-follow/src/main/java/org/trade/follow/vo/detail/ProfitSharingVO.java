package org.trade.follow.vo.detail;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ProfitSharingVO {

	@ApiModelProperty(value = "日期")
	private LocalDate date;
	@ApiModelProperty(value = "分润总金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profitSharingAmountTotal;
	@ApiModelProperty(value = "跟单人数")
	private Integer followerNumber;
}
