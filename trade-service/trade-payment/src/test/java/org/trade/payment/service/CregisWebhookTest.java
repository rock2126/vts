package org.trade.payment.service;

import com.alibaba.fastjson2.JSON;
import com.cregis.core.util.SignUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.trade.payment.api.CallbackLogApiController;
import org.trade.payment.common.CregisCallbackVerifier;
import org.trade.payment.common.PaymentMessageService;
import org.trade.payment.conf.YmlConfig;
import org.trade.payment.enums.PaymentChannelCode;
import org.trade.payment.enums.callback.PaymentMessageType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class CregisWebhookTest {
    @Test void verifiesOriginalNumericIdsAndAdditionalFieldsBeforePersisting() {
        var channel = PaymentSafetyTest.channel(); channel.setChannelMenchantNo("1382528827416576");
        var channels = mock(IChannelConfigService.class);
        when(channels.list(any(com.baomidou.mybatisplus.core.conditions.Wrapper.class))).thenReturn(List.of(channel));
        var config = new YmlConfig(); config.setChannelIpAddress("192.0.2.1");
        var messages = mock(PaymentMessageService.class);
        var controller = new CallbackLogApiController(messages, new CregisCallbackVerifier(channels, config), null, null);
        var request = mock(HttpServletRequest.class); when(request.getRemoteAddr()).thenReturn("192.0.2.1");
        var body = new HashMap<String, Object>(Map.of("pid", 1382528827416576L, "cid", 1391751691788288L,
            "chain_id", "195", "token_id", "test-token", "currency", "synthetic-currency", "status", "1",
            "amount", "10.000000", "future_field", "signed-value"));
        body.put("sign", SignUtil.doSign(body, "synthetic-test-key"));
        assertEquals("success", controller.recharge(body, request));
        var stored = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(messages).dealMessage(eq(PaymentChannelCode.CREGIS), eq(PaymentMessageType.CREGIS_RECHARGE), stored.capture());
        assertEquals("signed-value", JSON.parseObject(stored.getValue()).getString("future_field"));
        assertEquals(1382528827416576L, JSON.parseObject(stored.getValue()).getLong("pid"));
        body.put("future_field", "tampered");
        assertEquals("error", controller.recharge(body, request));
        assertEquals("error", controller.withdrawal(body, request));
        verifyNoMoreInteractions(messages);
    }
}
