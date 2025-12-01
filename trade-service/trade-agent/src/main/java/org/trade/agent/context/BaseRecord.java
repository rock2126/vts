package org.trade.agent.context;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.agent.enums.StatisticPeriodEnum;
import org.trade.agent.enums.TradeDirectionEnum;

import java.math.BigDecimal;
import java.util.Date;

@Data
public abstract class BaseRecord {

	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	@TableField(exist = false)
	private BigDecimal tradeVolume;

	@TableField(exist = false)
	private BigDecimal handlingFees;

	@TableField(exist = false)
	private BigDecimal realizedProfitLoss;

	@TableField(exist = false)
	private BigDecimal netDeposit;

	@TableField(exist = false)
	private String orderNo;

	@TableField(exist = false)
	private String symbol;

	@TableField(exist = false)
	private Long tradeAccountId;

	@TableField(exist = false)
	private String tradeGroupName;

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

	@TableField(exist = false)
	private String symbolGroupName;

	@TableField(exist = false)
	@ApiModelProperty(value = "上级设置的返佣值")
	private BigDecimal rebateValue;



}
