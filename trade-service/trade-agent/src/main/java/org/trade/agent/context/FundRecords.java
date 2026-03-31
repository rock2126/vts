package org.trade.agent.context;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class FundRecords {
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主键")
	private Long id;

	/**
	 * 代理商ID
	 */
	@Schema(description = "代理商ID")
	private Long userId;
	/**
	 * 交易类型（0-入金，1-出金）
	 */
	@Schema(description = "交易类型（0-入金，1-出金）")
	private Integer transactionType;
	/**
	 * 交易账户ID
	 */
	@Schema(description = "交易账户ID")
	private Long tradeAccountId;
	/**
	 * 交易金额
	 */
	@Schema(description = "交易金额")
	private BigDecimal amount;
	/**
	 * 到账时间
	 */
	@Schema(description = "到账时间")
	private Date receiptTime;
	/**
	 * 备注
	 */
	@Schema(description = "备注")
	private String remark;

	@Schema(description = "0为未结算，1为已结算")
	private Integer status;


	@Schema(description = "账户组名称")
	private String accountGroupName;

}
