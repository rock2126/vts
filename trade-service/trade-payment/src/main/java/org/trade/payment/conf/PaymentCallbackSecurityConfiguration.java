package org.trade.payment.conf;

import org.springblade.core.secure.registry.SecureRegistry;
import org.springframework.context.annotation.Configuration;

/** Provider webhooks authenticate with the channel signature and source-IP allowlist. */
@Configuration
public class PaymentCallbackSecurityConfiguration {
    public PaymentCallbackSecurityConfiguration(SecureRegistry registry) {
        registry.skipUrls("/paymentApi/callbackLog/recharge", "/paymentApi/callbackLog/withdrawal");
    }
}
