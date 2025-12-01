package org.springblade.plugin.license;

import org.springblade.core.cloud.client.BladeCloudApplication;
import org.springblade.core.cloud.feign.EnableBladeFeign;
import org.springblade.core.launch.BladeApplication;

/**
 * LicenseApplication
 */
@EnableBladeFeign
@BladeCloudApplication
public class LicenseAdminApplication {

    public static void main(String[] args) {
        BladeApplication.run("blade-license-admin", LicenseAdminApplication.class, args);
    }

}
