"""
VTS HTTP 会话客户端。

封装 requests.Session 并提供：
  - 统一注入 Blade-Auth 鉴权头
  - GET 网络错误最多尝试 3 次，写请求只发送一次
  - 简洁的 get/post 快捷方法

用法示例（在测试中通过 `client` fixture 使用）：

    def test_user_info(client: VTSSession):
        resp = client.get("/blade-system/user/info")
        assert resp.status_code == 200
"""
import time
from typing import Optional

import requests

from tests.config import GATEWAY_URL, HTTP_TIMEOUT

_MAX_READ_ATTEMPTS = 3
_RETRY_DELAY = 1.0  # seconds between retries
_RETRIABLE_EXC = (requests.ConnectionError, requests.Timeout)


class VTSSession:
    """
    轻量 HTTP 会话，面向 VTS 测试场景设计。

    - base_url: 请求基础 URL，默认 GATEWAY_URL
    - auth_headers: 注入到每次请求的鉴权头
    - 仅对 GET 的网络级错误重试
    """

    def __init__(
        self,
        base_url: str = GATEWAY_URL,
        auth_headers: Optional[dict] = None,
        timeout: int = HTTP_TIMEOUT,
    ) -> None:
        self.base_url = base_url.rstrip("/")
        self.timeout = timeout
        self._session = requests.Session()
        if auth_headers:
            self._session.headers.update(auth_headers)

    def __enter__(self):
        return self

    def __exit__(self, exc_type, exc_value, traceback):
        self._session.close()

    # ── 公共接口 ─────────────────────────────────────────────

    def get(self, path: str, **kwargs) -> requests.Response:
        """GET {base_url}{path}，支持所有 requests.get 关键字参数。"""
        return self._request("GET", path, **kwargs)

    def post(self, path: str, **kwargs) -> requests.Response:
        """POST {base_url}{path}，支持所有 requests.post 关键字参数。"""
        return self._request("POST", path, **kwargs)

    def put(self, path: str, **kwargs) -> requests.Response:
        """PUT {base_url}{path}。"""
        return self._request("PUT", path, **kwargs)

    def delete(self, path: str, **kwargs) -> requests.Response:
        """DELETE {base_url}{path}。"""
        return self._request("DELETE", path, **kwargs)

    # ── 内部 ─────────────────────────────────────────────────

    def _request(self, method: str, path: str, **kwargs) -> requests.Response:
        url = f"{self.base_url}/{path.lstrip('/')}"
        kwargs.setdefault("timeout", self.timeout)

        attempts = _MAX_READ_ATTEMPTS if method == "GET" else 1
        for _ in range(attempts - 1):
            try:
                return self._session.request(method, url, **kwargs)
            except _RETRIABLE_EXC:
                time.sleep(_RETRY_DELAY)
        return self._session.request(method, url, **kwargs)
