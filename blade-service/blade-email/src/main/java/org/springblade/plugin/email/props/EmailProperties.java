package org.springblade.plugin.email.props;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springblade.plugin.email.enums.ProxyTypeEnum;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Email 参数配置类
 * @author Ricky
 * @since 2021/5/10 22:00
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ConfigurationProperties(prefix = "email")
public class EmailProperties {

	/**
	 * 邮箱表示
	 */
	private Long mailId;

	/**
	 * 邮箱地址
	 */
	private String userName;

	/**
	 * 密码
	 */
	private String password;

	/**
	 * 邮箱服务器
	 */
	private String host;

	/**
	 * 邮箱服务器端口
	 */
	private Integer port;

	/**
	 * 邮箱使用的协议
	 */
	private String protocol;

	/**
	 * ssl 协议
	 */
	private boolean enableSsl;

	/**
	 * 是否启用proxy
	 */
	private boolean proxy;

	/**
	 * 代理类型
	 */
	private ProxyTypeEnum proxyType;
	/**
	 * HTTP代理地址
	 */
	private String proxyHost;
	/**
	 * HTTP代理端口
	 */
	private Integer proxyPort;
	/**
	 * HTTP代理用户名
	 */
	private String proxyUserName;
	/**
	 * HTTP代理密码
	 */
	private String proxyPassword;
	/**
	 * Socks代理端口
	 */
	private String socksProxyHost;
	/**
	 * socks代理端口
	 */
	private Integer socksProxyPort;

	/**
	 * 是否开启debug
	 */
	private Boolean enableDebug;

	/**
	 * 编码，默认UTF-8
	 */
	private Charset defaultEncoding = StandardCharsets.UTF_8;

	/**
	 * 超时时间
	 */
	@ApiModelProperty(value = "超时时间")
	private String timeout;

	private Map<String, String> properties;
}
