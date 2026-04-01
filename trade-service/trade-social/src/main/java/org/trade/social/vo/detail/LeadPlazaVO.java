package org.trade.social.vo.detail;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;
import java.util.List;

@Data
public class LeadPlazaVO {
    @Schema(description = "带单人Id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long leadId;

    @Schema(description = "是否本人")
    private Integer selfFlag;

    @Schema(description = "带单人名称")
    private String leadName;
    @Schema(description = "跟单人数")
    private Integer followerNumber;

    @Schema(description = "最大跟随人数限制")
    private Integer maxSupportCount;

    @Schema(description = "交易分组名称")
    private String accountGroupName;
    @Schema(description = "组别")
    private String groupCode;

    @Schema(description = "头像")
    private String imageUrl;
    @Schema(description = "带单盈亏")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal leadProfit;
    @Schema(description = "收益率")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal earningRate;
    @Schema(description = "累计盈亏")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal profitTotal;
    @Schema(description = "交易总数")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long tradeTotal;
    @Schema(description = "总跟单人数")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long followerTotal;
    @Schema(description = "胜率")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal winRate;
    @Schema(description = "标签")
    private String tags;
    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "排序收益率")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal sortEarningRate;
    @Schema(description = "交易账户Id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long tradeAccountId;
    @Schema(description = "跟单人Id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long followerId;

    @Schema(description = "收益率")
    private List<EarningRateVO> earningRates;


}
