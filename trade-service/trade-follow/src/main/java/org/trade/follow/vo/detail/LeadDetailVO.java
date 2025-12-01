package org.trade.follow.vo.detail;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class LeadDetailVO implements Serializable {

    @ApiModelProperty(value = "头像")
    private String imageUrl;

    @ApiModelProperty(value = "项目名称")
    private String projectName;

    @ApiModelProperty(value = "描述")
    private String desc;


    @ApiModelProperty(value = "审核状态：0待审核  1=已审核 2=审核拒绝")
    private Integer auditStatus;

    @ApiModelProperty(value = "是否开启带单：1=开启 0=关闭")
    private Integer openFlag;


    @ApiModelProperty(value = "分润总和")
    private BigDecimal shareProfitTotal;

    @ApiModelProperty(value = "跟单人数")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long followerNumber;

    @ApiModelProperty(value = "带单盈亏")
    private BigDecimal profitTotal;
    @ApiModelProperty(value = "分润比例")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal profitSharingRatio;

    @ApiModelProperty(value = "资产要求")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal assetRequirement;

    @ApiModelProperty(value = "今日分润")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal shareProfitToday;

    @ApiModelProperty(value = "昨日分润")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal shareProfitYesterday;


    @ApiModelProperty(value = "入住天数")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long createDayTotal;

    @ApiModelProperty(value = "带单保证金额余额/总资产")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal remainingGuaranteedAmount;

    @ApiModelProperty(value = "资产管理规模")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal assetScaleTotal;
    @ApiModelProperty(value = "交易账户Id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long tradeAccountId;

    /**
     * 利润分成比例限制
     */
    @ApiModelProperty(value = "利润分成比例限制")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal profitSharingRatioLimit;
    /**
     * 最大支持人数限制
     */
    @ApiModelProperty(value = "最大支持人数限制")
    private Integer maxSupportCountLimit;
    /**
     * 资产要求限制
     */
    @ApiModelProperty(value = "资产要求限制")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal assetRequirementLimit;
    /**
     * 资产规模限制
     */
    @ApiModelProperty(value = "资产规模限制")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal assetScaleLimit;
    @ApiModelProperty(value = "最大支持人数")
    private Integer maxSupportCount;
    @ApiModelProperty(value = "资产规模")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal assetScale;
    @ApiModelProperty(value = "带单人分组名称")
    private String groupName;
    @ApiModelProperty(value = "组别")
    private String groupCode;
    @ApiModelProperty(value = "带单项目状态 1:可跟单 2=已满员")
    private Integer status;

}
