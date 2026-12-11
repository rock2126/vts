package org.springblade.gateway.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springblade.gateway.props.AuthProperties;
import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class AuthFilterWebhookTest {
    @Test void callbackQueryParametersDoNotRequireAUserLoginButAdminStillDoes() {
        for (String endpoint : List.of("recharge", "withdrawal")) {
            for (String query : List.of("", "?channelId=1002")) {
                var exchange = exchange("/paymentApi/callbackLog/" + endpoint + query);
                var passed = new AtomicBoolean();
                new AuthFilter(new AuthProperties(), new ObjectMapper(), null, null)
                    .filter(exchange, ignored -> { passed.set(true); return Mono.empty(); }).block();
                assertTrue(passed.get(), endpoint + query);
            }
        }
        var admin = exchange("/paymentApi/channelConfig/list?current=1");
        var passed = new AtomicBoolean();
        new AuthFilter(new AuthProperties(), new ObjectMapper(), null, null)
            .filter(admin, ignored -> { passed.set(true); return Mono.empty(); }).block();
        assertFalse(passed.get());
        assertEquals(HttpStatus.UNAUTHORIZED, admin.getResponse().getStatusCode());
    }

    @Test void pendingTwoFactorAllowlistOnlyPermitsVerifyBindCheckAndLogout() {
        var filter = new AuthFilter(new AuthProperties(), new ObjectMapper(), null, null);
        assertTrue(filter.isAllowedDuringTwoFactor("/trade-crm/crmApi/manager/checkGoogleCode"));
        assertTrue(filter.isAllowedDuringTwoFactor("/crmApi/manager/checkGoogleCode"));
        assertTrue(filter.isAllowedDuringTwoFactor("/trade-crm/crmApi/manager/isBind"));
        assertTrue(filter.isAllowedDuringTwoFactor("/blade-auth/oauth/logout"));
        assertFalse(filter.isAllowedDuringTwoFactor("/blade-system/user/info"));
        assertFalse(filter.isAllowedDuringTwoFactor("/blade-system/menu/routes"));
        assertFalse(filter.isAllowedDuringTwoFactor("/trade-crm/crmApi/manager/resetMchGoogle"));
        assertFalse(filter.isAllowedDuringTwoFactor("/trade-crm/crmApi/client/page"));
    }

    private MockServerWebExchange exchange(String path) {
        var exchange = MockServerWebExchange.from(MockServerHttpRequest.post("http://localhost" + path).build());
        exchange.getAttributes().put(ServerWebExchangeUtils.GATEWAY_ORIGINAL_REQUEST_URL_ATTR,
            new LinkedHashSet<>(List.of(URI.create("http://localhost/trade-payment" + path))));
        return exchange;
    }
}
