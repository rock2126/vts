package org.springblade.plugin.license;

import org.springblade.core.cloud.client.BladeCloudApplication;
import org.springblade.core.cloud.feign.EnableBladeFeign;
import org.springblade.core.launch.BladeApplication;
import org.springblade.plugin.license.annotation.LicenseStartupCheck;
import org.springblade.plugin.license.constant.AppConstant;
import org.springblade.plugin.license.constant.LicenseCheck;

/**
 * LicenseApplication
 */
@EnableBladeFeign
@BladeCloudApplication
//@LicenseStartupCheck({LicenseCheck.CHECK_MACHINE_SN})
public class LicenseApplication {

    public static void main(String[] args) {
        BladeApplication.run(AppConstant.APPLICATION_LICENSE_NAME, LicenseApplication.class, args);
    }

}
