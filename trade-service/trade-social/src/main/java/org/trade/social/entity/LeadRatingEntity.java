package org.trade.social.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 带单人评级统计 实体类
 */
@Data
@TableName("follow_lead_rating")
@Schema(description = "LeadRating对象")
public class LeadRatingEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "带单人ID")
    private Long leadId;

    @Schema(description = "交易账户ID")
    private Long tradeAccountId;

    @Schema(description = "统计日期")
    private LocalDate ratingDate;

    @Schema(description = "总收益率(%)")
    private BigDecimal totalReturn;

    @Schema(description = "近一周收益率(%)")
    private BigDecimal returnWeek;

    @Schema(description = "近一月收益率(%)")
    private BigDecimal returnMonth;

    @Schema(description = "近一季度收益率(%)")
    private BigDecimal returnQuarter;

    @Schema(description = "近半年收益率(%)")
    private BigDecimal returnHalfYear;

    @Schema(description = "近一年收益率(%)")
    private BigDecimal returnYear;

    @Schema(description = "最大回撤(%)")
    private BigDecimal maxDrawdown;

    @Schema(description = "夏普比率")
    private BigDecimal sharpeRatio;

    @Schema(description = "恢复系数")
    private BigDecimal recoveryFactor;

    @Schema(description = "收益波动率(%，年化)")
    private BigDecimal volatility;

    @Schema(description = "胜率(%)")
    private BigDecimal winRate;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
