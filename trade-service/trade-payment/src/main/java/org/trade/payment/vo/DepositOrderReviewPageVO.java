package org.trade.payment.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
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
@EqualsAndHashCode(callSuper = false)
@Schema(description = "DepositOrder对象")
public class DepositOrderReviewPageVO extends DepositOrderEntity {

	@Schema(description = "主键ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long id;

	@Schema(description = "渠道类型")
	private String channelNo;

	@Schema(description = "客户账号")
	private String account;

	@Schema(description = "资源地址",hidden = true)
	private String address;

	@Schema(description = "支付凭证状态:SUBMIT/未提交,NOSUBMIT/已提交")
	private CertificateSatusEnum certificateStatus;

	@Schema(description = "交易账户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;

	@Schema(description = "基准货币单位")
	private String baseCurrency;

	@Schema(description = "订单金额")
	private BigDecimal baseOrderAmount;

	@Schema(description = "支付金额法币")
	private BigDecimal receiptAmount;

	@Schema(description = "支付金额基准")
	private BigDecimal baseReceiptAmount;

	@Schema(description = "资源账号")
	private String resouceAccount;

	@Schema(description = "汇率")
	private BigDecimal exchangeRate;

	@Schema(description = "订单编号")
	private String orderNo;

	@Schema(description = "法币")
	private String symbol;

	@Schema(description = "更新时间")
	private Date updateTime;

	@Schema(description = "创建时间")
	private Date createTime;

	@Schema(description = "到账时间")
	private  Date receiptTime;

	@Schema(description = "备注")
	private String remark;

	@Schema(description = "凭证图片")
	private String certificateUrl;




}
