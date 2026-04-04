"""
BladeX R<T> 响应断言工具。

BladeX 统一响应格式：
  {"code": 200, "success": True, "data": <T>, "msg": "操作成功"}

用法示例：
  from tests.utils.assertions import assert_blade_ok, assert_http_ok

  resp = requests.get(url, headers=auth_headers)
  data = assert_blade_ok(assert_http_ok(resp))
"""
from typing import Any

import requests


def assert_http_ok(resp: requests.Response, expected_status: int = 200, label: str = "") -> dict:
    """
    断言 HTTP 状态码并返回解析后的 JSON 响应体。

    :param resp: requests.Response 对象
    :param expected_status: 期望的 HTTP 状态码，默认 200
    :param label: 可选说明（出错时打印）
    :raises AssertionError: 状态码不匹配时
    :returns: 响应 JSON 字典
    """
    prefix = f"[{label}] " if label else ""
    assert resp.status_code == expected_status, (
        f"{prefix}期望 HTTP {expected_status}，得到 {resp.status_code}: {resp.text[:400]}"
    )
    return resp.json()


def assert_blade_ok(resp_json: dict, label: str = "") -> Any:
    """
    断言 BladeX 响应成功（code=200 且 success=True），返回 data 字段。

    :param resp_json: 响应 JSON 字典
    :param label: 可选说明（出错时打印）
    :raises AssertionError: code != 200 或 success != True
    :returns: resp_json["data"]
    """
    prefix = f"[{label}] " if label else ""
    assert resp_json.get("code") == 200, (
        f"{prefix}期望 code=200，得到 code={resp_json.get('code')}: {resp_json}"
    )
    assert resp_json.get("success") is True, (
        f"{prefix}期望 success=true: {resp_json}"
    )
    return resp_json.get("data")


def assert_blade_fail(resp_json: dict, label: str = "") -> str:
    """
    断言 BladeX 响应为业务失败（code != 200 或 success != True），返回 msg 字段。

    :param resp_json: 响应 JSON 字典
    :param label: 可选说明（出错时打印）
    :raises AssertionError: 意外成功时
    :returns: resp_json["msg"]
    """
    prefix = f"[{label}] " if label else ""
    assert resp_json.get("code") != 200 or resp_json.get("success") is not True, (
        f"{prefix}期望业务失败，但得到 success=true: {resp_json}"
    )
    return resp_json.get("msg", "")


def assert_page_ok(resp_json: dict, label: str = "") -> dict:
    """
    断言 BladeX 分页响应成功，返回 data 字典（含 records / total 等字段）。

    :param resp_json: 响应 JSON 字典
    :param label: 可选说明（出错时打印）
    :raises AssertionError: 非分页结构时
    :returns: resp_json["data"]
    """
    data = assert_blade_ok(resp_json, label=label)
    prefix = f"[{label}] " if label else ""
    assert isinstance(data, dict), f"{prefix}分页 data 应为对象: {data}"
    assert "records" in data, f"{prefix}分页 data 缺少 records 字段: {data}"
    assert "total" in data, f"{prefix}分页 data 缺少 total 字段: {data}"
    return data
