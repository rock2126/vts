"""
trade-core 服务测试：
  - /coreApi/account/*         交易账户
  - /coreApi/orders/*          订单管理
  - /coreApi/symbols/*         品种管理
  - /coreApi/accountGroup/*    账户分组
  - /coreApi/holiday/*         节假日管理
  - /coreApi/symbolDictionary/* 品种字典
  - /coreApi/systemSet/*       系统设置
  - /coreApi/delayUser/*       延迟用户
"""
import pytest
import requests

from tests.config import GATEWAY_URL, HTTP_TIMEOUT

pytestmark = [pytest.mark.core, pytest.mark.integration]

CORE = f"{GATEWAY_URL}/trade-core/coreApi"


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
# 交易账户
# ═══════════════════════════════════════════════════════════════════════════════

class TestTradeAccount:
    """交易账户管理。"""

    def test_account_list_no_token(self):
        _no_token_401(f"{CORE}/account/list")

    def test_account_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{CORE}/account/list",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        data = _ok(resp, "account/list")
        assert "records" in data.get("data", {}), f"期望 records 字段: {data}"

    def test_account_detail_not_found(self, auth_headers):
        resp = requests.get(
            f"{CORE}/account/detail",
            params={"id": 999999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "account/detail(not found)")

    def test_account_money_records_no_token(self):
        _no_token_401(f"{CORE}/account/moneyRecords", params={"accountId": 1})

    def test_account_money_records_with_token(self, auth_headers):
        resp = requests.get(
            f"{CORE}/account/moneyRecords",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "account/moneyRecords")

    def test_account_trade_symbol_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{CORE}/account/tradeSymbolList",
            params={"accountId": 999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "account/tradeSymbolList")

    def test_account_save_no_token(self):
        _no_token_401(f"{CORE}/account/save", method="post", json={})

    def test_account_save_empty_body(self, auth_headers):
        resp = requests.post(
            f"{CORE}/account/save",
            json={}, headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "account/save empty")

    def test_account_remove_no_token(self):
        _no_token_401(f"{CORE}/account/remove", method="post", json={})


# ═══════════════════════════════════════════════════════════════════════════════
# 订单管理
# ═══════════════════════════════════════════════════════════════════════════════

class TestOrders:
    """订单管理。"""

    def test_order_page_no_token(self):
        _no_token_401(f"{CORE}/orders/orderPage")

    def test_order_page_with_token(self, auth_headers):
        resp = requests.get(
            f"{CORE}/orders/orderPage",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "orders/orderPage")

    def test_trade_records_page_with_token(self, auth_headers):
        resp = requests.get(
            f"{CORE}/orders/tradeRecordsPage",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "orders/tradeRecordsPage")

    def test_order_detail_not_found(self, auth_headers):
        resp = requests.get(
            f"{CORE}/orders/orderDetail",
            params={"id": 999999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "orders/orderDetail(not found)")

    def test_order_create_no_token(self):
        _no_token_401(f"{CORE}/orders/createOrder", method="post", json={})

    def test_order_create_empty_body(self, auth_headers):
        resp = requests.post(
            f"{CORE}/orders/createOrder",
            json={}, headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "orders/createOrder empty")

    def test_order_cancel_no_token(self):
        _no_token_401(f"{CORE}/orders/orderCancel", method="post", json={"id": 1})

    def test_bga_order_page_with_token(self, auth_headers):
        resp = requests.get(
            f"{CORE}/orders/bgaOrderPage",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "orders/bgaOrderPage")


# ═══════════════════════════════════════════════════════════════════════════════
# 品种管理
# ═══════════════════════════════════════════════════════════════════════════════

class TestSymbols:
    """品种管理。"""

    def test_symbols_page_no_token(self):
        _no_token_401(f"{CORE}/symbols/page")

    def test_symbols_page_with_token(self, auth_headers):
        resp = requests.get(
            f"{CORE}/symbols/page",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        data = _ok(resp, "symbols/page")
        assert "records" in data.get("data", {}), f"期望 records 字段: {data}"

    def test_symbols_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{CORE}/symbols/list",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "symbols/list")

    def test_symbols_detail_not_found(self, auth_headers):
        resp = requests.get(
            f"{CORE}/symbols/detail",
            params={"id": 999999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "symbols/detail(not found)")

    def test_symbols_add_no_token(self):
        _no_token_401(f"{CORE}/symbols/add", method="post", json={})

    def test_symbols_add_empty_body(self, auth_headers):
        resp = requests.post(
            f"{CORE}/symbols/add",
            json={}, headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "symbols/add empty")

    def test_symbols_remove_no_token(self):
        _no_token_401(f"{CORE}/symbols/remove", method="post", json={"id": 1})


# ═══════════════════════════════════════════════════════════════════════════════
# 账户分组
# ═══════════════════════════════════════════════════════════════════════════════

class TestAccountGroup:
    """账户分组管理。"""

    def test_account_group_list_no_token(self):
        _no_token_401(f"{CORE}/accountGroup/list")

    def test_account_group_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{CORE}/accountGroup/list",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        data = _ok(resp, "accountGroup/list")
        assert "records" in data.get("data", {}), f"期望 records 字段: {data}"

    def test_account_group_list_simulate_filter(self, auth_headers):
        """模拟账户过滤。"""
        resp = requests.get(
            f"{CORE}/accountGroup/list",
            params={"current": 1, "size": 10, "isSimulate": 1},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _ok(resp, "accountGroup/list?isSimulate=1")

    def test_account_group_detail_not_found(self, auth_headers):
        resp = requests.get(
            f"{CORE}/accountGroup/detail",
            params={"id": 999999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "accountGroup/detail(not found)")

    def test_account_group_symbol_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{CORE}/accountGroup/symbol/list",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "accountGroup/symbol/list")

    def test_account_group_add_no_token(self):
        _no_token_401(f"{CORE}/accountGroup/add", method="post", json={})


# ═══════════════════════════════════════════════════════════════════════════════
# 节假日管理
# ═══════════════════════════════════════════════════════════════════════════════

class TestHoliday:
    """节假日管理。"""

    def test_holiday_list_no_token(self):
        _no_token_401(f"{CORE}/holiday/list")

    def test_holiday_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{CORE}/holiday/list",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "holiday/list")

    def test_holiday_symbol_is_holiday_no_token(self):
        _no_token_401(f"{CORE}/holiday/symbolIsHoliday", params={"symbols": "XAUUSD"})

    def test_holiday_symbol_is_holiday_with_token(self, auth_headers):
        resp = requests.get(
            f"{CORE}/holiday/symbolIsHoliday",
            params={"symbols": "XAUUSD,BTC"},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "holiday/symbolIsHoliday")
        if resp.status_code == 200:
            body = resp.json()
            if body.get("success") and isinstance(body.get("data"), dict):
                for sym, entry in body["data"].items():
                    assert isinstance(entry, dict), f"{sym} expected object, got {type(entry)}"
                    assert isinstance(entry.get("isHoliday"), bool), f"{sym}.isHoliday must be bool"
                    assert entry.get("endTime") is None or isinstance(entry.get("endTime"), int)
                    assert isinstance(entry.get("windows"), list)

    def test_holiday_submit_no_token(self):
        _no_token_401(f"{CORE}/holiday/submit", method="post", json={})


# ═══════════════════════════════════════════════════════════════════════════════
# 品种字典
# ═══════════════════════════════════════════════════════════════════════════════

class TestSymbolDictionary:
    """品种字典/分组。"""

    def test_symbol_group_list_no_token(self):
        _no_token_401(f"{CORE}/symbolDictionary/groupList")

    def test_symbol_group_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{CORE}/symbolDictionary/groupList",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "symbolDictionary/groupList")

    def test_symbol_group_detail_not_found(self, auth_headers):
        resp = requests.get(
            f"{CORE}/symbolDictionary/detail",
            params={"id": 999999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "symbolDictionary/detail(not found)")

    def test_symbol_group_save_no_token(self):
        _no_token_401(f"{CORE}/symbolDictionary/save", method="post", json={})


# ═══════════════════════════════════════════════════════════════════════════════
# 系统设置
# ═══════════════════════════════════════════════════════════════════════════════

class TestSystemSet:
    """系统设置。"""

    def test_system_set_detail_no_token(self):
        _no_token_401(f"{CORE}/systemSet/detail")

    def test_system_set_detail_with_token(self, auth_headers):
        resp = requests.get(
            f"{CORE}/systemSet/detail",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "systemSet/detail")

    def test_system_set_update_no_token(self):
        _no_token_401(f"{CORE}/systemSet/update", method="post", json={})


# ═══════════════════════════════════════════════════════════════════════════════
# 延迟用户
# ═══════════════════════════════════════════════════════════════════════════════

class TestDelayUser:
    """延迟注册用户管理。"""

    def test_delay_user_page_no_token(self):
        _no_token_401(f"{CORE}/delayUser/page")

    def test_delay_user_page_with_token(self, auth_headers):
        resp = requests.get(
            f"{CORE}/delayUser/page",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "delayUser/page")

    def test_delay_user_detail_not_found(self, auth_headers):
        resp = requests.get(
            f"{CORE}/delayUser/detail",
            params={"id": 999999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "delayUser/detail(not found)")
