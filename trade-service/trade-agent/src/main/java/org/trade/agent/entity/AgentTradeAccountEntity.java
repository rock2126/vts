
package org.trade.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

import lombok.EqualsAndHashCode;
import org.springblade.core.tenant.mp.TenantEntity;

/**
 * 交易账户 实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
@TableName("agent_trade_account")
@Schema(description = "TradeAccount对象", description = "交易账户")
public class AgentTradeAccountEntity {


	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;
	/**
	 * 客户ID
	 */
	@Schema(description = "客户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long userId;
	/**
	 * 账户组ID
	 */
	@Schema(description = "账户组ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long accountGroupId;
	/**
	 * 名称
	 */
	@Schema(description = "名称")
	private String name;
	/**
	 * 余额
	 */
	@Schema(description = "余额")
	private BigDecimal money;
	/**
	 * 货币单位
	 */
	@Schema(description = "货币单位")
	private String currencyUnit;
	/**
	 * 备注
	 */
	@Schema(description = "备注")
	private String remark;

}
