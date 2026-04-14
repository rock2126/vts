"""
trade-agent 服务测试：
  - /agentApi/users/*               代理商用户管理
  - /agentApi/commissionRecords/*   佣金记录
  - /agentApi/withdrawalRecord/*    提款记录
"""
import pytest
import requests

from tests.config import GATEWAY_URL, HTTP_TIMEOUT

pytestmark = [pytest.mark.agent, pytest.mark.integration]

AGENT = f"{GATEWAY_URL}/trade-agent/agentApi"
USERS = f"{AGENT}/users"
COMMISSION = f"{AGENT}/commissionRecords"
WITHDRAWAL = f"{AGENT}/withdrawalRecord"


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
# 代理商用户管理
# ═══════════════════════════════════════════════════════════════════════════════

class TestAgentUsers:

    def test_page_no_token(self):
        _no_token_401(f"{USERS}/page")

    def test_page_with_token(self, auth_headers):
        resp = requests.get(
            f"{USERS}/page",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "users/page")

    def test_user_page_with_token(self, auth_headers):
        resp = requests.get(
            f"{USERS}/userPage",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "users/userPage")

    def test_user_count_with_token(self, auth_headers):
        resp = requests.get(
            f"{USERS}/userCount",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "users/userCount")

    def test_agent_count_with_token(self, auth_headers):
        resp = requests.get(
            f"{USERS}/agentCount",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "users/agentCount")

    def test_sub_user_list_query_with_token(self, auth_headers):
        resp = requests.get(
            f"{USERS}/subUserListQuery",
            params={"agentId": 999999999, "current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "users/subUserListQuery")

    def test_rebate_standards_query_with_token(self, auth_headers):
        resp = requests.get(
            f"{USERS}/rebateStandardsQuery",
            params={"agentId": 999999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "users/rebateStandardsQuery")

    def test_level_config_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{USERS}/levelConfigList",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "users/levelConfigList")

    def test_multi_level_config_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{USERS}/multiLevelConfigList",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "users/multiLevelConfigList")

    def test_level_rebate_config_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{USERS}/levelRebateConfigList",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "users/levelRebateConfigList")

    def test_bind_agent_no_token(self):
        _no_token_401(f"{USERS}/bindAgent", method="post", json={})

    def test_save_agent_no_token(self):
        _no_token_401(f"{USERS}/saveAgent", method="post", json={})

    def test_rebate_config_update_no_token(self):
        _no_token_401(f"{USERS}/rebateConfigUpdate", method="post", json={})


# ═══════════════════════════════════════════════════════════════════════════════
# 佣金记录
# ═══════════════════════════════════════════════════════════════════════════════

class TestCommissionRecords:

    def test_page_no_token(self):
        _no_token_401(f"{COMMISSION}/page")

    def test_page_with_token(self, auth_headers):
        resp = requests.get(
            f"{COMMISSION}/page",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "commissionRecords/page")

    def test_commission_count_with_token(self, auth_headers):
        resp = requests.get(
            f"{COMMISSION}/commissionRecordsCount",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "commissionRecords/commissionRecordsCount")

    def test_sub_user_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{COMMISSION}/subUserList",
            params={"agentId": 999999999, "current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "commissionRecords/subUserList")


# ═══════════════════════════════════════════════════════════════════════════════
# 提款记录
# ═══════════════════════════════════════════════════════════════════════════════

class TestWithdrawalRecord:

    def test_page_no_token(self):
        _no_token_401(f"{WITHDRAWAL}/page")

    def test_page_with_token(self, auth_headers):
        resp = requests.get(
            f"{WITHDRAWAL}/page",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "withdrawalRecord/page")

    def test_count_with_token(self, auth_headers):
        resp = requests.get(
            f"{WITHDRAWAL}/count",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "withdrawalRecord/count")

    def test_refuse_or_pass_no_token(self):
        _no_token_401(f"{WITHDRAWAL}/refuseOrPass", method="post", json={})
