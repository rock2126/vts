"""
blade-message 服务测试：
  - /message/my/*              我的消息（客户端）
  - /message/messageTemplate/* 消息模板（后台）
  - /message/messageSend/*     消息发送（后台）
"""
import pytest
import requests

from tests.config import GATEWAY_URL, HTTP_TIMEOUT

pytestmark = [pytest.mark.message, pytest.mark.integration]

MSG = f"{GATEWAY_URL}/blade-message/message"
MY = f"{MSG}/my"
TMPL = f"{MSG}/messageTemplate"
SEND = f"{MSG}/messageSend"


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
# 我的消息
# ═══════════════════════════════════════════════════════════════════════════════

class TestMyMessage:

    def test_my_list_no_token(self):
        _no_token_401(f"{MY}/list")

    def test_my_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{MY}/list",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "my/list")

    def test_unread_size_no_token(self):
        _no_token_401(f"{MY}/unReadSize")

    def test_unread_size_with_token(self, auth_headers):
        resp = requests.get(
            f"{MY}/unReadSize",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "my/unReadSize")

    def test_detail_no_token(self):
        _no_token_401(f"{MY}/detail")

    def test_detail_with_token(self, auth_headers):
        resp = requests.get(
            f"{MY}/detail",
            params={"id": 999999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "my/detail(not found)")

    def test_read_all_no_token(self):
        _no_token_401(f"{MY}/readAll", method="post", json={})

    def test_read_all_with_token(self, auth_headers):
        resp = requests.post(
            f"{MY}/readAll",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "my/readAll")


# ═══════════════════════════════════════════════════════════════════════════════
# 消息模板
# ═══════════════════════════════════════════════════════════════════════════════

class TestMessageTemplate:

    def test_template_list_no_token(self):
        _no_token_401(f"{TMPL}/list")

    def test_template_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{TMPL}/list",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "messageTemplate/list")

    def test_template_detail_with_token(self, auth_headers):
        resp = requests.get(
            f"{TMPL}/detail",
            params={"id": 999999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "messageTemplate/detail(not found)")

    def test_template_submit_no_token(self):
        _no_token_401(f"{TMPL}/submit", method="post", json={})

    def test_template_remove_no_token(self):
        _no_token_401(f"{TMPL}/remove", method="post", json={})

    def test_template_update_switch_no_token(self):
        _no_token_401(f"{TMPL}/updateSwitch", method="post", json={})


# ═══════════════════════════════════════════════════════════════════════════════
# 消息发送
# ═══════════════════════════════════════════════════════════════════════════════

class TestMessageSend:

    def test_send_list_no_token(self):
        _no_token_401(f"{SEND}/list")

    def test_send_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{SEND}/list",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "messageSend/list")

    def test_send_detail_with_token(self, auth_headers):
        resp = requests.get(
            f"{SEND}/detail",
            params={"id": 999999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "messageSend/detail(not found)")

    def test_send_save_no_token(self):
        _no_token_401(f"{SEND}/save", method="post", json={})

    def test_send_remove_no_token(self):
        _no_token_401(f"{SEND}/remove", method="post", json={})
