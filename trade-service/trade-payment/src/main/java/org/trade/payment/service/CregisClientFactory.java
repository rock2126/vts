package org.trade.payment.service;

import com.cregis.core.client.CregisClient;
import com.cregis.core.client.HutoolCregisClient;
import org.springframework.stereotype.Component;
import org.trade.payment.common.PaymentValidation;
import org.trade.payment.entity.ChannelConfigEntity;

/** Each SDK client holds the selected channel's URL, key and numeric project ID. */
@Component
public class CregisClientFactory {
    public CregisClient forChannel(ChannelConfigEntity channel) {
        long projectId = PaymentValidation.cregisCredentials(channel);
        return new HutoolCregisClient(channel.getChannelApiUrl(), channel.getChannelApiKey(), projectId);
    }
}
