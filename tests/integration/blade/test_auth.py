"""
认证相关测试：
  - 验证码接口
  - 正常登录
  - 错误密码
  - 错误验证码
"""
import pytest
import requests

from tests.config import GATEWAY_URL, BASIC_AUTH, ADMIN_USERNAME, TENANT_ID, HTTP_TIMEOUT

pytestmark = [pytest.mark.auth, pytest.mark.integration]
from tests.utils.captcha import read_captcha_from_redis


CAPTCHA_URL = f"{GATEWAY_URL}/blade-auth/oauth/captcha"
TOKEN_URL = f"{GATEWAY_URL}/blade-auth/oauth/token"


# ── helpers ───────────────────────────────────────────────────────────────────

def _post_token(captchaKey: str = "", captchaCode: str = "", **extra):
    return requests.post(
        TOKEN_URL,
        data={"grant_type": "captcha", "tenant_id": TENANT_ID, **extra},
        headers={
            "Authorization": BASIC_AUTH,
            "Content-Type": "application/x-www-form-urlencoded",
            "Captcha-Key": captchaKey,
            "Captcha-Code": captchaCode,
        },
        timeout=HTTP_TIMEOUT,
    )


# ── 测试 ──────────────────────────────────────────────────────────────────────

class TestCaptcha:
    def test_captcha_returns_key_and_image(self):
        """GET /oauth/captcha → HTTP 200，响应含 key 和 image。"""
        resp = requests.get(CAPTCHA_URL, timeout=HTTP_TIMEOUT)
        assert resp.status_code == 200
        data = resp.json()
        assert "key" in data, f"响应中无 key 字段: {data}"
        assert "image" in data, f"响应中无 image 字段: {data}"
        assert data["image"].startswith("data:image/"), \
            f"image 不是 base64 图片: {data['image'][:50]}"

    def test_captcha_key_in_redis(self, captcha_pair):
        """captcha key 对应的验证码可从 Redis 读取，且为 5 位字母数字。"""
        _, code = captcha_pair
        assert len(code) == 5, f"验证码长度不为 5: '{code}'"
        assert code.isalnum(), f"验证码含非字母数字字符: '{code}'"


class TestLogin:
    def test_login_success(self, captcha_pair):
        """使用正确凭据登录 → 返回 access_token。"""
        key, code = captcha_pair
        resp = _post_token(
            username=ADMIN_USERNAME,
            password="4e71002969fcd46813b869e931aedf4b",  # md5("Aa123456.")
            captchaKey=key,
            captchaCode=code,
        )
        assert resp.status_code == 200, f"登录失败: {resp.text[:300]}"
        data = resp.json()
        assert "access_token" in data, f"响应中无 access_token: {data}"
        assert data["token_type"].lower() == "bearer"

    def test_login_wrong_password(self, captcha_pair):
        """错误密码登录 → 不返回 access_token。"""
        key, code = captcha_pair
        resp = _post_token(
            username=ADMIN_USERNAME,
            password="00000000000000000000000000000000",  # 错误 md5
            captchaKey=key,
            captchaCode=code,
        )
        # 服务器应返回 4xx 或 access_token 为空
        if resp.status_code == 200:
            assert "access_token" not in resp.json(), \
                "错误密码不应返回 access_token"
        else:
            assert resp.status_code in (400, 401, 403, 500)

    def test_login_wrong_captcha(self, captcha_pair):
        """错误验证码登录 → 请求被拒绝。"""
        key, _ = captcha_pair
        resp = _post_token(
            username=ADMIN_USERNAME,
            password="4e71002969fcd46813b869e931aedf4b",
            captchaKey=key,
            captchaCode="XXXXX",  # 故意错误
        )
        assert resp.status_code != 200 or "access_token" not in resp.json(), \
            "错误验证码不应返回 access_token"

    def test_login_missing_captcha_key(self):
        """缺少 captchaKey → 请求被拒绝。"""
        resp = _post_token(
            username=ADMIN_USERNAME,
            password="4e71002969fcd46813b869e931aedf4b",
            captchaCode="abcde",
        )
        assert resp.status_code in (400, 401, 500), \
            f"缺少 captchaKey 应报错, 得到: {resp.status_code}"
