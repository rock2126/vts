package org.trade.crm.constant;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "tencent.faceid")
public class TencentFaceidProperties {

	/**
	 * secretId
	 */
	private String secretId;

	/**
	 * secretKey
	 */
	private String secretKey;

	private String ruleId;

	private String region;

}
