
package org.trade.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import org.springblade.core.tenant.mp.TenantEntity;

/**
 * 交易品种组 实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
@TableName("agent_trade_symbol_group")
@ApiModel(value = "TradeSymbolGroup对象", description = "交易品种组")
public class AgentTradeSymbolGroupEntity{

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	/**
	 * 父级ID
	 */
	@ApiModelProperty(value = "父级ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long parentId;
	/**
	 * 组名称
	 */
	@ApiModelProperty(value = "组名称")
	private String groupName;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;

}
