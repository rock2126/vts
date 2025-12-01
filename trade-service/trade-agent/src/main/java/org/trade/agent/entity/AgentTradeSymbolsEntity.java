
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
 * 交易品种 实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
@TableName("agent_trade_symbols")
@ApiModel(value = "TradeSymbols对象", description = "交易品种")
public class AgentTradeSymbolsEntity {


	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;
	/**
	 * 品种名称
	 */
	@ApiModelProperty(value = "品种名称")
	private String symbol;
	/**
	 * 别名
	 */
	@ApiModelProperty(value = "别名")
	private String alias;
	/**
	 * 品种组ID
	 */
	@ApiModelProperty(value = "品种组ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long symbolGroupId;
	/**
	 * 品种小数位
	 */
	@ApiModelProperty(value = "品种小数位")
	private Integer symbolDecimal;

	@ApiModelProperty(value = "状态")
	private Integer status;
	/**
	 * 分类
	 */
	@ApiModelProperty(value = "分类")
	private String classify;
	/**
	 * 图标
	 */
	@ApiModelProperty(value = "图标")
	private String imgUrl;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;

	@ApiModelProperty(value = "是否已删除")
	private Integer isDeleted;

}
