package org.trade.agent.context;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class FundRecords {
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	private Long id;

	/**
	 * 代理商ID
	 */
	@ApiModelProperty(value = "代理商ID")
	private Long userId;
	/**
	 * 交易类型（0-入金，1-出金）
	 */
	@ApiModelProperty(value = "交易类型（0-入金，1-出金）")
	private Integer transactionType;
	/**
	 * 交易账户ID
	 */
	@ApiModelProperty(value = "交易账户ID")
	private Long tradeAccountId;
	/**
	 * 交易金额
	 */
	@ApiModelProperty(value = "交易金额")
	private BigDecimal amount;
	/**
	 * 到账时间
	 */
	@ApiModelProperty(value = "到账时间")
	private Date receiptTime;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;

	@ApiModelProperty(value = "0为未结算，1为已结算")
	private Integer status;


	@ApiModelProperty(value = "账户组名称")
	private String accountGroupName;

}
