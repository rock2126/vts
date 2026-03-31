
package org.trade.agent.vo;

import io.swagger.v3.oas.annotations.media.Schema;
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

	@Schema(description = "已结算佣金")
	private BigDecimal settledCommission;

	@Schema(description = "未结算佣金")
	private BigDecimal unsettledCommission;

	@Schema(description = "交易量")
	private BigDecimal tradingVolume;

	@Schema(description = "已实现盈亏")
	private BigDecimal profitLossAmount;

	// 构造函数
	public CommissionRecordsCountVO() {
		this.settledCommission = BigDecimal.ZERO;
		this.unsettledCommission = BigDecimal.ZERO;
		this.tradingVolume = BigDecimal.ZERO;
		this.profitLossAmount = BigDecimal.ZERO;
	}

}
