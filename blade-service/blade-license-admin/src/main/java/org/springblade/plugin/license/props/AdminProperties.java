package org.springblade.plugin.license.props;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * license 管理配置项
 */
@Data
@Configuration
@ConfigurationProperties(AdminProperties.PROPERTIES_PREFIX)
public class AdminProperties {
	public static final String PROPERTIES_PREFIX = "blade.plugin.license.admin";

	/**
	 * 是否开启插件
	 */
	private boolean enabled;

}
