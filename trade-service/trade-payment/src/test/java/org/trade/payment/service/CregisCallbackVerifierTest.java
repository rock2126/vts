package org.trade.payment.service;

import com.cregis.core.util.SignUtil;
import org.junit.jupiter.api.Test;
import org.trade.payment.common.CregisCallbackVerifier;
import org.trade.payment.conf.YmlConfig;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class CregisCallbackVerifierTest {
    @Test void verifiesOnlyTrustedConfigurationAndAllowlistedSource() {
        var channels = mock(IChannelConfigService.class);
        when(channels.list(any(com.baomidou.mybatisplus.core.conditions.Wrapper.class))).thenReturn(List.of(PaymentSafetyTest.channel()));
        var config = new YmlConfig(); config.setChannelIpAddress("192.0.2.1, 192.0.2.2");
        var verifier = new CregisCallbackVerifier(channels, config);
        var params = new HashMap<String, Object>(Map.of("pid", "synthetic-project", "chain_id", "195", "currency", "synthetic-currency", "cid", "test-cid", "token_id", "test-token"));
        params.put("sign", SignUtil.doSign(params, "synthetic-test-key"));
        assertTrue(verifier.verify(params, "192.0.2.2"));
        assertFalse(verifier.verify(params, "192.0.2.3"));
        params.remove("sign"); params.put("sign", SignUtil.doSign(params, "untrusted-caller-key"));
        assertFalse(verifier.verify(params, "192.0.2.1"));
        assertFalse(verifier.verify(Map.of(), "192.0.2.1"));
    }
}
