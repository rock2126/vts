"""
blade-system 服务测试：
  - GET /user/info       （原来返回 401，修复后应 200）
  - GET /menu/routes     （原来返回 401，修复后应 200）
  - 无 token 访问受保护接口 → 401
"""
import pytest
import requests

from tests.config import GATEWAY_URL, HTTP_TIMEOUT

pytestmark = [pytest.mark.system, pytest.mark.integration]

USER_INFO_URL = f"{GATEWAY_URL}/blade-system/user/info"
MENU_ROUTES_URL = f"{GATEWAY_URL}/blade-system/menu/routes"


class TestUserInfo:
    def test_user_info_with_token(self, auth_headers):
        """GET /user/info + token → HTTP 200，返回 admin 用户信息。"""
        resp = requests.get(USER_INFO_URL, headers=auth_headers, timeout=HTTP_TIMEOUT)
        assert resp.status_code == 200, f"期望 200，得到 {resp.status_code}: {resp.text[:200]}"
        data = resp.json()
        assert data.get("code") == 200, f"API code 不为 200: {data}"
        assert data.get("success") is True
        user = data.get("data", {})
        assert user.get("account") == "admin", \
            f"account 字段不为 admin: {user}"

    def test_user_info_no_token(self):
        """GET /user/info 无 token → 401。"""
        resp = requests.get(USER_INFO_URL, timeout=HTTP_TIMEOUT)
        assert resp.status_code == 401, \
            f"无 token 应返回 401，得到 {resp.status_code}"

    def test_user_info_invalid_token(self):
        """GET /user/info 伪造 token → 401。"""
        resp = requests.get(
            USER_INFO_URL,
            headers={"Blade-Auth": "bearer invalid.token.here"},
            timeout=HTTP_TIMEOUT,
        )
        assert resp.status_code == 401, \
            f"伪造 token 应返回 401，得到 {resp.status_code}"


class TestMenuRoutes:
    def test_menu_routes_with_token(self, auth_headers):
        """GET /menu/routes + token → HTTP 200，返回路由列表。"""
        resp = requests.get(MENU_ROUTES_URL, headers=auth_headers, timeout=HTTP_TIMEOUT)
        assert resp.status_code == 200, f"期望 200，得到 {resp.status_code}: {resp.text[:200]}"
        data = resp.json()
        assert data.get("code") == 200, f"API code 不为 200: {data}"
        assert isinstance(data.get("data"), list), \
            f"data 应为列表: {data}"
        assert len(data["data"]) > 0, "路由列表不能为空"

    def test_menu_routes_no_token(self):
        """GET /menu/routes 无 token → 401。"""
        resp = requests.get(MENU_ROUTES_URL, timeout=HTTP_TIMEOUT)
        assert resp.status_code == 401, \
            f"无 token 应返回 401，得到 {resp.status_code}"
