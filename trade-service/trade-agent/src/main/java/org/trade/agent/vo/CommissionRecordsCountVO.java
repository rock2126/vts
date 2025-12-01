
package org.trade.agent.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.agent.entity.CommissionRecordsEntity;

import java.math.BigDecimal;

/**
 * 代理商返佣记录表 视图实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
public class CommissionRecordsCountVO {

	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "已结算佣金")
	private BigDecimal settledCommission;

	@ApiModelProperty(value = "未结算佣金")
	private BigDecimal unsettledCommission;

	@ApiModelProperty(value = "交易量")
	private BigDecimal tradingVolume;

	@ApiModelProperty(value = "已实现盈亏")
	private BigDecimal profitLossAmount;

	// 构造函数
	public CommissionRecordsCountVO() {
		this.settledCommission = BigDecimal.ZERO;
		this.unsettledCommission = BigDecimal.ZERO;
		this.tradingVolume = BigDecimal.ZERO;
		this.profitLossAmount = BigDecimal.ZERO;
	}

}
