package org.trade.websocket.server.handler;

import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.handler.codec.http.*;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import org.junit.jupiter.api.Test;
import org.trade.websocket.server.session.Session;
import org.trade.websocket.server.session.SessionManager;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class HandshakeLifecycleTest {
    @Test void onlyCompletedHandshakesBecomeRoutableAndClosingRemovesThem() {
        var channel = new EmbeddedChannel(new HttpServerCodec(), new HttpObjectAggregator(65536),
            new AuthHandler(), new FullHttpRequestHandler("/ws"),
            new WebSocketServerProtocolHandler("/ws"), new WebSocketTextMessageHandler());
        String id = Session.buildId(channel);
        try {
            assertNull(SessionManager.getInstance().findBySessionId(id));
            String upgrade = String.join("\r\n", "GET /ws HTTP/1.1", "Host: localhost",
                "Upgrade: websocket", "Connection: Upgrade", "Sec-WebSocket-Version: 13",
                "Sec-WebSocket-Key: AAECAwQFBgcICQoLDA0ODw==", "Cookie: access-token=visitor", "", "");
            channel.writeInbound(Unpooled.copiedBuffer(upgrade, StandardCharsets.US_ASCII));
            var session = SessionManager.getInstance().findBySessionId(id);
            assertNotNull(session);
            assertFalse(session.isAuthenticated());
            channel.close().syncUninterruptibly();
            assertNull(SessionManager.getInstance().findBySessionId(id));
        } finally {
            channel.finishAndReleaseAll();
        }
    }

    @Test void aRequestThatDoesNotUpgradeNeverRegistersARecipient() {
        var channel = new EmbeddedChannel(new AuthHandler(), new FullHttpRequestHandler("/ws"));
        var request = new DefaultFullHttpRequest(HttpVersion.HTTP_1_1, HttpMethod.GET, "/health");
        request.headers().set("Cookie", "access-token=visitor");
        try {
            channel.writeInbound(request);
            assertEquals(0, request.refCnt());
            assertNull(SessionManager.getInstance().findBySessionId(Session.buildId(channel)));
        } finally {
            channel.finishAndReleaseAll();
        }
    }
}
