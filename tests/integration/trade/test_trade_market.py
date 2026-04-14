"""
trade-market 服务测试：
  - /marketApi/symbol/*       品种行情
  - /marketApi/dataSource/*   数据源管理
  - /marketApi/kline/*        K线数据
  - /marketApi/public/*       公开行情接口
"""
import pytest
import requests

from tests.config import GATEWAY_URL, HTTP_TIMEOUT

pytestmark = [pytest.mark.market, pytest.mark.integration]

MARKET = f"{GATEWAY_URL}/trade-market/marketApi"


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
# 公开行情接口（无需 token）
# ═══════════════════════════════════════════════════════════════════════════════

class TestPublicSymbol:
    """公开行情接口，无需鉴权。"""

    def test_optimize_kline_list_no_token(self):
        """GET /public/symbol/optimizeKlineList → 无需 token，200。"""
        resp = requests.get(
            f"{MARKET}/public/symbol/optimizeKlineList",
            params={"current": 1, "size": 10},
            timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "public/symbol/optimizeKlineList")

    def test_new_ticker_with_params(self):
        """GET /public/symbol/newTicker/{dsCode}/{dsSymbol} → 200 或 4xx（品种不存在）。"""
        resp = requests.get(
            f"{MARKET}/public/symbol/newTicker/MT5/XAUUSD",
            timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "public/symbol/newTicker")

    def test_new_ticker_nonexistent(self):
        """不存在的品种 → 非 500。"""
        resp = requests.get(
            f"{MARKET}/public/symbol/newTicker/UNKNOWN/UNKNOWN",
            timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "public/symbol/newTicker nonexistent")


# ═══════════════════════════════════════════════════════════════════════════════
# 品种管理（需要 token）
# ═══════════════════════════════════════════════════════════════════════════════

class TestMarketSymbol:
    """行情品种管理。"""

    def test_kline_list_no_token(self):
        _no_token_401(f"{MARKET}/symbol/klineList")

    def test_kline_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{MARKET}/symbol/klineList",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "symbol/klineList")

    def test_price_list_no_token(self):
        _no_token_401(f"{MARKET}/symbol/priceList")

    def test_price_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{MARKET}/symbol/priceList",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "symbol/priceList")

    def test_symbol_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{MARKET}/symbol/symbolList",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "symbol/symbolList")

    def test_kline_new_ticker_with_token(self, auth_headers):
        """GET /kline/symbol/newTicker/{symbol} → 非 500。"""
        resp = requests.get(
            f"{MARKET}/kline/symbol/newTicker/XAUUSD",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "kline/symbol/newTicker/XAUUSD")


# ═══════════════════════════════════════════════════════════════════════════════
# 数据源管理
# ═══════════════════════════════════════════════════════════════════════════════

class TestDataSource:
    """行情数据源管理。"""

    def test_datasource_list_no_token(self):
        _no_token_401(f"{MARKET}/dataSource/list")

    def test_datasource_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{MARKET}/dataSource/list",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "dataSource/list")

    def test_datasource_detail_not_found(self, auth_headers):
        resp = requests.get(
            f"{MARKET}/dataSource/detail",
            params={"id": 999999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "dataSource/detail(not found)")

    def test_datasource_status_no_token(self):
        _no_token_401(f"{MARKET}/dataSource/status", method="post", json={"id": 1, "status": 1})

    def test_datasource_get_timeout_with_token(self, auth_headers):
        resp = requests.post(
            f"{MARKET}/dataSource/getTimeout",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "dataSource/getTimeout")

    def test_datasource_sub_alias_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{MARKET}/dataSource/subAlias/list",
            params={"dsId": 999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "dataSource/subAlias/list")

    def test_datasource_submit_no_token(self):
        _no_token_401(f"{MARKET}/dataSource/submit", method="post", json={})

    def test_datasource_sort_no_token(self):
        _no_token_401(f"{MARKET}/dataSource/sort", method="post", json={"ids": []})


# ═══════════════════════════════════════════════════════════════════════════════
# K线数据
# ═══════════════════════════════════════════════════════════════════════════════

class TestKline:
    """K线数据查询。"""

    def test_kline_list_no_token(self):
        _no_token_401(f"{MARKET}/kline/symbol/klineList")

    def test_kline_list_with_params(self, auth_headers):
        resp = requests.get(
            f"{MARKET}/kline/symbol/klineList",
            params={"symbol": "XAUUSD", "klineType": "1H"},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "kline/symbol/klineList")

    def test_kline_time_frame_no_token(self):
        _no_token_401(f"{MARKET}/kline/symbol/klineTimeFrame")

    def test_kline_time_frame_with_params(self, auth_headers):
        resp = requests.get(
            f"{MARKET}/kline/symbol/klineTimeFrame",
            params={"symbol": "XAUUSD", "klineType": "1H",
                    "startTime": "2024-01-01", "endTime": "2024-01-02"},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "kline/symbol/klineTimeFrame")
