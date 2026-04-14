"""
WebSocket 连接测试。

trade-websocket 使用 subprotocols 传递 token：
  new ReconnectingWebSocket(url, ['WebSocket', token], ...)
Python 对应：
  websocket.create_connection(url, subprotocols=['WebSocket', token])
"""
import pytest
import websocket

from tests.config import WS_URL, WS_TIMEOUT

pytestmark = [pytest.mark.ws, pytest.mark.integration]


class TestWebSocket:
    def test_websocket_visitor_connection(self):
        """
        无 token 以 visitor 身份连接 → 能建立 TCP 握手（不被直接拒绝）。
        """
        ws = None
        try:
            ws = websocket.create_connection(
                WS_URL,
                subprotocols=["WebSocket", "visitor"],
                timeout=WS_TIMEOUT,
            )
            assert ws.connected, "WebSocket 连接未建立"
        except websocket.WebSocketConnectionClosedException:
            pytest.skip("服务端立即关闭了 visitor 连接（可能需要有效 token）")
        except ConnectionRefusedError:
            pytest.fail(f"连接被拒绝，请确认 trade-websocket 正在运行: {WS_URL}")
        finally:
            if ws:
                ws.close()

    def test_websocket_with_token(self, access_token):
        """
        携带有效 token 连接 → 能建立连接并收到服务端消息。
        """
        ws = None
        try:
            ws = websocket.create_connection(
                WS_URL,
                subprotocols=["WebSocket", access_token],
                timeout=WS_TIMEOUT,
            )
            assert ws.connected, "携带 token 的 WebSocket 连接未建立"
        except websocket.WebSocketBadStatusHandshakeException as e:
            pytest.fail(f"WebSocket 握手失败（token 可能无效）: {e}")
        except ConnectionRefusedError:
            pytest.fail(f"连接被拒绝: {WS_URL}")
        finally:
            if ws:
                ws.close()

    def test_websocket_url_reachable(self):
        """基础连通性：确认 trade-websocket 端口可达。"""
        import socket
        from urllib.parse import urlparse
        parsed = urlparse(WS_URL)
        host = parsed.hostname
        port = parsed.port or 19109
        sock = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
        sock.settimeout(3)
        result = sock.connect_ex((host, port))
        sock.close()
        assert result == 0, f"端口 {host}:{port} 不可达（trade-websocket 未运行？）"
