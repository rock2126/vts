
package org.trade.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 账户组 实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
@TableName("agent_account_group_symbols")
@Schema(description = "AgentAccountGroupSymbols对象", description = "账户组交易对")
public class AgentAccountGroupSymbols {

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "组别ID")
	private Long accountGroupId;

	@Schema(description = "组名称")
	private String symbols;

	@Schema(description = "是否已删除")
	private Integer isDeleted;

	@Schema(description = "状态")
	private Integer status;

}
