"""
Fuzz 测试：认证接口边界。
使用 Hypothesis 生成随机字符串测试认证接口的健壮性。
目标：任何输入都不应返回 500，服务器应优雅处理非法输入。
"""
import pytest
import requests
from hypothesis import given, settings, assume
from hypothesis import strategies as st

from tests.config import GATEWAY_URL, BASIC_AUTH, HTTP_TIMEOUT

pytestmark = [pytest.mark.fuzz, pytest.mark.integration]

AUTH_TOKEN_URL = f"{GATEWAY_URL}/blade-auth/oauth/token"


# ─── token 接口 Fuzz ──────────────────────────────────────────────────────────

class TestFuzzTokenEndpoint:
    """
    对 /blade-auth/oauth/token 进行模糊测试。
    - 随机 username / password / tenant_id 不应导致 500
    - 格式非法的 captcha-key 应返回 4xx，不是 500
    """

    @given(
        username=st.text(min_size=0, max_size=64),
        password=st.text(min_size=0, max_size=64),
    )
    @settings(max_examples=30, deadline=5000)
    def test_random_credentials_no_500(self, username, password):
        """随机用户名密码：服务应返回 4xx 而非 500。"""
        resp = requests.post(
            AUTH_TOKEN_URL,
            data={
                "grant_type": "captcha",
                "tenant_id": "000000",
                "username": username,
                "password": password,
            },
            headers={
                "Authorization": BASIC_AUTH,
                "Content-Type": "application/x-www-form-urlencoded",
                "Captcha-Key": "invalid-key",
                "Captcha-Code": "0000",
            },
            timeout=HTTP_TIMEOUT,
        )
        assert resp.status_code != 500, (
            f"服务器 500：username={username!r}, password={password!r}: {resp.text[:200]}"
        )

    @given(
        tenant_id=st.one_of(
            st.text(min_size=0, max_size=20),
            st.integers(min_value=-999, max_value=999999).map(str),
        )
    )
    @settings(max_examples=20, deadline=5000)
    def test_random_tenant_id_no_500(self, tenant_id):
        """随机 tenant_id：不应触发 500。"""
        resp = requests.post(
            AUTH_TOKEN_URL,
            data={
                "grant_type": "captcha",
                "tenant_id": tenant_id,
                "username": "admin",
                "password": "invalid",
            },
            headers={
                "Authorization": BASIC_AUTH,
                "Content-Type": "application/x-www-form-urlencoded",
                "Captcha-Key": "fuzz-key",
                "Captcha-Code": "0000",
            },
            timeout=HTTP_TIMEOUT,
        )
        assert resp.status_code != 500, (
            f"服务器 500：tenant_id={tenant_id!r}: {resp.text[:200]}"
        )

    @given(
        grant_type=st.text(min_size=0, max_size=32),
    )
    @settings(max_examples=20, deadline=5000)
    def test_random_grant_type_no_500(self, grant_type):
        """随机 grant_type：不应触发 500。"""
        resp = requests.post(
            AUTH_TOKEN_URL,
            data={
                "grant_type": grant_type,
                "tenant_id": "000000",
                "username": "admin",
                "password": "test",
            },
            headers={
                "Authorization": BASIC_AUTH,
                "Content-Type": "application/x-www-form-urlencoded",
                "Captcha-Key": "fuzz-key",
                "Captcha-Code": "0000",
            },
            timeout=HTTP_TIMEOUT,
        )
        assert resp.status_code != 500, (
            f"服务器 500：grant_type={grant_type!r}: {resp.text[:200]}"
        )

    @given(
        captcha_key=st.text(min_size=0, max_size=128),
        captcha_code=st.text(min_size=0, max_size=16),
    )
    @settings(max_examples=20, deadline=5000)
    def test_random_captcha_key_code_no_500(self, captcha_key, captcha_code):
        """随机验证码 key/code：不应触发 500。"""
        resp = requests.post(
            AUTH_TOKEN_URL,
            data={
                "grant_type": "captcha",
                "tenant_id": "000000",
                "username": "admin",
                "password": "invalid",
            },
            headers={
                "Authorization": BASIC_AUTH,
                "Content-Type": "application/x-www-form-urlencoded",
                "Captcha-Key": captcha_key,
                "Captcha-Code": captcha_code,
            },
            timeout=HTTP_TIMEOUT,
        )
        assert resp.status_code != 500, (
            f"服务器 500：captcha_key={captcha_key!r}: {resp.text[:200]}"
        )
