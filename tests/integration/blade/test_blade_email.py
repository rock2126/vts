"""
blade-email 服务测试：
  - /emailApi/emailChannel/*  邮件通道管理
  - /emailApi/template/*      邮件模板管理
"""
import pytest
import requests

from tests.config import GATEWAY_URL, HTTP_TIMEOUT

pytestmark = [pytest.mark.email, pytest.mark.integration]

EMAIL = f"{GATEWAY_URL}/blade-email/emailApi"
CHANNEL = f"{EMAIL}/emailChannel"
TEMPLATE = f"{EMAIL}/template"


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


class TestEmailChannel:

    def test_channel_list_no_token(self):
        _no_token_401(f"{CHANNEL}/list")

    def test_channel_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{CHANNEL}/list",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "emailChannel/list")

    def test_channel_detail_with_token(self, auth_headers):
        resp = requests.get(
            f"{CHANNEL}/detail",
            params={"id": 999999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "emailChannel/detail(not found)")

    def test_channel_save_or_update_no_token(self):
        _no_token_401(f"{CHANNEL}/saveOrUpdate", method="post", json={})

    def test_channel_remove_no_token(self):
        _no_token_401(f"{CHANNEL}/remove", method="post", json={})

    def test_channel_update_status_no_token(self):
        _no_token_401(f"{CHANNEL}/updateStatus", method="post", json={})


class TestEmailTemplate:

    def test_template_list_no_token(self):
        _no_token_401(f"{TEMPLATE}/list")

    def test_template_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{TEMPLATE}/list",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "template/list")

    def test_template_detail_with_token(self, auth_headers):
        resp = requests.get(
            f"{TEMPLATE}/detail",
            params={"id": 999999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "template/detail(not found)")

    def test_template_submit_no_token(self):
        _no_token_401(f"{TEMPLATE}/submit", method="post", json={})

    def test_template_remove_no_token(self):
        _no_token_401(f"{TEMPLATE}/remove", method="post", json={})

    def test_template_update_switch_no_token(self):
        _no_token_401(f"{TEMPLATE}/updateSwitch", method="post", json={})
