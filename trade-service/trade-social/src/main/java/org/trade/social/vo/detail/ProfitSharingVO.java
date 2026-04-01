package org.trade.social.vo.detail;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ProfitSharingVO {

	@Schema(description = "日期")
	private LocalDate date;
	@Schema(description = "分润总金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profitSharingAmountTotal;
	@Schema(description = "跟单人数")
	private Integer followerNumber;
}
