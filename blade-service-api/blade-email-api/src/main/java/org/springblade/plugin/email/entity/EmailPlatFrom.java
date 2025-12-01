package org.springblade.plugin.email.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.core.tenant.mp.TenantEntity;

/**
 * 平台发件人配置实体类
 *
 * @author Ricky
 * @since 2020-02-23
 */
@Data
@TableName("blade_email_plat_from")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "EmailPlatFrom对象", description = "平台发件人")
public class EmailPlatFrom extends TenantEntity {

	private static final long serialVersionUID = 1L;

	/**
	 * 邮箱名称
	 */
	@ApiModelProperty(value = "邮箱名称")
	private String emailName;

	/**
	 * 邮箱地址
	 */
	@ApiModelProperty(value = "邮箱地址")
	private String userName;
	/**
	 * 密码
	 */
	@ApiModelProperty(value = "密码")
	private String password;
	/**
	 * 邮箱服务器
	 */
	@ApiModelProperty(value = "邮箱服务器")
	private String host;

	/**
	 * 邮箱服务器端口
	 */
	@ApiModelProperty(value = "邮箱服务器端口")
	private Integer port;

	/**
	 * ssl 协议
	 */
	@ApiModelProperty(value = "ssl协议")
	private Integer enableSsl;

	/**
	 * 超时时间
	 */
	@ApiModelProperty(value = "超时时间")
	private String timeout;
}
