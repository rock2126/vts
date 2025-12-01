
package org.trade.crm.vo.save;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.crm.enums.UsableStatus;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.Date;

/**
 * 经理用户 视图实体类
 *
 * @author trade
 * @since 2024-05-19
 */
@Data
public class ClientSaveVO implements Serializable {
	private static final long serialVersionUID = 1L;

	// ------------------------------- 用户信息 -------------------------------

	/**
	 * 主健ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主健ID")
	private Long id;
	/**
	 * 账号
	 */
//	@NotBlank(message = "{param.not_null}")
//	@ApiModelProperty(value = "账号", required = true)
//	private String account;
	/**
	 * 密码
	 */
	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "密码")
	private String password;
	/**
	 * 昵称
	 */
	@ApiModelProperty(value = "昵称")
	private String name;
	/**
	 * 真名
	 */
	@ApiModelProperty(value = "真名")
	private String realName;
	/**
	 * 头像
	 */
	@ApiModelProperty(value = "头像")
	private String avatar;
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
	 * 生日
	 */
	@ApiModelProperty(value = "生日")
	private Date birthday;
	/**
	 * 性别
	 */
	@ApiModelProperty(value = "性别")
	private Integer sex;
	/**
	 * 状态
	 */
	@ApiModelProperty(value = "状态")
	private UsableStatus status;

	// ------------------------------- 客户信息 -------------------------------

	/**
	 * 客户组ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "客户组ID")
	private Long clientGroupId;
	/**
	 * 国家
	 */
	@ApiModelProperty(value = "国家")
	private String country;
	/**
	 * 地址
	 */
	@ApiModelProperty(value = "地址")
	private String address;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;


	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "账户组ID")
	private Long accountGroupId;


	@ApiModelProperty(value = "用户类型")
	private Integer userType;

	@ApiModelProperty(value = "渠道名称")
	private String channelName;

	@ApiModelProperty(value = "渠道Id")
	private Long channelId;




}
