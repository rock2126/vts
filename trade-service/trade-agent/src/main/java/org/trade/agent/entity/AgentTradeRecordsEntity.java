
package org.trade.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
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
@TableName("agent_trade_records")
@ApiModel(value = "TradeRecords对象", description = "交易记录表")
public class AgentTradeRecordsEntity extends BaseRecord {

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;
	/**
	 * 用户ID
	 */
	@ApiModelProperty(value = "用户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long userId;
	/**
	 * 交易账户
	 */
	@ApiModelProperty(value = "交易账户")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;

	@ApiModelProperty(value = "交易账户组")
	@JsonSerialize(using = ToStringSerializer.class)
	private String tradeGroupName;
	/**
	 * 交易方向(1买，2卖)
	 */
	@ApiModelProperty(value = "交易方向(SELL卖，BUY买)")
	private TradeDirectionEnum tradeDirection;
	/**
	 * 交易手数
	 */
	@ApiModelProperty(value = "交易手数")
	private BigDecimal tradeVolume;
	/**
	 * 盈亏
	 */
	@ApiModelProperty(value = "盈亏")
	private BigDecimal realizedProfitLoss;

	@ApiModelProperty(value = "0为未结算，1为已结算")
	private Integer status;

	@ApiModelProperty(value = "订单号")
	private String orderNo;

	@ApiModelProperty(value = "交易品种")
	private String symbol;

	@ApiModelProperty(value = "开仓时间")
	private Date openTime;

	@ApiModelProperty(value = "平仓时间")
	private Date createTime;

	@ApiModelProperty(value = "手续费")
	private BigDecimal handlingFees;

}
