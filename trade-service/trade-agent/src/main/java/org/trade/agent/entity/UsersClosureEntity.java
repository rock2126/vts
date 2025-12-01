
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

import java.util.Date;

/**
 * 代理商闭包表 实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
@TableName("agent_users_closure")
@ApiModel(value = "UsersClosure对象", description = "代理商闭包表")
public class UsersClosureEntity {
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;
	/**
	 * 祖先代理商ID
	 */
	@ApiModelProperty(value = "祖先代理商ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long ancestor;
	/**
	 * 后代代理商ID
	 */
	@ApiModelProperty(value = "后代代理商ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long descendant;
	/**
	 * 深度（层级）
	 */
	@ApiModelProperty(value = "深度（层级）")
	private Long depth;

	@ApiModelProperty(value = "创建时间")
	private Date createTime;

}
