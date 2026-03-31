
package org.trade.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import org.springblade.core.tenant.mp.TenantEntity;

/**
 * 账户组 实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
@TableName("agent_account_group")
@Schema(description = "AccountGroup对象", description = "账户组")
public class AgentAccountGroupEntity{

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;
	/**
	 * 组别
	 */
	@Schema(description = "组别")
	private String groupCode;
	/**
	 * 组名称
	 */
	@Schema(description = "组名称")
	private String groupName;
	/**
	 * 备注
	 */
	@Schema(description = "备注")
	private String remark;


	@Schema(description = "是否模拟")
	private Integer isSimulate;

	@Schema(description = "是否已删除")
	private Integer isDeleted;

}
