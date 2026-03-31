
package org.trade.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.trade.agent.enums.UserTypeEnum;

import java.util.Date;

/**
 * 账户组 实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
@TableName("agent_invitation")
@Schema(description = "invitation对象", description = "代理商邀请")
public class InvitationEntity {


	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	@Schema(description = "账户组")
	private String accountGroupName;

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "账户组ID")
	private Long accountGroupId;

	@Schema(description = "代理商ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long agentId;

	@Schema(description = "备注")
	private String remark;

	@Schema(description = "创建时间")
	private Date createTime;

	@Schema(description = "邀请码")
	private String invitationCode;

	@Schema(description = "用户类型")
	private UserTypeEnum userType;

	@Schema(description = "更新时间")
	private Date updateTime;

	@Schema(description = "是否删除")
	private Integer isDeleted;

}
