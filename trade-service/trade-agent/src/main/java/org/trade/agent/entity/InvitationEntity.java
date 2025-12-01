
package org.trade.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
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
@ApiModel(value = "invitation对象", description = "代理商邀请")
public class InvitationEntity {


	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	@ApiModelProperty(value = "账户组")
	private String accountGroupName;

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "账户组ID")
	private Long accountGroupId;

	@ApiModelProperty(value = "代理商ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long agentId;

	@ApiModelProperty(value = "备注")
	private String remark;

	@ApiModelProperty(value = "创建时间")
	private Date createTime;

	@ApiModelProperty(value = "邀请码")
	private String invitationCode;

	@ApiModelProperty(value = "用户类型")
	private UserTypeEnum userType;

	@ApiModelProperty(value = "更新时间")
	private Date updateTime;

	@ApiModelProperty(value = "是否删除")
	private Integer isDeleted;

}
