package org.trade.follow.vo.detail;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;
import java.util.List;

@Data
public class LeadPlazaVO {
    @ApiModelProperty(value = "带单人Id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long leadId;

    @ApiModelProperty(value = "是否本人")
    private Integer selfFlag;

    @ApiModelProperty(value = "带单人名称")
    private String leadName;
    @ApiModelProperty(value = "跟单人数")
    private Integer followerNumber;

    @ApiModelProperty(value = "最大跟随人数限制")
    private Integer maxSupportCount;

    @ApiModelProperty(value = "交易分组名称")
    private String accountGroupName;
    @ApiModelProperty(value = "组别")
    private String groupCode;

    @ApiModelProperty(value = "头像")
    private String imageUrl;
    @ApiModelProperty(value = "带单盈亏")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal leadProfit;
    @ApiModelProperty(value = "收益率")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal earningRate;
    @ApiModelProperty(value = "累计盈亏")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal profitTotal;
    @ApiModelProperty(value = "交易总数")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long tradeTotal;
    @ApiModelProperty(value = "总跟单人数")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long followerTotal;
    @ApiModelProperty(value = "胜率")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal winRate;
    @ApiModelProperty(value = "标签")
    private String tags;
    @ApiModelProperty(value = "状态")
    private Integer status;

    @ApiModelProperty(value = "排序收益率")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal sortEarningRate;
    @ApiModelProperty(value = "交易账户Id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long tradeAccountId;
    @ApiModelProperty(value = "跟单人Id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long followerId;

    @ApiModelProperty(value = "收益率")
    private List<EarningRateVO> earningRates;


}
