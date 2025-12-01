package org.trade.activity;

import org.springblade.common.constant.AppNameConstant;
import org.springblade.core.cloud.client.BladeCloudApplication;
import org.springblade.core.launch.BladeApplication;

@BladeCloudApplication
public class TradeActivityApplication {

	public static void main(String[] args) {
		BladeApplication.run(AppNameConstant.TRADE_ACTIVITY, TradeActivityApplication.class, args);
	}
}
