package org.springblade.plugin.license.annotation;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.plugin.license.common.util.GetMachineUtil;
import org.springblade.core.tool.api.R;
import org.springblade.plugin.license.constant.LicenseCheck;
import org.springblade.plugin.license.feign.ILicenseClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 启动时校验 License
 */
@Slf4j
@Component
public class LicenseStartupCheckRunner implements ApplicationRunner {

	@Autowired
	private ILicenseClient licenseClient;

	@Override
	public void run(ApplicationArguments args) throws Exception {
		// 获取启动类的Class对象
		Class<?> mainClass = getMainClass();
		if (mainClass != null) {
			// 获取启动类上的注解
			LicenseStartupCheck annotation = mainClass.getAnnotation(LicenseStartupCheck.class);
			if (annotation != null) {
				LicenseCheck[] values = annotation.value();
				for (LicenseCheck value : values) {
					if (value == LicenseCheck.NOT_EMPTY_LICENSE) {
						Boolean result = checkMachineSn();
						if (!result) throw new IllegalStateException(LicenseCheck.NOT_EMPTY_LICENSE.getCode() + ": Failed to initiate license check!");
					} else if (value == LicenseCheck.CHECK_MACHINE_SN) {
						Boolean result = checkMachineSn();
						if (!result) throw new IllegalStateException(LicenseCheck.CHECK_MACHINE_SN.getCode() + ": Failed to initiate license check!");
					} else if (value == LicenseCheck.CHECK_VALIDATE_DATE) {
						Boolean result = checkValidateDate();
						if (!result) throw new IllegalStateException(LicenseCheck.CHECK_VALIDATE_DATE.getCode() + ": Failed to initiate license check!");
					}
//					else if (value == LicenseCheck.REMOTE_CHECK_LICENSE) {
//						Boolean result = remoteCheckLicense();
//						if (!result) throw new IllegalStateException(LicenseCheck.REMOTE_CHECK_LICENSE.getCode() + ": Failed to initiate license check!");
//					}
				}
			}
		}
	}

	/**
	 * 校验License是否已授权
	 * @return
	 */
	private boolean notEmptyLicense() {
		R<Boolean> isNotEmptyLicenseR = licenseClient.isNotEmptyLicense();
		if (isNotEmptyLicenseR.isSuccess() && isNotEmptyLicenseR.getData()) {
			log.info("NOT_EMPTY_LICENSE: Verification successful!");
			return true;
		}
		return false;
	}

	/**
	 * 校验License授权机器码
	 * @return
	 */
	private boolean checkMachineSn() {
		// 获取机器码
		String currentMachineSn = GetMachineUtil.getMachineKey();
		R<Boolean> checkMachineSnR = licenseClient.checkMachineSn(currentMachineSn);
		if (checkMachineSnR.isSuccess() && checkMachineSnR.getData()) {
			log.info("CHECK_MACHINE_SN: Verification successful!");
			return true;
		}
		return false;
	}

	/**
	 * 校验License授权有效期
	 * @return
	 */
	private boolean checkValidateDate() {
		R<Boolean> platformAuthorizationIsValidR = licenseClient.platformAuthorizationIsValid();
		if (platformAuthorizationIsValidR.isSuccess() && platformAuthorizationIsValidR.getData()) {
			log.info("CHECK_VALIDATE_DATE: Verification successful!");
			return true;
		}
		return false;
	}

	/**
	 * 调用License远程鉴权
	 * @return
	 */
//	private boolean remoteCheckLicense() throws Exception {
//		R<Boolean> remoteCheckLicenseR = licenseClient.remoteCheckLicense();
//		if (remoteCheckLicenseR.isSuccess() && remoteCheckLicenseR.getData()) {
//			log.info("REMOTE_CHECK_LICENSE: Verification successful!");
//			return true;
//		}
//		return false;
//	}

	/**
	 * 通过StackTrace获取启动类
	 * @return
	 */
	private Class<?> getMainClass() {
		// 通过StackTrace获取启动类
		for (StackTraceElement element : Thread.currentThread().getStackTrace()) {
			if ("main".equals(element.getMethodName())) {
				try {
					return Class.forName(element.getClassName());
				} catch (ClassNotFoundException e) {
					e.printStackTrace();
				}
			}
		}
		return null;
	}
}
