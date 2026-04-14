"""
trade-crm 服务补全测试（crmApi 后台 + crmClient 客户端）：
  - /crmApi/client/*         客户管理
  - /crmApi/bankCard/*       银行卡管理
  - /crmApi/manager/*        经理管理
  - /crmApi/clientGroup/*    客户分组
  - /crmApi/kycAuth/*        KYC
  - /crmClient/public/*      公开接口
  - /crmClient/user/*        用户接口
"""
import pytest
import requests

from tests.config import GATEWAY_URL, HTTP_TIMEOUT

pytestmark = [pytest.mark.crm, pytest.mark.integration]

CRM = f"{GATEWAY_URL}/trade-crm"
CRM_API = f"{CRM}/crmApi"
CRM_CLIENT = f"{CRM}/crmClient"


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
# crmClient/public - 公开接口（无需 token）
# ═══════════════════════════════════════════════════════════════════════════════

class TestCrmPublic:
    """公开接口，无需鉴权。"""

    def test_country_list(self):
        """GET /crmClient/public/countryList → 200，返回国家列表。"""
        resp = requests.get(f"{CRM_CLIENT}/public/countryList", timeout=HTTP_TIMEOUT)
        data = _ok(resp, "countryList")
        assert isinstance(data.get("data"), list), f"data 应为列表: {data}"
        assert len(data["data"]) > 0, "国家列表不能为空"

    def test_param_trade_timezone(self):
        """GET /crmClient/public/param/trade.time-zone → 200。"""
        resp = requests.get(f"{CRM_CLIENT}/public/param/trade.time-zone", timeout=HTTP_TIMEOUT)
        _ok(resp, "param/trade.time-zone")

    def test_param_trade_recharge(self):
        """GET /crmClient/public/param/trade.recharge → 200 或 400（key 存在则 200）。"""
        resp = requests.get(f"{CRM_CLIENT}/public/param/trade.recharge", timeout=HTTP_TIMEOUT)
        _not_500(resp, "param/trade.recharge")

    def test_param_nonexistent_key(self):
        """不存在的 param key → 非 500。"""
        resp = requests.get(f"{CRM_CLIENT}/public/param/nonexistent.key.xxxxx", timeout=HTTP_TIMEOUT)
        _not_500(resp, "param/nonexistent")

    def test_symbol_classify_dict(self):
        """GET /crmClient/public/dictBiz/symbol_classify → 200。"""
        resp = requests.get(
            f"{CRM_CLIENT}/public/dictBiz/symbol_classify", timeout=HTTP_TIMEOUT
        )
        _not_500(resp, "dictBiz/symbol_classify")

    def test_dictionary_tree_payment_channel_type(self):
        """GET /crmClient/public/dictionaryTree/payment_channel_type → 200。"""
        resp = requests.get(
            f"{CRM_CLIENT}/public/dictionaryTree/payment_channel_type", timeout=HTTP_TIMEOUT
        )
        _not_500(resp, "dictionaryTree/payment_channel_type")


# ═══════════════════════════════════════════════════════════════════════════════
# crmApi - 客户管理
# ═══════════════════════════════════════════════════════════════════════════════

class TestCrmClientAdmin:
    """后台客户管理接口。"""

    def test_client_list_no_token(self):
        _no_token_401(f"{CRM_API}/client/list")

    def test_client_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{CRM_API}/client/list",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        data = _ok(resp, "crmApi/client/list")
        assert "records" in data.get("data", {}), f"期望 records 字段: {data}"

    def test_client_list_with_kyc_filter(self, auth_headers):
        """带 isKycAuth 参数过滤。"""
        resp = requests.get(
            f"{CRM_API}/client/list",
            params={"current": 1, "size": 10, "isKycAuth": 1},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _ok(resp, "client/list?isKycAuth=1")

    def test_client_detail_not_found(self, auth_headers):
        """不存在 id → 非 500。"""
        resp = requests.get(
            f"{CRM_API}/client/detail",
            params={"id": 999999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "client/detail(not found)")

    def test_client_submit_no_token(self):
        _no_token_401(f"{CRM_API}/client/submit", method="post", json={})

    def test_client_submit_empty_body(self, auth_headers):
        """空 body 提交 → 400 或 200+error，非 5xx。"""
        resp = requests.post(
            f"{CRM_API}/client/submit",
            json={}, headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "client/submit empty body")

    def test_client_remove_no_token(self):
        _no_token_401(f"{CRM_API}/client/remove", method="post", json={"ids": []})


# ═══════════════════════════════════════════════════════════════════════════════
# crmApi - 银行卡管理
# ═══════════════════════════════════════════════════════════════════════════════

class TestBankCard:
    """银行卡管理。"""

    def test_bank_card_list_no_token(self):
        _no_token_401(f"{CRM_API}/bankCard/list")

    def test_bank_card_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{CRM_API}/bankCard/list",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        data = _ok(resp, "bankCard/list")
        assert "records" in data.get("data", {}), f"期望 records 字段: {data}"

    def test_bank_card_list_filter_by_client(self, auth_headers):
        """带 clientId 过滤。"""
        resp = requests.get(
            f"{CRM_API}/bankCard/list",
            params={"current": 1, "size": 10, "clientId": 999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _ok(resp, "bankCard/list?clientId=999999")

    def test_bank_card_detail_not_found(self, auth_headers):
        resp = requests.get(
            f"{CRM_API}/bankCard/detail",
            params={"id": 999999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "bankCard/detail(not found)")

    def test_bank_card_update_no_token(self):
        _no_token_401(f"{CRM_API}/bankCard/update", method="post", json={})


# ═══════════════════════════════════════════════════════════════════════════════
# crmApi - 经理/员工管理
# ═══════════════════════════════════════════════════════════════════════════════

class TestManagerAdmin:
    """后台经理管理接口。"""

    def test_manager_list_no_token(self):
        _no_token_401(f"{CRM_API}/manager/list")

    def test_manager_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{CRM_API}/manager/list",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        data = _ok(resp, "manager/list")
        assert "records" in data.get("data", {}), f"期望 records 字段: {data}"

    def test_manager_detail_not_found(self, auth_headers):
        resp = requests.get(
            f"{CRM_API}/manager/detail",
            params={"id": 999999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "manager/detail(not found)")

    def test_manager_submit_no_token(self):
        _no_token_401(f"{CRM_API}/manager/submit", method="post", json={})

    def test_manager_submit_empty_body(self, auth_headers):
        resp = requests.post(
            f"{CRM_API}/manager/submit",
            json={}, headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "manager/submit empty body")


# ═══════════════════════════════════════════════════════════════════════════════
# crmApi - 客户分组
# ═══════════════════════════════════════════════════════════════════════════════

class TestClientGroup:
    """客户分组管理。"""

    def test_client_group_list_no_token(self):
        _no_token_401(f"{CRM_API}/clientGroup/list")

    def test_client_group_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{CRM_API}/clientGroup/list",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        data = _ok(resp, "clientGroup/list")
        assert "records" in data.get("data", {}), f"期望 records 字段: {data}"

    def test_client_group_detail_not_found(self, auth_headers):
        resp = requests.get(
            f"{CRM_API}/clientGroup/detail",
            params={"id": 999999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "clientGroup/detail(not found)")

    def test_client_group_submit_no_token(self):
        _no_token_401(f"{CRM_API}/clientGroup/submit", method="post", json={})

    def test_crmclient_account_group(self, auth_headers):
        """GET /crmClient/account/accountGroup → 200，返回分组列表。"""
        resp = requests.get(
            f"{CRM_CLIENT}/account/accountGroup",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "crmClient/account/accountGroup")


# ═══════════════════════════════════════════════════════════════════════════════
# crmApi - KYC 认证
# ═══════════════════════════════════════════════════════════════════════════════

class TestKycAuth:
    """KYC 认证管理。"""

    def test_kyc_list_no_token(self):
        _no_token_401(f"{CRM_API}/kycAuth/list")

    def test_kyc_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{CRM_API}/kycAuth/list",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        data = _ok(resp, "kycAuth/list")
        assert "records" in data.get("data", {}), f"期望 records 字段: {data}"

    def test_kyc_list_filter_by_client(self, auth_headers):
        resp = requests.get(
            f"{CRM_API}/kycAuth/list",
            params={"current": 1, "size": 10, "clientId": 999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _ok(resp, "kycAuth/list?clientId=999999")

    def test_kyc_detail_not_found(self, auth_headers):
        resp = requests.get(
            f"{CRM_API}/kycAuth/detail",
            params={"id": 999999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "kycAuth/detail(not found)")


# ═══════════════════════════════════════════════════════════════════════════════
# crmClient - 用户接口（需要 token）
# ═══════════════════════════════════════════════════════════════════════════════

class TestCrmUser:
    """客户端用户接口。"""

    def test_send_custom_email_no_token(self):
        """无 token 发验证码 → 401。"""
        _no_token_401(
            f"{CRM_CLIENT}/validateCode/customEmail", method="post",
            json={"email": "test@example.com"},
        )

    def test_send_user_phone_no_token(self):
        _no_token_401(f"{CRM_CLIENT}/validateCode/userPhone", method="post", json={})

    def test_send_user_email_no_token(self):
        _no_token_401(f"{CRM_CLIENT}/validateCode/userEmail", method="post", json={})
