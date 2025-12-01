package org.springblade.plugin.email;

import org.springblade.core.cloud.feign.EnableBladeFeign;
import org.springblade.core.launch.BladeApplication;
import org.springblade.plugin.email.constant.EmailConstant;
import org.springframework.cloud.client.SpringCloudApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 邮件管理启动器
 *
 * @author Ricky
 * @since 2020-03-01
 */
@EnableBladeFeign
@EnableScheduling
@SpringCloudApplication
public class EmailApplication {

	public static void main(String[] args) {
		BladeApplication.run(EmailConstant.APPLICATION_EMAIL_NAME, EmailApplication.class, args);
	}

}
