package org.springblade.plugin.license.cron;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 每天晚上0点 远程校验授权信息
 */
@Component
public class CheckLicenseCron {

	/**
	 * 远程校验授权信息
	 */
	@Scheduled(cron = "0 0 1 * * ? ")	// 每天晚上1点
	public void checkLicense(){
		// TODO 远程校验授权信息

		// TODO 上传当前统计的交易额
	}
}
