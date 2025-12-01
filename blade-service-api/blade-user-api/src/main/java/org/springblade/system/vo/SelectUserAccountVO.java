package org.springblade.system.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 查询用户账号
 *
 * @author trade
 * @since 2024-05-11
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "查询用户账号", description = "查询用户账号")
public class SelectUserAccountVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 账户、邮箱、手机号
	 */
	@NotNull
	@ApiModelProperty(value = "账户、邮箱、手机号", required = true)
	private String accountEmailPhone;

	/**
	 * 客户ID、用户ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "客户ID、用户ID")
	private Long userId;
}
