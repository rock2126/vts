package org.trade.follow.vo.detail;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class LeadDetailVO implements Serializable {

    @Schema(description = "头像")
    private String imageUrl;

    @Schema(description = "项目名称")
    private String projectName;

    @Schema(description = "描述")
    private String desc;


    @Schema(description = "审核状态：0待审核  1=已审核 2=审核拒绝")
    private Integer auditStatus;

    @Schema(description = "是否开启带单：1=开启 0=关闭")
    private Integer openFlag;


    @Schema(description = "分润总和")
    private BigDecimal shareProfitTotal;

    @Schema(description = "跟单人数")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long followerNumber;

    @Schema(description = "带单盈亏")
    private BigDecimal profitTotal;
    @Schema(description = "分润比例")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal profitSharingRatio;

    @Schema(description = "资产要求")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal assetRequirement;

    @Schema(description = "今日分润")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal shareProfitToday;

    @Schema(description = "昨日分润")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal shareProfitYesterday;


    @Schema(description = "入住天数")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long createDayTotal;

    @Schema(description = "带单保证金额余额/总资产")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal remainingGuaranteedAmount;

    @Schema(description = "资产管理规模")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal assetScaleTotal;
    @Schema(description = "交易账户Id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long tradeAccountId;

    /**
     * 利润分成比例限制
     */
    @Schema(description = "利润分成比例限制")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal profitSharingRatioLimit;
    /**
     * 最大支持人数限制
     */
    @Schema(description = "最大支持人数限制")
    private Integer maxSupportCountLimit;
    /**
     * 资产要求限制
     */
    @Schema(description = "资产要求限制")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal assetRequirementLimit;
    /**
     * 资产规模限制
     */
    @Schema(description = "资产规模限制")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal assetScaleLimit;
    @Schema(description = "最大支持人数")
    private Integer maxSupportCount;
    @Schema(description = "资产规模")
    @JsonSerialize(using = BigDecimalSerialize.class)
    private BigDecimal assetScale;
    @Schema(description = "带单人分组名称")
    private String groupName;
    @Schema(description = "组别")
    private String groupCode;
    @Schema(description = "带单项目状态 1:可跟单 2=已满员")
    private Integer status;

}
