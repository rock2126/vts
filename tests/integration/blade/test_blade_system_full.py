"""
blade-system 版本管理扩展测试：
  - /blade-system/api/version/*   版本管理接口
"""
import pytest
import requests

from tests.config import GATEWAY_URL, HTTP_TIMEOUT

pytestmark = [pytest.mark.system, pytest.mark.integration]

VERSION = f"{GATEWAY_URL}/blade-system/api/version"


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


class TestVersionManagement:

    def test_version_list_no_token(self):
        _no_token_401(f"{VERSION}/list")

    def test_version_list_with_token(self, auth_headers):
        resp = requests.get(
            f"{VERSION}/list",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "version/list")

    def test_version_detail_with_token(self, auth_headers):
        resp = requests.get(
            f"{VERSION}/detail",
            params={"id": 999999999},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "version/detail(not found)")

    def test_version_add_no_token(self):
        _no_token_401(f"{VERSION}/add", method="post", json={})

    def test_version_update_no_token(self):
        _no_token_401(f"{VERSION}/update", method="post", json={})

    def test_version_delete_no_token(self):
        _no_token_401(f"{VERSION}/delete", method="post", json={})

    def test_set_ab_control_no_token(self):
        _no_token_401(f"{VERSION}/setAbControl", method="post", json={})

    def test_remark_no_token(self):
        _no_token_401(f"{VERSION}/remark", method="post", json={})

    def test_region_list_tree_with_token(self, auth_headers):
        resp = requests.get(
            f"{VERSION}/getRegionListTree",
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        _not_500(resp, "version/getRegionListTree")
