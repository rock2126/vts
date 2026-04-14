"""
trade-payment 服务测试：
  - /paymentApi/deposit/*       入金管理（后台）
  - /paymentApi/withdrawl/*     出金管理（后台）
  - /paymentApi/channelConfig/* 通道配置
  - /paymentApi/exchangeRate/*  汇率管理
  - /paymentApi/report/*        报表
  - /paymentApi/receive/*       收款管理
  - /paymentClient/deposit/*    入金（客户端）
  - /paymentClient/withdrawl/*  出金（客户端）
  - /paymentClient/common/*     公共
  权限测试：无 token → 401；有 token → 200 或 4xx（非 5xx）
"""
import pytest
import requests

from tests.config import GATEWAY_URL, HTTP_TIMEOUT

pytestmark = [pytest.mark.payment, pytest.mark.integration]

PAYMENT_BASE = f"{GATEWAY_URL}/trade-payment"
PAYMENT_API = f"{PAYMENT_BASE}/paymentApi"
PAYMENT_CLIENT = f"{PAYMENT_BASE}/paymentClient"


# ── Helpers ───────────────────────────────────────────────────────────────────

def _ok(resp, label=""):
    """断言 HTTP 200 且 API code 为 200。"""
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
# paymentApi - 后台接口
# ═══════════════════════════════════════════════════════════════════════════════

class TestDepositOrderAdmin:
    """后台入金订单管理。"""

    def test_deposit_list_no_token(self):
        """无 token → 401。"""
        _no_token_401(f"{PAYMENT_API}/deposit/depositOrderListPage")

    def test_deposit_list_with_token(self, auth_headers):
        """GET depositOrderListPage + token → 200，返回分页数据。"""
        resp = requests.get(
            f"{PAYMENT_API}/deposit/depositOrderListPage",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        data = _ok(resp, "depositOrderListPage")
        assert "records" in data.get("data", {}), f"期望 records 字段: {data}"

    def test_deposit_list_default_pagination(self, auth_headers):
        """分页参数缺省时接口应正常响应。"""
        resp = requests.get(
            f"{PAYMENT_API}/deposit/depositOrderListPage",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "depositOrderListPage 无分页参数")

    def test_deposit_review_list_no_token(self):
        """审核列表无 token → 401。"""
        _no_token_401(f"{PAYMENT_API}/deposit/depositOrderReviewListPage")

    def test_deposit_review_list_with_token(self, auth_headers):
        """GET depositOrderReviewListPage → 200。"""
        resp = requests.get(
            f"{PAYMENT_API}/deposit/depositOrderReviewListPage",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        data = _ok(resp, "depositOrderReviewListPage")
        assert "records" in data.get("data", {}), f"期望 records 字段: {data}"

    def test_deposit_get_by_order_no_no_token(self):
        """无 token → 401。"""
        _no_token_401(f"{PAYMENT_API}/deposit/getDepositOrderByOrderNo", params={"orderNo": "test"})

    def test_deposit_get_by_order_no_not_found(self, auth_headers):
        """orderNo 不存在 → 200 但 data 为空或业务 code 非 200。"""
        resp = requests.get(
            f"{PAYMENT_API}/deposit/getDepositOrderByOrderNo",
            params={"orderNo": "NONEXISTENT_12345"},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "getDepositOrderByOrderNo")


class TestWithdrawOrderAdmin:
    """后台出金订单管理。"""

    def test_withdrawal_approval_list_no_token(self):
        """无 token → 401。"""
        _no_token_401(f"{PAYMENT_API}/withdrawl/withdrawalOrderApprovalList")

    def test_withdrawal_approval_list_with_token(self, auth_headers):
        """GET withdrawalOrderApprovalList → 200。"""
        resp = requests.get(
            f"{PAYMENT_API}/withdrawl/withdrawalOrderApprovalList",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        data = _ok(resp, "withdrawalOrderApprovalList")
        assert "records" in data.get("data", {}), f"期望 records 字段: {data}"

    def test_withdrawal_page_list_no_token(self):
        """无 token → 401。"""
        _no_token_401(f"{PAYMENT_API}/withdrawl/withdrawalOrderPageList")

    def test_withdrawal_page_list_with_token(self, auth_headers):
        """GET withdrawalOrderPageList → 200。"""
        resp = requests.get(
            f"{PAYMENT_API}/withdrawl/withdrawalOrderPageList",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        data = _ok(resp, "withdrawalOrderPageList")
        assert "records" in data.get("data", {}), f"期望 records 字段: {data}"


class TestChannelConfig:
    """通道配置。"""

    def test_channel_list_no_token(self):
        _no_token_401(f"{PAYMENT_API}/channelConfig/list")

    def test_channel_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{PAYMENT_API}/channelConfig/list",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        data = _ok(resp, "channelConfig/list")
        assert "records" in data.get("data", {}), f"期望 records 字段: {data}"

    def test_channel_detail_not_found(self, auth_headers):
        """不存在的 id → 200 但业务 code 非 200，或 4xx。"""
        resp = requests.get(
            f"{PAYMENT_API}/channelConfig/detail",
            params={"id": 999999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "channelConfig/detail")

    def test_channel_save_no_token(self):
        _no_token_401(f"{PAYMENT_API}/channelConfig/save", method="post", json={})


class TestExchangeRate:
    """汇率管理。"""

    def test_exchange_rate_list_no_token(self):
        _no_token_401(f"{PAYMENT_API}/exchangeRate/list")

    def test_exchange_rate_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{PAYMENT_API}/exchangeRate/list",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        data = _ok(resp, "exchangeRate/list")
        assert "records" in data.get("data", {}), f"期望 records 字段: {data}"

    def test_exchange_rate_log_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{PAYMENT_API}/exchangeRateLog/list",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _ok(resp, "exchangeRateLog/list")

    def test_exchange_rate_symbol_type_list_with_token(self, auth_headers):
        resp = requests.post(
            f"{PAYMENT_API}/exchangeRate/symbolTypeList",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "exchangeRate/symbolTypeList")


class TestPaymentReport:
    """资金报表。"""

    def test_user_report_list_no_token(self):
        _no_token_401(f"{PAYMENT_API}/report/userReportList")

    def test_user_report_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{PAYMENT_API}/report/userReportList",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _ok(resp, "report/userReportList")

    def test_user_report_count_with_token(self, auth_headers):
        resp = requests.get(
            f"{PAYMENT_API}/report/userReportCount",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "report/userReportCount")

    def test_channel_deposit_report_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{PAYMENT_API}/report/channelDepositReportList",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _ok(resp, "channelDepositReportList")

    def test_channel_deposit_report_count_with_token(self, auth_headers):
        resp = requests.get(
            f"{PAYMENT_API}/report/channelDepositReportCount",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "channelDepositReportCount")

    def test_channel_withdrawal_report_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{PAYMENT_API}/report/channelWithdrawalReportList",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _ok(resp, "channelWithdrawalReportList")

    def test_platform_report_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{PAYMENT_API}/report/platformReportList",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _ok(resp, "platformReportList")

    def test_receive_resource_report_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{PAYMENT_API}/report/receiveResourceReportList",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _ok(resp, "receiveResourceReportList")


class TestReceiveManage:
    """收款管理。"""

    def test_receive_resource_list_no_token(self):
        _no_token_401(f"{PAYMENT_API}/receive/receiveResourceListPage")

    def test_receive_resource_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{PAYMENT_API}/receive/receiveResourceListPage",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        data = _ok(resp, "receive/receiveResourceListPage")
        assert "records" in data.get("data", {}), f"期望 records 字段: {data}"

    def test_payment_type_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{PAYMENT_API}/receive/paymentTypeList",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "receive/paymentTypeList")


# ═══════════════════════════════════════════════════════════════════════════════
# paymentClient - 客户端接口
# ═══════════════════════════════════════════════════════════════════════════════

class TestDepositOrderClient:
    """客户端入金。"""

    def test_funds_method_list_no_token(self):
        _no_token_401(f"{PAYMENT_CLIENT}/common/fundsMethodPageList")

    def test_funds_method_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{PAYMENT_CLIENT}/common/fundsMethodPageList",
            params={"current": 1, "size": 10, "cryptoData": "true"},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "fundsMethodPageList")

    def test_deposit_order_list_no_token(self):
        _no_token_401(f"{PAYMENT_CLIENT}/deposit/depositOrderList")

    def test_deposit_order_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{PAYMENT_CLIENT}/deposit/depositOrderList",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "deposit/depositOrderList")

    def test_withdrawal_order_list_no_token(self):
        _no_token_401(f"{PAYMENT_CLIENT}/withdrawl/withdrawalOrderList")

    def test_withdrawal_order_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{PAYMENT_CLIENT}/withdrawl/withdrawalOrderList",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "withdrawl/withdrawalOrderList")

    def test_withdrawal_bank_page_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{PAYMENT_CLIENT}/withdrawalBank/pageList",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "withdrawalBank/pageList")

    def test_withdrawal_address_page_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{PAYMENT_CLIENT}/withdrawalAddress/pageList",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "withdrawalAddress/pageList")
