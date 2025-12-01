
package org.trade.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.math.BigDecimal;
import java.util.Date;
import lombok.EqualsAndHashCode;
import org.springblade.core.tenant.mp.TenantEntity;
import org.springframework.format.annotation.DateTimeFormat;
import org.trade.agent.enums.RebateTypeEnum;
import org.trade.agent.enums.SettlementStatusEnum;
import org.trade.agent.enums.StatisticPeriodEnum;
import org.trade.agent.enums.TradeDirectionEnum;

/**
 * 代理商返佣记录表 实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
@TableName("agent_commission_records")
@ApiModel(value = "CommissionRecords对象", description = "代理商返佣记录表")
public class CommissionRecordsEntity{

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	@ApiModelProperty(value = "客户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long userId;
	/**
	 *
	 */
	@ApiModelProperty(value = "代理商ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long agentId;
	/**
	 * 客户姓名
	 */
	@ApiModelProperty(value = "客户姓名")
	private String userName;
	/**
	 * 客户UID
	 */
	@ApiModelProperty(value = "客户UID")
	private String userUid;
	/**
	 * 订单号
	 */
	@ApiModelProperty(value = "订单号")
	private String orderNo;
	/**
	 * 交易账户
	 */
	@ApiModelProperty(value = "交易账户")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;

	/**
	 * 交易品种
	 */
	@ApiModelProperty(value = "交易品种")
	private String symbol;
	/**
	 * 交易方向（0-买入；1-卖出）
	 */
	@ApiModelProperty(value = "交易方向（BUY-买入；SELL-卖出）")
	private TradeDirectionEnum tradeDirection;
	/**
	 * 交易手数
	 */
	@ApiModelProperty(value = "交易手数")
	private BigDecimal tradeVolume;

	/**
	 * 交易手续费
	 */
	@ApiModelProperty(value = "交易手续费")
	private BigDecimal handlingFee;
	/**
	 * 已实现盈亏
	 */
	@ApiModelProperty(value = "已实现盈亏")
	private BigDecimal realizedProfitLoss;

	@ApiModelProperty(value = "净入金")
	private BigDecimal netDeposit;
	/**
	 * 获得返佣客户
	 */
	@ApiModelProperty(value = "获得返佣客户")
	private String rebateCustomer;
	/**
	 * 返佣佣金
	 */
	@ApiModelProperty(value = "返佣佣金")
	private BigDecimal rebateCommission;
	/**
	 * 奖励方式（0-固定金额；1-点差百分比；2-盈亏百分比；3-净入金百分比）
	 */
	@ApiModelProperty(value = "奖劢方式（FIXED_AMOUNT-固定金额；NET_DEPOSIT_PERCENTAGE-净入金百分比；FEE_PERCENTAGE-手续费百分比；PROFIT_LOSS_PERCENTAGE-盈亏百分比）")
	private RebateTypeEnum rebateType;
	/**
	 * 开仓时间
	 */
	@ApiModelProperty(value = "开仓时间")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date openTime;

	@ApiModelProperty(value = "创建时间")
	private Date createTime;

	/**
	 * 平仓时间
	 */
	@ApiModelProperty(value = "平仓时间")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date closeTime;
	/**
	 * 结算时间
	 */
	@ApiModelProperty(value = "结算时间")
	private Date settlementTime;

	@ApiModelProperty(value = "返佣层级模式 (single,multiple)")
	private String levelMode;
	/**
	 * 结算状态（0-未结算；1-已结算）
	 */
	@ApiModelProperty(value = "结算状态（UNSETTLED-未结算；SETTLED-已结算）")
	private SettlementStatusEnum settlementStatus;

	@ApiModelProperty(value = "是否已删除")
	private Integer isDeleted;

	@ApiModelProperty(value = "订单时间，统计周期触发用")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date orderTime;

//	@ApiModelProperty(value = "返佣配置ID，返佣结算触发时用来查询最新的统计周期")
//	private Long rebateConfigId;

	@ApiModelProperty(value = "统计周期（DAY-天；WEEK-周；MONTH-月；QUARTER-季度,REAL-TIME实时）")
	private StatisticPeriodEnum statisticPeriod;

	@ApiModelProperty(value = "上级设置的返佣值")
	private BigDecimal rebateValue;

	@ApiModelProperty(value = "账户组名称")
	private String accountGroupName;

}
