
package org.trade.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import lombok.EqualsAndHashCode;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.Date;

import org.trade.agent.context.BaseRecord;

/**
 * 资金出入金记录表 实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("agent_fund_records")
@Schema(description = "FundRecords对象")
public class FundRecordsEntity extends BaseRecord {

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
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

}
