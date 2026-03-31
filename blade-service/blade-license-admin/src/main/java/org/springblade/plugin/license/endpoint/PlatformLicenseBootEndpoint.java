package org.springblade.plugin.license.endpoint;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springblade.plugin.license.endpoint.PlatformLicenseEndpoint;
import org.springblade.plugin.license.props.AdminProperties;
import org.springblade.plugin.license.service.IPlatformLicenseService;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.plugin.license.service.IPlatformTradeAmountService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import static org.springblade.core.plugin.license.common.constant.UtilConstant.APPLICATION_LICENSE_NAME;

/**
 * License管理-平台授权管理 控制器
 *
 * @author zhaoxz
 * @since 2022-07-03
 */
@AutoConfiguration
@ConditionalOnProperty(value = AdminProperties.PROPERTIES_PREFIX + ".enabled", havingValue = "true")
@RestController
@RequestMapping(APPLICATION_LICENSE_NAME + "/platform-license")
@ApiIgnore
@Tag(name = "License管理-平台授权管理", name = "License管理-平台授权管理接口")
public class PlatformLicenseBootEndpoint extends PlatformLicenseEndpoint {

	public PlatformLicenseBootEndpoint(IPlatformLicenseService licenseService, BladeRedis bladeRedis, IPlatformTradeAmountService platformTradeAmountService) {
		super(licenseService, bladeRedis, platformTradeAmountService);
	}

}
