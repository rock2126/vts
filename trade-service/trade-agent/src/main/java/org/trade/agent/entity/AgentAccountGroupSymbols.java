
package org.trade.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 账户组 实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
@TableName("agent_account_group_symbols")
@ApiModel(value = "AgentAccountGroupSymbols对象", description = "账户组交易对")
public class AgentAccountGroupSymbols {

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "组别ID")
	private Long accountGroupId;

	@ApiModelProperty(value = "组名称")
	private String symbols;

	@ApiModelProperty(value = "是否已删除")
	private Integer isDeleted;

	@ApiModelProperty(value = "状态")
	private Integer status;

}
