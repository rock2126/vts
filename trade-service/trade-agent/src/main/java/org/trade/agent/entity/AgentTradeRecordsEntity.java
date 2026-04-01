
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
import org.trade.agent.enums.TradeDirectionEnum;

/**
 * 交易记录表 实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("agent_trade_records")
@Schema(description = "TradeRecords对象")
public class AgentTradeRecordsEntity extends BaseRecord {

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;
	/**
	 * 用户ID
	 */
	@Schema(description = "用户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long userId;
	/**
	 * 交易账户
	 */
	@Schema(description = "交易账户")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;

	@Schema(description = "交易账户组")
	@JsonSerialize(using = ToStringSerializer.class)
	private String tradeGroupName;
	/**
	 * 交易方向(1买，2卖)
	 */
	@Schema(description = "交易方向(SELL卖，BUY买)")
	private TradeDirectionEnum tradeDirection;
	/**
	 * 交易手数
	 */
	@Schema(description = "交易手数")
	private BigDecimal tradeVolume;
	/**
	 * 盈亏
	 */
	@Schema(description = "盈亏")
	private BigDecimal realizedProfitLoss;

	@Schema(description = "0为未结算，1为已结算")
	private Integer status;

	@Schema(description = "订单号")
	private String orderNo;

	@Schema(description = "交易品种")
	private String symbol;

	@Schema(description = "开仓时间")
	private Date openTime;

	@Schema(description = "平仓时间")
	private Date createTime;

	@Schema(description = "手续费")
	private BigDecimal handlingFees;

}
