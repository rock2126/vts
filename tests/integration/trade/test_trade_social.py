"""
trade-social 服务测试：
  - /socialApi/lead/*          信号源（客户端）
  - /socialApi/follower/*      跟单（客户端）
  - /socialApi/admin/*         后台管理接口
"""
import pytest
import requests

from tests.config import GATEWAY_URL, HTTP_TIMEOUT

pytestmark = [pytest.mark.social, pytest.mark.integration]

SOCIAL = f"{GATEWAY_URL}/trade-social/socialApi"
LEAD = f"{SOCIAL}/lead"
FOLLOWER = f"{SOCIAL}/follower"
ADMIN = f"{SOCIAL}/admin"


def _ok(resp, label=""):
    assert resp.status_code == 200, f"{label} 期望 200，得到 {resp.status_code}: {resp.text[:300]}"
    data = resp.json()
    assert data.get("code") == 200, f"{label} API code 不为 200: {data}"
    return data


def _no_token_401(url, method="get", **kwargs):
    resp = getattr(requests, method)(url, timeout=HTTP_TIMEOUT, **kwargs)
    assert resp.status_code == 401, f"无 token 应返回 401，得到 {resp.status_code}: {url}"


def _not_500(resp, label=""):
    assert resp.status_code != 500, f"{label} 服务器 500 错误: {resp.text[:300]}"


# ═══════════════════════════════════════════════════════════════════════════════
# 信号源（客户端）
# ═══════════════════════════════════════════════════════════════════════════════

class TestLeadClient:
    """信号源客户端接口。"""

    def test_lead_discovery_no_token(self):
        _no_token_401(f"{LEAD}/discovery")

    def test_lead_discovery_with_token(self, auth_headers):
        resp = requests.get(
            f"{LEAD}/discovery",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "lead/discovery")

    def test_lead_managements_no_token(self):
        _no_token_401(f"{LEAD}/managements")

    def test_lead_managements_with_token(self, auth_headers):
        resp = requests.get(
            f"{LEAD}/managements",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "lead/managements")

    def test_lead_detail_not_found(self, auth_headers):
        resp = requests.get(
            f"{LEAD}/detail",
            params={"leadId": 999999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "lead/detail(not found)")

    def test_lead_statistics_no_token(self):
        _no_token_401(f"{LEAD}/statistics")

    def test_lead_statistics_with_token(self, auth_headers):
        resp = requests.get(
            f"{LEAD}/statistics",
            params={"leadId": 999999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "lead/statistics")

    def test_lead_profit_statistics_with_token(self, auth_headers):
        resp = requests.get(
            f"{LEAD}/profit_statistics",
            params={"leadId": 999999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "lead/profit_statistics")

    def test_lead_symbol_statistics_with_token(self, auth_headers):
        resp = requests.get(
            f"{LEAD}/symbol_statistics",
            params={"id": 999999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "lead/symbol_statistics")

    def test_lead_list_leads_with_token(self, auth_headers):
        resp = requests.get(
            f"{LEAD}/list_leads",
            params={"leadId": 999999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "lead/list_leads")

    def test_lead_profit_sharing_with_token(self, auth_headers):
        resp = requests.get(
            f"{LEAD}/lead_profit_sharing",
            params={"leadId": 999999999, "current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "lead/lead_profit_sharing")

    def test_lead_key_metrics_with_token(self, auth_headers):
        resp = requests.get(
            f"{LEAD}/key_metrics",
            params={"leadId": 999999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "lead/key_metrics")

    def test_lead_save_no_token(self):
        _no_token_401(f"{LEAD}/save", method="post", json={})

    def test_lead_settings_no_token(self):
        _no_token_401(f"{LEAD}/settings", method="post", json={})


# ═══════════════════════════════════════════════════════════════════════════════
# 跟单（客户端）
# ═══════════════════════════════════════════════════════════════════════════════

class TestFollowerClient:
    """跟单客户端接口。"""

    def test_follower_in_progress_no_token(self):
        _no_token_401(f"{FOLLOWER}/management/in_progress")

    def test_follower_in_progress_with_token(self, auth_headers):
        resp = requests.get(
            f"{FOLLOWER}/management/in_progress",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "follower/management/in_progress")

    def test_follower_end_with_token(self, auth_headers):
        resp = requests.get(
            f"{FOLLOWER}/management/end",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "follower/management/end")

    def test_follower_history_with_token(self, auth_headers):
        resp = requests.get(
            f"{FOLLOWER}/management/history",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "follower/management/history")

    def test_follower_detail_not_found(self, auth_headers):
        resp = requests.get(
            f"{FOLLOWER}/detail",
            params={"followerId": 999999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "follower/detail(not found)")

    def test_follower_close_not_found(self, auth_headers):
        resp = requests.get(
            f"{FOLLOWER}/close",
            params={"followerId": 999999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "follower/close(not found)")

    def test_current_follower_order_with_token(self, auth_headers):
        resp = requests.get(
            f"{FOLLOWER}/current_follower_order",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "follower/current_follower_order")

    def test_history_follower_order_with_token(self, auth_headers):
        resp = requests.get(
            f"{FOLLOWER}/history_follower_order",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "follower/history_follower_order")

    def test_follower_save_no_token(self):
        _no_token_401(f"{FOLLOWER}/save", method="post", json={})


# ═══════════════════════════════════════════════════════════════════════════════
# 后台管理接口
# ═══════════════════════════════════════════════════════════════════════════════

class TestSocialAdmin:
    """社交交易后台管理接口。"""

    def test_admin_current_lead_order_no_token(self):
        _no_token_401(f"{ADMIN}/current_lead_order")

    def test_admin_current_lead_order_with_token(self, auth_headers):
        resp = requests.get(
            f"{ADMIN}/current_lead_order",
            params={"leadId": 999999999, "current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "admin/current_lead_order")

    def test_admin_history_lead_order_with_token(self, auth_headers):
        resp = requests.get(
            f"{ADMIN}/history_lead_order",
            params={"leadId": 999999999, "current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "admin/history_lead_order")

    def test_admin_lead_profit_sharing_with_token(self, auth_headers):
        resp = requests.get(
            f"{ADMIN}/lead_profit_sharing",
            params={"leadId": 999999999, "current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "admin/lead_profit_sharing")

    def test_admin_statistics_with_token(self, auth_headers):
        resp = requests.get(
            f"{ADMIN}/statistics",
            params={"id": 999999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "admin/statistics")

    def test_admin_profit_statistics_with_token(self, auth_headers):
        resp = requests.get(
            f"{ADMIN}/profit_statistics",
            params={"id": 999999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "admin/profit_statistics")

    def test_admin_lead_info_with_token(self, auth_headers):
        resp = requests.get(
            f"{ADMIN}/lead_info",
            params={"leadId": 999999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "admin/lead_info")

    def test_admin_list_leads_with_token(self, auth_headers):
        resp = requests.get(
            f"{ADMIN}/list_leads",
            params={"leadId": 999999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "admin/list_leads")

    def test_admin_current_follower_order_with_token(self, auth_headers):
        resp = requests.get(
            f"{ADMIN}/current_follower_order",
            params={"followerId": 999999999, "current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "admin/current_follower_order")

    def test_admin_history_follower_order_with_token(self, auth_headers):
        resp = requests.get(
            f"{ADMIN}/history_follower_order",
            params={"followerId": 999999999, "current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "admin/history_follower_order")
