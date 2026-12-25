package org.springblade.plugin.license.config;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.utils.Func;
import org.springblade.plugin.license.entity.CurrentAuthInfo;
import org.springblade.plugin.license.service.ICurrentAuthInfoService;
import org.springblade.plugin.license.util.LicenseManage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.Resource;
import java.util.List;


/**
 * 服务器初始化验证
 */
@Slf4j
@Configuration
public class LicenseInitConfiguration implements ApplicationRunner {

	@Resource
	private ICurrentAuthInfoService currentAuthInfoService;

	@Value("${vts.license.enabled:false}")
	private boolean licenseEnabled;

	// 在程序启动完成之后执行
	@Override
	public void run(ApplicationArguments args) throws Exception {
		if (!licenseEnabled) {
			log.info("License startup verification is disabled (vts.license.enabled=false).");
			return;
		}
		List<CurrentAuthInfo> list = currentAuthInfoService.list(Wrappers.<CurrentAuthInfo>lambdaQuery().eq(CurrentAuthInfo::getStatus, 1));

		// 未配置License信息。请用超管用户（管理租户）登录管理后台更新授权。
		if (Func.isEmpty(list) || list.size()>1) {
			log.warn("No License information is configured. Please log in to the admin background as the admin tenant to update the authorization.");
			return;
		}

		/**
		 * 此时数据库中存在License，则进行机器码基础验证：
		 * 重启时，License如果被检查无效（过期、机器码不匹配），启动失败，此时删除需要删除数据库blade_license_current_auth中无效授权，或变更status到2）
		 */
		CurrentAuthInfo currentAuthInfo = list.get(0);
		if (!LicenseManage.decryptAndVerifyLicense(currentAuthInfo.getSecretType(), currentAuthInfo.getPublicKey(), currentAuthInfo.getEncryptLic())) {
			throw new Exception("The License verification fails. Check the authorization file!");
		}

		// 更正license使用状态
		currentAuthInfoService.checkAuthAvailable(LicenseManage.getBaseLicenseVO(), list.get(0).getId());
	}

}
