package org.springblade.plugin.email.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "EmailPlatFrom对象", description = "平台发件人")
public class EmailPlatFrom extends TenantEntity {

	private static final long serialVersionUID = 1L;

	/**
	 * 邮箱名称
	 */
	@Schema(description = "邮箱名称")
	private String emailName;

	/**
	 * 邮箱地址
	 */
	@Schema(description = "邮箱地址")
	private String userName;
	/**
	 * 密码
	 */
	@Schema(description = "密码")
	private String password;
	/**
	 * 邮箱服务器
	 */
	@Schema(description = "邮箱服务器")
	private String host;

	/**
	 * 邮箱服务器端口
	 */
	@Schema(description = "邮箱服务器端口")
	private Integer port;

	/**
	 * ssl 协议
	 */
	@Schema(description = "ssl协议")
	private Integer enableSsl;

	/**
	 * 超时时间
	 */
	@Schema(description = "超时时间")
	private String timeout;
}
