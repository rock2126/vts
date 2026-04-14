"""
公共 pytest fixtures：
  - captcha_pair   →  (captcha_key, captcha_code)  function scope
  - access_token   →  str                           session scope
  - auth_headers   →  dict                          session scope
  - client         →  VTSSession（预注入鉴权）      session scope
"""
import time
import pytest
import requests

from tests.config import (
    GATEWAY_URL, AUTH_DIRECT_URL, BASIC_AUTH,
    ADMIN_USERNAME, ADMIN_PASSWORD_MD5, TENANT_ID, HTTP_TIMEOUT,
)
from tests.utils.captcha import read_captcha_from_redis
from tests.utils.http_client import VTSSession


# ── 辅助 ─────────────────────────────────────────────────────────────────────

def _fetch_captcha(base_url: str) -> tuple[str, str]:
    """
    1. GET /blade-auth/oauth/captcha  →  {"key": "...", "image": "..."}
    2. 用 key 从 Redis 读取验证码明文
    返回 (captcha_key, captcha_code)
    """
    resp = requests.get(f"{base_url}/blade-auth/oauth/captcha", timeout=HTTP_TIMEOUT)
    resp.raise_for_status()
    data = resp.json()
    key = data.get("key") or data.get("data", {}).get("key")
    assert key, f"captcha endpoint 响应中未找到 key: {data}"
    code = read_captcha_from_redis(key)
    return key, code


def _login(base_url: str, captcha_key: str, captcha_code: str) -> str:
    """POST /blade-auth/oauth/token，返回 access_token。"""
    resp = requests.post(
        f"{base_url}/blade-auth/oauth/token",
        data={
            "grant_type": "captcha",
            "tenant_id": TENANT_ID,
            "username": ADMIN_USERNAME,
            "password": ADMIN_PASSWORD_MD5,
        },
        headers={
            "Authorization": BASIC_AUTH,
            "Content-Type": "application/x-www-form-urlencoded",
            "Captcha-Key": captcha_key,
            "Captcha-Code": captcha_code,
        },
        timeout=HTTP_TIMEOUT,
    )
    assert resp.status_code == 200, f"登录失败 {resp.status_code}: {resp.text[:300]}"
    token = resp.json().get("access_token")
    assert token, f"响应中无 access_token: {resp.text[:300]}"
    return token


# ── Fixtures ──────────────────────────────────────────────────────────────────

@pytest.fixture(scope="function")
def captcha_pair() -> tuple[str, str]:
    """获取一对新的 (captcha_key, captcha_code)，function 级别（每次新鲜）。"""
    return _fetch_captcha(GATEWAY_URL)


@pytest.fixture(scope="session")
def access_token() -> str:
    """
    Session 级别登录 token。
    先尝试经网关，失败则直连 blade-auth（应对网关冷启动）。
    """
    for base_url in [GATEWAY_URL, AUTH_DIRECT_URL]:
        try:
            key, code = _fetch_captcha(base_url)
            token = _login(base_url, key, code)
            return token
        except Exception as e:
            print(f"[conftest] 登录尝试 {base_url} 失败: {e}")
            time.sleep(2)
    pytest.fail("所有登录尝试均失败，请确认服务正常运行")


@pytest.fixture(scope="session")
def auth_headers(access_token: str) -> dict:
    """带 Blade-Auth 鉴权的请求头。"""
    return {
        "Blade-Auth": f"bearer {access_token}",
        "Authorization": f"Bearer {access_token}",
    }


@pytest.fixture(scope="session")
def client(auth_headers: dict) -> VTSSession:
    """
    Session 级别预鉴权 HTTP 客户端（自动注入 auth_headers，支持网络层重试）。

    用法：
        def test_something(client: VTSSession):
            resp = client.get("/blade-system/user/info")
    """
    return VTSSession(base_url=GATEWAY_URL, auth_headers=auth_headers)
