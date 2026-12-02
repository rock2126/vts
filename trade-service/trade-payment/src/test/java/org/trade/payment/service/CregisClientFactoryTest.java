package org.trade.payment.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.springframework.util.DigestUtils;
import org.trade.payment.entity.ChannelConfigEntity;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.jupiter.api.Assertions.*;

class CregisClientFactoryTest {
    private record Request(String path, Map<String, Object> body) {}

    @Test void eachChannelSignsAndRoutesItsOwnRequests() throws Exception {
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        var received = new LinkedBlockingQueue<Request>();
        var json = new ObjectMapper();
        server.createContext("/", exchange -> {
            try (exchange) {
                var path = exchange.getRequestURI().getPath();
                var body = json.readValue(exchange.getRequestBody(), new TypeReference<Map<String, Object>>() {});
                received.add(new Request(path, body));
                var reply = switch (path.substring(path.indexOf("/api/"))) {
                    case "/api/v1/payout" -> Map.of("cid", 123);
                    case "/api/v1/coins" -> Map.of("address_coins", List.of(Map.of("chain_id", "195", "token_id", "sample")));
                    case "/api/v1/address/create" -> Map.of("address", "deposit-address");
                    case "/api/v1/address/legal" -> Map.of("result", true);
                    case "/api/v1/address/inner" -> Map.of("result", false);
                    default -> throw new IllegalArgumentException("Unexpected fixture endpoint");
                };
                var bytes = json.writeValueAsBytes(Map.of("code", "00000", "data", reply));
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, bytes.length);
                exchange.getResponseBody().write(bytes);
            }
        });
        server.start();
        try {
            String base = "http://127.0.0.1:" + server.getAddress().getPort();
            var factory = new CregisClientFactory();
            var channel = new ChannelConfigEntity();
            channel.setChannelApiUrl(base + "/a");
            channel.setChannelMenchantNo("1234567890123456");
            channel.setChannelApiKey("fixture-a");
            var first = factory.forChannel(channel);

            channel.setChannelApiUrl(base + "/b");
            channel.setChannelMenchantNo("222");
            channel.setChannelApiKey("fixture-b");
            var second = factory.forChannel(channel);

            var payout = second.payout("test-address", "195@sample", "0.12345678", "order-1", "https://example.invalid/callback", "test");
            assertTrue(payout.isOk());
            assertEquals(123L, payout.getData().getCid());
            var sent = received.remove();
            assertEquals("/b/api/v1/payout", sent.path());
            assertEquals(222, sent.body().get("pid"));
            assertEquals("195@sample", sent.body().get("currency"));
            assertEquals("0.12345678", sent.body().get("amount"));
            assertEquals("order-1", sent.body().get("third_party_id"));
            assertSigned(sent.body(), "fixture-b");

            var coins = first.listCoins();
            assertTrue(coins.isOk());
            assertEquals("sample", coins.getData().getAddress_coins().get(0).getToken_id());
            sent = received.remove();
            assertEquals("/a/api/v1/coins", sent.path());
            assertEquals(1234567890123456L, sent.body().get("pid"));
            assertSigned(sent.body(), "fixture-a");

            var address = first.addressCreate("195", "https://example.invalid/deposit", "wallet");
            assertEquals("deposit-address", address.getData().getAddress());
            sent = received.remove();
            assertEquals("/a/api/v1/address/create", sent.path());
            assertEquals("195", sent.body().get("chain_id"));
            assertEquals("https://example.invalid/deposit", sent.body().get("callback_url"));
            assertEquals("wallet", sent.body().get("alias"));
            assertSigned(sent.body(), "fixture-a");

            assertTrue(second.addressLegal("195", "test-address").getData().getResult());
            sent = received.remove();
            assertEquals("/b/api/v1/address/legal", sent.path());
            assertEquals("test-address", sent.body().get("address"));
            assertSigned(sent.body(), "fixture-b");

            assertFalse(first.addressInner("195", "external-address").getData().getResult());
            sent = received.remove();
            assertEquals("/a/api/v1/address/inner", sent.path());
            assertSigned(sent.body(), "fixture-a");
        } finally {
            server.stop(0);
        }
    }

    private void assertSigned(Map<String, Object> body, String key) {
        assertTrue(body.get("timestamp") instanceof Number);
        assertFalse(((String) body.get("nonce")).isBlank());
        var sorted = new TreeMap<>(body);
        Object signature = sorted.remove("sign");
        var input = new StringBuilder(key);
        sorted.forEach((name, value) -> input.append(name).append(value));
        assertEquals(DigestUtils.md5DigestAsHex(input.toString().getBytes(StandardCharsets.UTF_8)), signature);
    }

    @Test void invalidProjectIdIsRejectedBeforeAnyRequest() {
        var factory = new CregisClientFactory();
        var channel = PaymentSafetyTest.channel();
        for (String invalid : List.of("merchant", "0", "-1", "001", "9223372036854775808")) {
            channel.setChannelMenchantNo(invalid);
            assertThrows(IllegalArgumentException.class, () -> factory.forChannel(channel));
        }
    }
}
