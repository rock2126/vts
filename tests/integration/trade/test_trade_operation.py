"""
trade-operation 服务测试：
  - /operationApi/client/*    客户运营分析
  - /operationApi/trading/*   交易统计
"""
import pytest
import requests

from tests.config import GATEWAY_URL, HTTP_TIMEOUT

pytestmark = [pytest.mark.operation, pytest.mark.integration]

OP = f"{GATEWAY_URL}/trade-operation/operationApi"
CLIENT = f"{OP}/client"
TRADING = f"{OP}/trading"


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
# 客户分析运营接口
# ═══════════════════════════════════════════════════════════════════════════════

class TestOperationClient:

    def test_positions_no_token(self):
        _no_token_401(f"{CLIENT}/positions")

    def test_positions_with_token(self, auth_headers):
        resp = requests.get(
            f"{CLIENT}/positions",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "client/positions")

    def test_all_order_with_token(self, auth_headers):
        resp = requests.get(
            f"{CLIENT}/allOrder",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "client/allOrder")

    def test_current_order_with_token(self, auth_headers):
        resp = requests.get(
            f"{CLIENT}/currentOrder",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "client/currentOrder")

    def test_history_order_with_token(self, auth_headers):
        resp = requests.get(
            f"{CLIENT}/historyOrder",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "client/historyOrder")

    def test_records_with_token(self, auth_headers):
        resp = requests.get(
            f"{CLIENT}/records",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "client/records")

    def test_trading_log_with_token(self, auth_headers):
        resp = requests.get(
            f"{CLIENT}/tradingLog",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "client/tradingLog")

    def test_money_log_with_token(self, auth_headers):
        resp = requests.get(
            f"{CLIENT}/moneyLog",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "client/moneyLog")

    def test_money_info_with_token(self, auth_headers):
        resp = requests.get(
            f"{CLIENT}/moneyInfo",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "client/moneyInfo")

    def test_stat_money_with_token(self, auth_headers):
        resp = requests.get(
            f"{CLIENT}/statMoney",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "client/statMoney")

    def test_find_client_with_token(self, auth_headers):
        resp = requests.get(
            f"{CLIENT}/findClient",
            params={"keyword": "test"},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "client/findClient")

    def test_find_account_with_token(self, auth_headers):
        resp = requests.get(
            f"{CLIENT}/findAccount",
            params={"keyword": "test"},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "client/findAccount")

    def test_user_deal_hour_with_token(self, auth_headers):
        resp = requests.get(
            f"{CLIENT}/userDealHour",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "client/userDealHour")

    def test_user_incoming_info_with_token(self, auth_headers):
        resp = requests.get(
            f"{CLIENT}/userIncominInfo",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "client/userIncominInfo")


# ═══════════════════════════════════════════════════════════════════════════════
# 交易统计接口
# ═══════════════════════════════════════════════════════════════════════════════

class TestOperationTrading:

    def test_trading_symbol_no_token(self):
        _no_token_401(f"{TRADING}/symbol")

    def test_trading_symbol_with_token(self, auth_headers):
        resp = requests.get(
            f"{TRADING}/symbol",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "trading/symbol")

    def test_trading_loss_with_token(self, auth_headers):
        resp = requests.get(
            f"{TRADING}/loss",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "trading/loss")

    def test_trading_profit_with_token(self, auth_headers):
        resp = requests.get(
            f"{TRADING}/profit",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "trading/profit")

    def test_trading_user_with_token(self, auth_headers):
        resp = requests.get(
            f"{TRADING}/user",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "trading/user")

    def test_statistics_day_with_token(self, auth_headers):
        resp = requests.get(
            f"{TRADING}/statisticsDay",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "trading/statisticsDay")

    def test_retention_with_token(self, auth_headers):
        resp = requests.get(
            f"{TRADING}/retention",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "trading/retention")

    def test_channel_with_token(self, auth_headers):
        resp = requests.get(
            f"{TRADING}/channel",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "trading/channel")

    def test_money_position_with_token(self, auth_headers):
        resp = requests.get(
            f"{TRADING}/moneyPosition",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "trading/moneyPosition")

    def test_stat_account_with_token(self, auth_headers):
        resp = requests.get(
            f"{TRADING}/statAccount",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "trading/statAccount")

    def test_frist_a_user_with_token(self, auth_headers):
        resp = requests.get(
            f"{TRADING}/fristAUser",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "trading/fristAUser")

    def test_crm_money_by_day_with_token(self, auth_headers):
        resp = requests.get(
            f"{TRADING}/findCRMMoneyByDay",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "trading/findCRMMoneyByDay")

    def test_crm_money_by_month_with_token(self, auth_headers):
        resp = requests.get(
            f"{TRADING}/findCRMMoneyByMonth",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "trading/findCRMMoneyByMonth")

    def test_gmv_by_day_with_token(self, auth_headers):
        resp = requests.get(
            f"{TRADING}/findGMVByDay",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "trading/findGMVByDay")

    def test_gmv_by_month_with_token(self, auth_headers):
        resp = requests.get(
            f"{TRADING}/findGMVByMonth",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "trading/findGMVByMonth")

    def test_find_close_money_with_token(self, auth_headers):
        resp = requests.get(
            f"{TRADING}/findCloseMoney",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "trading/findCloseMoney")

    def test_crm_money_line_with_token(self, auth_headers):
        resp = requests.get(
            f"{TRADING}/findCrmMoneyLine",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "trading/findCrmMoneyLine")

    def test_crm_trading_line_with_token(self, auth_headers):
        resp = requests.get(
            f"{TRADING}/findCrmTradingLine",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "trading/findCrmTradingLine")
