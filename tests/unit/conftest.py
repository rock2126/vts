"""
单元测试 conftest：
  - 不依赖真实网络，mock 所有外部 IO
  - 提供基础 mock fixtures
"""
import pytest
from unittest.mock import MagicMock


@pytest.fixture
def mock_response():
    """返回一个模拟的 requests.Response 对象，默认 200 + {code:200,success:true}。"""
    resp = MagicMock()
    resp.status_code = 200
    resp.json.return_value = {"code": 200, "success": True, "data": {}, "msg": "操作成功"}
    resp.text = '{"code":200,"success":true,"data":{},"msg":"操作成功"}'
    return resp


@pytest.fixture
def mock_fail_response():
    """返回一个模拟的业务失败响应，code=400。"""
    resp = MagicMock()
    resp.status_code = 200
    resp.json.return_value = {"code": 400, "success": False, "data": None, "msg": "参数错误"}
    resp.text = '{"code":400,"success":false,"data":null,"msg":"参数错误"}'
    return resp


@pytest.fixture
def mock_page_response():
    """返回一个模拟的分页响应。"""
    resp = MagicMock()
    resp.status_code = 200
    resp.json.return_value = {
        "code": 200,
        "success": True,
        "data": {"records": [{"id": 1}, {"id": 2}], "total": 2, "current": 1, "size": 10},
        "msg": "操作成功",
    }
    return resp
