"""
trade-crm 服务测试：
  - GET /crmClient/public/param/{code}   公开接口，无需 token
  - GET /crmApi/manager/isBind           需要 token + userId 参数
"""
import pytest
import requests

from tests.config import GATEWAY_URL, HTTP_TIMEOUT

pytestmark = [pytest.mark.crm, pytest.mark.integration]

CRM_BASE = f"{GATEWAY_URL}/trade-crm"
PARAM_URL = f"{CRM_BASE}/crmClient/public/param"
IS_BIND_URL = f"{CRM_BASE}/crmApi/manager/isBind"


class TestPublicParam:
    def test_trade_timezone_returns_200(self):
        """
        GET /crmClient/public/param/trade.time-zone → HTTP 200。
        修复前：500（NoSuchMessageException: param.not_null for zh_TW）
        修复后：trade-crm application.yml 添加 spring.messages.basename: i18n/language
        """
        resp = requests.get(f"{PARAM_URL}/trade.time-zone", timeout=HTTP_TIMEOUT)
        assert resp.status_code == 200, \
            f"期望 200，得到 {resp.status_code}: {resp.text[:300]}"
        data = resp.json()
        assert data.get("code") == 200, f"API code 不为 200: {data}"

    def test_invalid_param_code_format(self):
        """
        非 trade. 前缀的 code → API 返回业务错误（非 500）。
        """
        resp = requests.get(f"{PARAM_URL}/invalid.key", timeout=HTTP_TIMEOUT)
        # 不应 500（关键：i18n 修复后错误消息能正常返回）
        assert resp.status_code != 500, \
            f"服务器内部错误（可能 i18n 未修复）: {resp.text[:200]}"
        # 应是 200 with non-success code，或 4xx
        if resp.status_code == 200:
            data = resp.json()
            assert data.get("code") != 200, \
                "非 trade. 前缀应返回业务错误"


class TestManagerIsBind:
    def test_is_bind_missing_user_id_returns_400(self, auth_headers):
        """
        GET /crmApi/manager/isBind 缺少 userId → HTTP 400（参数缺失，预期行为）。
        """
        resp = requests.get(IS_BIND_URL, headers=auth_headers, timeout=HTTP_TIMEOUT)
        assert resp.status_code == 400, \
            f"缺少 userId 应返回 400，得到 {resp.status_code}: {resp.text[:200]}"

    def test_is_bind_no_token(self):
        """GET /crmApi/manager/isBind 无 token → 401。"""
        resp = requests.get(IS_BIND_URL, params={"userId": 1}, timeout=HTTP_TIMEOUT)
        assert resp.status_code == 401, \
            f"无 token 应返回 401，得到 {resp.status_code}"

    def test_is_bind_with_user_id(self, auth_headers):
        """
        GET /crmApi/manager/isBind?userId=1 → HTTP 200，返回 Boolean 数据。
        （userId=1 可能不存在，但接口应正常响应而非 5xx）
        """
        resp = requests.get(
            IS_BIND_URL, params={"userId": 1},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        assert resp.status_code == 200, \
            f"期望 200，得到 {resp.status_code}: {resp.text[:300]}"
        data = resp.json()
        assert data.get("code") == 200, f"API code 不为 200: {data}"
        assert isinstance(data.get("data"), bool), \
            f"data 字段应为 Boolean: {data}"
