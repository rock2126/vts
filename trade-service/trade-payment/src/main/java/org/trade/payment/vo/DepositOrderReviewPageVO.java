package org.trade.payment.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.payment.entity.DepositOrderEntity;
import org.trade.payment.enums.CertificateSatusEnum;
import org.trade.payment.enums.DOrdrderSatusEnum;
import org.trade.payment.enums.PaySatusEnum;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 入金订单表 实体类
 *
 * @author sam
 * @since 2024-12-11
 */
@Data
@ApiModel(value = "DepositOrder对象", description = "入金订单表")
public class DepositOrderReviewPageVO extends DepositOrderEntity {

	@ApiModelProperty(value = "主键ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long id;

	@ApiModelProperty(value = "渠道类型")
	private String channelNo;

	@ApiModelProperty(value = "客户账号")
	private String account;

	@ApiModelProperty(value = "资源地址",hidden = true)
	private String address;

	@ApiModelProperty(value = "支付凭证状态:SUBMIT/未提交,NOSUBMIT/已提交")
	private CertificateSatusEnum certificateStatus;

	@ApiModelProperty(value = "交易账户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;

	@ApiModelProperty(value = "基准货币单位")
	private String baseCurrency;

	@ApiModelProperty(value = "订单金额")
	private BigDecimal baseOrderAmount;

	@ApiModelProperty(value = "支付金额法币")
	private BigDecimal receiptAmount;

	@ApiModelProperty(value = "支付金额基准")
	private BigDecimal baseReceiptAmount;

	@ApiModelProperty(value = "资源账号")
	private String resouceAccount;

	@ApiModelProperty(value = "汇率")
	private BigDecimal exchangeRate;

	@ApiModelProperty(value = "订单编号")
	private String orderNo;

	@ApiModelProperty(value = "法币")
	private String symbol;

	@ApiModelProperty("更新时间")
	private Date updateTime;

	@ApiModelProperty(value = "创建时间")
	private Date createTime;

	@ApiModelProperty(value = "到账时间")
	private  Date receiptTime;

	@ApiModelProperty(value = "备注")
	private String remark;

	@ApiModelProperty(value = "凭证图片")
	private String certificateUrl;




}
