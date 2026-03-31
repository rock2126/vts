package org.springblade.system.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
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
@Schema(description = "查询用户账号", description = "查询用户账号")
public class SelectUserAccountVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 账户、邮箱、手机号
	 */
	@NotNull
	@Schema(description = "账户、邮箱、手机号", requiredMode = Schema.RequiredMode.REQUIRED)
	private String accountEmailPhone;

	/**
	 * 客户ID、用户ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "客户ID、用户ID")
	private Long userId;
}
