package org.springblade.plugin.email.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.core.tenant.mp.TenantEntity;

/**
 * 平台收件人配置 实体类
 *
 * @author Ricky
 * @since 2020-02-28
 */
@Data
@TableName(value = "blade_email_plat_address", autoResultMap = true)
@ApiModel(value = "EmailPlatAddress对象", description = "平台收件人")

public class EmailPlatAddress extends TenantEntity {

	private static final long serialVersionUID = 1L;

	/**
	 * 名称
	 */
	@ApiModelProperty(value = "名称")
	private String name;
	/**
	 * 描述
	 */
	@ApiModelProperty(value = "描述")
	private String groupDesc;

	/**
	 * 成员
	 */
	@ApiModelProperty(value = "成员")
	private String groupElement;

	/**
	 * 成员
	 */
	@ApiModelProperty(value = "成员")
	@TableField(exist = false)
	private String[] groupElements;
}
