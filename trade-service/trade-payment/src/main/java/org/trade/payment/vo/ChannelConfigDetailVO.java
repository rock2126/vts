package org.trade.payment.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.payment.dto.ChannelLanguageAddDTO;
import org.trade.payment.enums.ChannelStatusEnum;
import org.trade.payment.enums.CollectionTypeEnum;
import org.trade.payment.enums.FundsTypeTypeEnum;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@ApiModel(value = "ChannelConfig详情", description = "ChannelConfig详情")
public class ChannelConfigDetailVO {
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	private Long id;

	@ApiModelProperty(value = "资金类型")
	private FundsTypeTypeEnum fundsType;

	@ApiModelProperty(value = "渠道通道编号")
	private String channelNo;

	@ApiModelProperty(value = "渠道名称")
	private String channelName;

	@ApiModelProperty(value = "渠道汇率")
	private BigDecimal channelExchangeRate;

	@ApiModelProperty(value = "渠道名称展示字段")
	private String channelRevealName;


	@ApiModelProperty(value = "汇率ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long exchangeRateId;


	@ApiModelProperty(value = "支付通道编号值")
	private String channelNoValue;


	@ApiModelProperty(value = "渠道类型")
	private String channelType;




	@ApiModelProperty(value = "渠道交易类型")
	private CollectionTypeEnum collectionType;


	/**
	 * 出入金币种
	 */
	@ApiModelProperty(value = "出入金币种")
	private String symbol;
	/**
	 * 基准货币
	 */
	@ApiModelProperty(value = "平台基准货币")
	private String baseCurrency;

	@ApiModelProperty(value = "渠道结算结准货币")
	private String channelSettlementCurrency;
	/**
	 * 渠道排序
	 */
	@ApiModelProperty(value = "渠道排序")
	private Short channelSort;
	/**
	 * 渠道单笔固定手续费
	 */
	@ApiModelProperty(value = "渠道单笔固定手续费")
	private BigDecimal channelSingleFixedFee;
	/**
	 * 渠道交易百分比手续费
	 */
	@ApiModelProperty(value = "渠道交易百分比手续费")
	private BigDecimal channelTradePercentageFee;



	@ApiModelProperty(value = "渠道图标URL地址")
	private String channelIcon;


	/**
	 * 客户单笔最低手续费
	 */
	@ApiModelProperty(value = "客户单笔最低手续费")
	private BigDecimal userSingleLeastFee;
	/**
	 *
	 */
	@ApiModelProperty(value = "客户单笔固定手续费")
	private BigDecimal userSingleFixedFee;
	/**
	 * 客户交易百分比手续费
	 */
	@ApiModelProperty(value = "客户交易百分比手续费")
	private BigDecimal userTradePercentageFee;

	@ApiModelProperty(value = "汇率收取百分比")
	private BigDecimal userExchangeDifferencePercentage;


	/**
	 * 交易单笔最低手续费
	 */
	@ApiModelProperty(value = "交易单笔最低手续费")
	private BigDecimal channelSingleLeastFee;

	/**
	 * 单笔入金限制起始金额
	 */
	@ApiModelProperty(value = "单笔入金限制起始金额 ")
	private BigDecimal singleAmountMin;
	/**
	 * 单笔入金限制最大金额
	 */
	@ApiModelProperty(value = "单笔入金限制最大金额 ")
	private BigDecimal singleAmountMax;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;


	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	private Date createTime;


	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	private Date updateTime;


	@ApiModelProperty(value = "渠道商户号")
	private String channelMenchantNo;

	@ApiModelProperty(value = "渠道秘钥")
	private String  channelApiKey;

	@ApiModelProperty(value = "渠道网关")
	private String channelApiUrl;

	@ApiModelProperty(value = "开关状态")
	private ChannelStatusEnum status;

	@ApiModelProperty(value = "渠道多语言列表")
	private List<ChannelLanguageAddDTO> channelLanguageAddDTOList;

}
