package org.trade.agent.context;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import org.trade.agent.enums.StatisticPeriodEnum;
import org.trade.agent.enums.TradeDirectionEnum;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class BaseRecordVO {
	@TableField(exist = false)
	private BigDecimal tradeVolume;

	@TableField(exist = false)
	private BigDecimal handlingFee;

	@TableField(exist = false)
	private BigDecimal realizedProfit;

	@TableField(exist = false)
	private BigDecimal netDeposit;

	@TableField(exist = false)
	private String orderNo;

	@TableField(exist = false)
	private String symbol;

	@TableField(exist = false)
	private Long tradeAccountId;

	private Long userId;

	@TableField(exist = false)
	private TradeDirectionEnum tradeDirection;

	@TableField(exist = false)
	private Date createTime;

	@TableField(exist = false)
	private Date openTime;

	@TableField(exist = false)
	private Long currentAgentId;
	@TableField(exist = false)
	private StatisticPeriodEnum periodType;

	@TableField(exist = false)
	private Integer tradeNumber;

	@TableField(exist = false)
	private BigDecimal netValue;
}
