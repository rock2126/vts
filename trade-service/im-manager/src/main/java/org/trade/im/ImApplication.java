package org.trade.im;

import org.springblade.core.cloud.client.BladeCloudApplication;
import org.springblade.core.launch.BladeApplication;
import org.springblade.core.secure.registry.SecureRegistry;
import org.springframework.scheduling.annotation.EnableScheduling;

@BladeCloudApplication
@EnableScheduling
public class ImApplication {
    public ImApplication(SecureRegistry registry) {
        registry.skipUrls("/guest/**");
    }

    public static void main(String[] args) {
        BladeApplication.run("im-manager", ImApplication.class, args);
    }
}
