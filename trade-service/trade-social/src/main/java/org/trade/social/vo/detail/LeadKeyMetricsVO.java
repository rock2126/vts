package org.trade.social.vo.detail;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;

/**
 * 带单人关键指标VO（夏普比率、恢复系数、收益波动率、最大回撤等）
 */
@Data
@Schema(description = "带单人关键指标")
public class LeadKeyMetricsVO {

    @Schema(description = "总收益率(%)")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal totalReturn;

    @Schema(description = "近一周收益率(%)")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal returnWeek;

    @Schema(description = "近一月收益率(%)")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal returnMonth;

    @Schema(description = "近一季度收益率(%)")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal returnQuarter;

    @Schema(description = "近半年收益率(%)")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal returnHalfYear;

    @Schema(description = "近一年收益率(%)")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal returnYear;

    @Schema(description = "最大回撤(%)")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal maxDrawdown;

    @Schema(description = "夏普比率")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal sharpeRatio;

    @Schema(description = "恢复系数")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal recoveryFactor;

    @Schema(description = "收益波动率(%，年化)")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal volatility;

    @Schema(description = "胜率(%)")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal winRate;
}
