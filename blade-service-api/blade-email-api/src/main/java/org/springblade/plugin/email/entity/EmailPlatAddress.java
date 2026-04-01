package org.springblade.plugin.email.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.core.tenant.mp.TenantEntity;

/**
 * 平台收件人配置 实体类
 *
 * @author Ricky
 * @since 2020-02-28
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName(value = "blade_email_plat_address", autoResultMap = true)
@Schema(description = "EmailPlatAddress对象")

public class EmailPlatAddress extends TenantEntity {

	private static final long serialVersionUID = 1L;

	/**
	 * 名称
	 */
	@Schema(description = "名称")
	private String name;
	/**
	 * 描述
	 */
	@Schema(description = "描述")
	private String groupDesc;

	/**
	 * 成员
	 */
	@Schema(description = "成员")
	private String groupElement;

	/**
	 * 成员
	 */
	@Schema(description = "成员")
	@TableField(exist = false)
	private String[] groupElements;
}
