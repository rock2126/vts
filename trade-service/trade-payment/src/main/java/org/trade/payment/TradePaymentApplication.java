package org.trade.payment;

import org.springblade.common.constant.AppNameConstant;
import org.springblade.core.cloud.client.BladeCloudApplication;
import org.springblade.core.launch.BladeApplication;

@BladeCloudApplication
public class TradePaymentApplication {

	public static void main(String[] args) {
		BladeApplication.run(AppNameConstant.TRADE_PAY, TradePaymentApplication.class, args);
	}
}
