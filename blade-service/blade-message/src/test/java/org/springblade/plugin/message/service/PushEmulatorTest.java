package org.springblade.plugin.message.service;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.plugin.message.controller.PushDeviceController;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.net.InetSocketAddress;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mockStatic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/** Isolated identity, real MVC validation, real Redis. No live accounts or external gateway. */
@EnabledIfEnvironmentVariable(named = "VTS_PUSH_EMULATOR_PORT", matches = "[0-9]+")
class PushEmulatorTest {
    @Test
    void androidTokenLifecycle() throws Exception {
        var factory = new LettuceConnectionFactory("127.0.0.1", Integer.parseInt(System.getenv("VTS_PUSH_EMULATOR_PORT")));
        factory.afterPropertiesSet();
        var redis = new StringRedisTemplate(factory);
        var mvc = MockMvcBuilders.standaloneSetup(new PushDeviceController(new PushDeviceRegistry(redis))).build();
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 18761), 0);
        var finished = new CompletableFuture<Void>();
        Set<String> seen = new HashSet<>();
        String index = "vts:{mobile-push}:user:emulator:101";
        server.createContext("/api/blade-message/push/devices/", exchange -> {
            String path = exchange.getRequestURI().getPath().substring("/api/blade-message".length());
            try (exchange; var auth = mockStatic(AuthUtil.class)) {
                assertEquals("Bearer emulator-fixture", exchange.getRequestHeaders().getFirst("Blade-Auth"));
                auth.when(AuthUtil::getUserId).thenReturn(101L);
                auth.when(AuthUtil::getTenantId).thenReturn("emulator");
                byte[] body = exchange.getRequestBody().readAllBytes();
                var result = mvc.perform(post(path).contentType("application/json").content(body))
                    .andReturn().getResponse();
                assertEquals(200, result.getStatus());
                var input = new com.fasterxml.jackson.databind.ObjectMapper().readTree(body);
                var key = "vts:{mobile-push}:device:" + input.get("installationId").asText();
                if (path.endsWith("/register")) {
                    assertEquals("emulator:101", redis.opsForHash().get(key, "owner"));
                    assertEquals(1L, redis.opsForSet().size(index));
                    String token = input.get("token").asText();
                    assertTrue(token.equals(redis.opsForHash().get(key, "token")));
                    seen.add(token);
                    System.out.println("VTS_CHECK registered, distinct tokens=" + seen.size());
                } else {
                    assertEquals("/push/devices/unregister", path);
                    assertEquals(2, seen.size());
                    assertFalse(redis.hasKey(key));
                    assertFalse(redis.hasKey(index));
                    System.out.println("VTS_CHECK unregistered, device and index removed");
                }
                byte[] response = result.getContentAsByteArray();
                exchange.sendResponseHeaders(200, response.length);
                exchange.getResponseBody().write(response);
                if (path.endsWith("/unregister")) finished.complete(null);
            } catch (Throwable error) {
                finished.completeExceptionally(error);
            }
        });
        try {
            server.start();
            System.out.println("VTS_CHECK ready");
            finished.get(180, TimeUnit.SECONDS);
        } finally {
            server.stop(1);
            factory.destroy();
        }
    }
}
