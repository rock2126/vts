
package org.trade.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.Date;
import lombok.EqualsAndHashCode;
import org.springblade.core.tenant.mp.TenantEntity;
import org.trade.agent.enums.LevelTypeEnum;
import org.trade.agent.enums.UserTypeEnum;

import jakarta.validation.constraints.NotBlank;

/**
 * 代理商用户 实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
@TableName("agent_users")
@Schema(description = "Users对象")
public class UsersEntity{


	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;
	/**
	 * 等级模式ID
	 */
	@Schema(description = "等级模式ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long levelId;

	@Schema(description = "等级名称")
	private String levelName;

	@Schema(description = "上级代理商")
	private String agentName;
	/**
	 * 用户类型(1普通用户，2代理商)
	 */
	@Schema(description = "用户类型(1普通用户，2代理商)")
	private UserTypeEnum userType;
	/**
	 * 所属代理商ID
	 */
	@Schema(description = "所属代理商ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long agentId;
	/**
	 * 账号
	 */
	@Schema(description = "账号")
	private String userUid;
	/**
	 * 密码
	 */
	@Schema(description = "密码")
	private String password;
	/**
	 * 姓名
	 */
	@Schema(description = "姓名")
	private String userName;
	/**
	 * 邮箱
	 */
	@Schema(description = "邮箱")
	private String email;
	/**
	 * 手机号码区域代码
	 */
	@Schema(description = "手机号码区域代码")
	private String phoneAreaCode;
	/**
	 * 手机
	 */
	@Schema(description = "手机")
	private String phone;
	/**
	 * 钱包余额
	 */
	@Schema(description = "钱包余额")
	private BigDecimal money;

	/**
	 * 提现审核冻结余额
	 */
	@Schema(description = "提现审核冻结余额")
	private BigDecimal frozenMoney;

	@Schema(description = "备注")
	private String remark;

	@Schema(description = "创建时间")
	private Date createTime;

	@Schema(description = "绑定代理时间")
	private Date bindTime;

	@Schema(description = "是否已删除")
	private Integer isDeleted;

	@Schema(description = "代理商等级模式")
	private LevelTypeEnum levelMode;

	@Schema(description = "邀请码")
	private String invitationCode;

	@Schema(description = "姓(姓氏)")
	private String lastName;

	@Schema(description = "名(名字)")
	private String firstName;

}
