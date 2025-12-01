
package org.trade.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.math.BigDecimal;
import java.util.Date;
import lombok.EqualsAndHashCode;
import org.springblade.core.tenant.mp.TenantEntity;
import org.trade.agent.enums.LevelTypeEnum;
import org.trade.agent.enums.UserTypeEnum;

import javax.validation.constraints.NotBlank;

/**
 * 代理商用户 实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
@TableName("agent_users")
@ApiModel(value = "Users对象", description = "代理商用户")
public class UsersEntity{


	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;
	/**
	 * 等级模式ID
	 */
	@ApiModelProperty(value = "等级模式ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long levelId;

	@ApiModelProperty(value = "等级名称")
	private String levelName;

	@ApiModelProperty(value = "上级代理商")
	private String agentName;
	/**
	 * 用户类型(1普通用户，2代理商)
	 */
	@ApiModelProperty(value = "用户类型(1普通用户，2代理商)")
	private UserTypeEnum userType;
	/**
	 * 所属代理商ID
	 */
	@ApiModelProperty(value = "所属代理商ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long agentId;
	/**
	 * 账号
	 */
	@ApiModelProperty(value = "账号")
	private String userUid;
	/**
	 * 密码
	 */
	@ApiModelProperty(value = "密码")
	private String password;
	/**
	 * 姓名
	 */
	@ApiModelProperty(value = "姓名")
	private String userName;
	/**
	 * 邮箱
	 */
	@ApiModelProperty(value = "邮箱")
	private String email;
	/**
	 * 手机号码区域代码
	 */
	@ApiModelProperty(value = "手机号码区域代码")
	private String phoneAreaCode;
	/**
	 * 手机
	 */
	@ApiModelProperty(value = "手机")
	private String phone;
	/**
	 * 钱包余额
	 */
	@ApiModelProperty(value = "钱包余额")
	private BigDecimal money;

	@ApiModelProperty(value = "备注")
	private String remark;

	@ApiModelProperty(value = "创建时间")
	private Date createTime;

	@ApiModelProperty(value = "绑定代理时间")
	private Date bindTime;

	@ApiModelProperty(value = "是否已删除")
	private Integer isDeleted;

	@ApiModelProperty(value = "代理商等级模式")
	private LevelTypeEnum levelMode;

	@ApiModelProperty(value = "邀请码")
	private String invitationCode;

	@ApiModelProperty(value = "姓(姓氏)")
	private String lastName;

	@ApiModelProperty(value = "名(名字)")
	private String firstName;

}
