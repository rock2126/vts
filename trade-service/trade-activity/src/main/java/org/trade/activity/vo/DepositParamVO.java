package org.trade.activity.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class DepositParamVO {
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	/**
	 * 订单编号
	 */
	@Schema(description = "订单编号")
	private String orderNo;


	@Schema(description = "通道编号字典值")
	private String channelNoValue;

	@Schema(description = "基准货币单位")
	private String baseCurrency;

	@Schema(description = "通道名称")
	private String channelRevealName;

	@Schema(description = "币种")
	private String symbol;

	@Schema(description = "二维码")
	private String qrCode;

	@Schema(description = "银行名称")
	private String bankName;

	@Schema(description = "客户姓名")
	private String userName;
	/**
	 * 渠头订单编号
	 */
	@Schema(description = "渠道回调订单编号")
	private String channelOrderNo;

	@Schema(description = "渠道手续费")
	private BigDecimal channelHandlingFee;

	@Schema(description = "释放状态1为占用，2为释放，如果是钱包地址，1就是使用中")
	private Integer releaseStatus;


	@Schema(description = "支付通道编号")
	private String channelNo;

	/**
	 * 客户单笔最低手续费
	 */
	@Schema(description = "客户单笔最低手续费")
	private BigDecimal userSingleLeastFee;
	/**
	 *
	 */
	@Schema(description = "客户单笔固定手续费")
	private BigDecimal userSingleFixedFee;
	/**
	 * 客户交易百分比手续费
	 */
	@Schema(description = "客户交易百分比手续费")
	private BigDecimal userTradePercentageFee;


	@Schema(description = "渠道单笔最低手续费")
	private BigDecimal channelSingleLeastFee;

	@Schema(description = "渠道单笔固定手续费")
	private BigDecimal channelSingleFixedFee;

	@Schema(description = "渠道交易百分比手续费")
	private BigDecimal channelTradePercentageFee;

	/**
	 * 客户账户
	 */
	@Schema(description = "客户账户")
	private String account;

	@Schema(description = "用户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long userId;

	@Schema(description = "手续费")
	private BigDecimal handlingFee;

	@Schema(description = "基准货币手续费")
	private BigDecimal baseHandlingFee;
	/**
	 * 交易账户ID
	 */
	@Schema(description = "交易账户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;
	/**
	 * 账户组ID
	 */
	@Schema(description = "账户组组CODE")
	private String groupCode;

	@Schema(description = "账户组名称")
	private String groupName;

	@Schema(description = "支付渠道名称")
	private String channelName;

	@Schema(description = "支付渠道类型")
	private String channelType;
	/**
	 * 订单金额
	 */
	@Schema(description = "订单金额")
	private BigDecimal orderAmount;

	@Schema(description = "基准货币订单金额")
	private BigDecimal baseOrderAmount;

	@Schema(description = "渠道ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long channelId;
	/**
	 * 支付（到账）金额
	 */
	@Schema(description = "到账金额")
	private BigDecimal baseReceiptAmount;

	@Schema(description = "支付到账金额法币")
	private  BigDecimal receiptAmount;

	@Schema(description = "到账时间")
	private Date receiptTime;
	/**
	 * 汇率
	 */
	@Schema(description = "汇率")
	private BigDecimal exchangeRate;

	@Schema(description = "汇差收取百分比")
	private BigDecimal exchangeDifferencePercentage;

	@Schema(description = "汇差收取费用")
	private BigDecimal exchangeDifferenceFee;
	/**
	 *
	 */
	@Schema(description = "渠道入账金额")
	private BigDecimal channelAccountAmount;
	/**
	 *
	 */
	@Schema(description = "渠道结算汇率")
	private BigDecimal channelExchangeRate;

	@Schema(description = "渠道结算货币基准")
	private String channelSettlementCurrency;

	@Schema(description = "充值地址")
	private String address;




	@Schema(description = "创建时间")
	private Date createTime;

	@Schema(description = "更新时间")
	private Date updateTime;
	/**
	 * 备注
	 */
	@Schema(description = "备注")
	private String remark;


	@Schema(description = "交易哈希")
	private String txid;
	/**
	 * 是否删除
	 */
	@JsonIgnore
	@Schema(description = "是否删除")
	private Boolean isDeleted;




}
