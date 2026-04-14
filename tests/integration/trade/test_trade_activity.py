"""
trade-activity 服务测试：
  - /activityApi/order/*   活动订单
  - /activityApi/config/*  活动配置
"""
import pytest
import requests

from tests.config import GATEWAY_URL, HTTP_TIMEOUT

pytestmark = [pytest.mark.activity, pytest.mark.integration]

ACTIVITY = f"{GATEWAY_URL}/trade-activity/activityApi"
ORDER = f"{ACTIVITY}/order"
CONFIG = f"{ACTIVITY}/config"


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


class TestActivityOrder:

    def test_order_page_no_token(self):
        _no_token_401(f"{ORDER}/activityOrderPage")

    def test_order_page_with_token(self, auth_headers):
        resp = requests.get(
            f"{ORDER}/activityOrderPage",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "order/activityOrderPage")

    def test_order_detail_page_with_token(self, auth_headers):
        resp = requests.get(
            f"{ORDER}/activityOrderDetailPage",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "order/activityOrderDetailPage")

    def test_stop_activity_no_token(self):
        _no_token_401(f"{ORDER}/stopActivity", method="post", json={})


class TestActivityConfig:

    def test_first_deposit_config_no_token(self):
        _no_token_401(f"{CONFIG}/firstDepositConfigQuery")

    def test_first_deposit_config_with_token(self, auth_headers):
        resp = requests.get(
            f"{CONFIG}/firstDepositConfigQuery",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "config/firstDepositConfigQuery")

    def test_save_or_update_no_token(self):
        _no_token_401(f"{CONFIG}/saveOrUpdate", method="post", json={})
