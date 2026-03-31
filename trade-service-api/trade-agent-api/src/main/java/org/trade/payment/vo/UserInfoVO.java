package org.trade.payment.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

@Data
public class UserInfoVO {
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;
	/**
	 * 等级模式ID
	 */
	@Schema(description = "等级模式ID")
	private Long levelId;

	/**
	 * 所属代理商ID
	 */
	@Schema(description = "所属代理商ID")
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
	private Long money;

	@Schema(description = "备注")
	private String remark;

	@Schema(description = "创建时间")
	private Date createTime;

	@Schema(description = "是否已删除")
	private Integer isDeleted;

	@Schema(description = "用户类型，1代表正常用户,4代理商,5代理商邀请用户")
	private Integer userType;

}
