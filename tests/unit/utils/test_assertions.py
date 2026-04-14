"""
单元测试：tests/utils/assertions.py
测试所有断言辅助函数的正确行为（纯内存，无网络）。
"""
import pytest
from unittest.mock import MagicMock

from tests.utils.assertions import (
    assert_http_ok,
    assert_blade_ok,
    assert_blade_fail,
    assert_page_ok,
)

pytestmark = pytest.mark.unit


# ─── assert_http_ok ───────────────────────────────────────────────────────────

class TestAssertHttpOk:

    def test_returns_json_on_200(self, mock_response):
        result = assert_http_ok(mock_response)
        assert result["code"] == 200

    def test_raises_on_wrong_status(self, mock_response):
        mock_response.status_code = 404
        with pytest.raises(AssertionError, match="期望 HTTP 200"):
            assert_http_ok(mock_response)

    def test_custom_expected_status(self, mock_response):
        mock_response.status_code = 201
        mock_response.json.return_value = {"created": True}
        result = assert_http_ok(mock_response, expected_status=201)
        assert result["created"] is True

    def test_label_appears_in_error(self, mock_response):
        mock_response.status_code = 500
        with pytest.raises(AssertionError, match="my-label"):
            assert_http_ok(mock_response, label="my-label")

    def test_no_label_no_prefix(self, mock_response):
        mock_response.status_code = 500
        with pytest.raises(AssertionError) as exc_info:
            assert_http_ok(mock_response)
        assert "[" not in str(exc_info.value)[:3]


# ─── assert_blade_ok ──────────────────────────────────────────────────────────

class TestAssertBladeOk:

    def test_returns_data_on_success(self, mock_response):
        payload = {"id": 42, "name": "test"}
        mock_response.json.return_value = {"code": 200, "success": True, "data": payload}
        result = assert_blade_ok(mock_response.json())
        assert result == payload

    def test_raises_when_code_not_200(self, mock_fail_response):
        with pytest.raises(AssertionError, match="code=200"):
            assert_blade_ok(mock_fail_response.json())

    def test_raises_when_success_false(self):
        resp_json = {"code": 200, "success": False, "data": None}
        with pytest.raises(AssertionError, match="success=true"):
            assert_blade_ok(resp_json)

    def test_data_none_is_ok(self):
        resp_json = {"code": 200, "success": True, "data": None}
        result = assert_blade_ok(resp_json)
        assert result is None

    def test_data_list_is_ok(self):
        resp_json = {"code": 200, "success": True, "data": [1, 2, 3]}
        result = assert_blade_ok(resp_json)
        assert result == [1, 2, 3]


# ─── assert_blade_fail ────────────────────────────────────────────────────────

class TestAssertBladeFail:

    def test_returns_msg_on_failure(self, mock_fail_response):
        msg = assert_blade_fail(mock_fail_response.json())
        assert msg == "参数错误"

    def test_raises_when_actually_success(self, mock_response):
        with pytest.raises(AssertionError, match="success=true"):
            assert_blade_fail(mock_response.json())

    def test_code_not_200_is_fail(self):
        resp_json = {"code": 401, "success": False, "msg": "未授权"}
        msg = assert_blade_fail(resp_json)
        assert msg == "未授权"

    def test_missing_msg_returns_empty(self):
        resp_json = {"code": 500, "success": False}
        msg = assert_blade_fail(resp_json)
        assert msg == ""


# ─── assert_page_ok ───────────────────────────────────────────────────────────

class TestAssertPageOk:

    def test_returns_data_on_valid_page(self, mock_page_response):
        data = assert_page_ok(mock_page_response.json())
        assert "records" in data
        assert "total" in data
        assert len(data["records"]) == 2

    def test_raises_when_data_is_not_dict(self):
        resp_json = {"code": 200, "success": True, "data": [1, 2, 3]}
        with pytest.raises(AssertionError, match="分页 data 应为对象"):
            assert_page_ok(resp_json)

    def test_raises_when_missing_records(self):
        resp_json = {"code": 200, "success": True, "data": {"total": 0}}
        with pytest.raises(AssertionError, match="records"):
            assert_page_ok(resp_json)

    def test_raises_when_missing_total(self):
        resp_json = {"code": 200, "success": True, "data": {"records": []}}
        with pytest.raises(AssertionError, match="total"):
            assert_page_ok(resp_json)

    def test_empty_records_is_ok(self):
        resp_json = {"code": 200, "success": True, "data": {"records": [], "total": 0}}
        data = assert_page_ok(resp_json)
        assert data["total"] == 0
