"""
Fuzz 测试 conftest：
  - 提供 Hypothesis settings（压缩测试用例、设置 deadline）
  - 提供 access_token_or_skip fixture（跳过无法连接服务时）
"""
import pytest
import requests
from hypothesis import settings, HealthCheck

from tests.config import GATEWAY_URL, HTTP_TIMEOUT

# 全局 Hypothesis 配置：CI 模式使用 ci profile
settings.register_profile("ci", max_examples=50, suppress_health_check=[HealthCheck.too_slow])
settings.register_profile("dev", max_examples=200, suppress_health_check=[HealthCheck.too_slow])
settings.register_profile("exhaustive", max_examples=1000)
settings.load_profile("ci")  # 默认使用 ci；通过 HYPOTHESIS_PROFILE=dev pytest 可切换


@pytest.fixture(scope="session")
def access_token_or_skip(access_token, auth_headers):
    """
    返回 (auth_headers, access_token)。
    若无法获取 token（服务未启动），跳过测试而非失败。
    """
    if not access_token:
        pytest.skip("无法获取 access_token，服务可能未启动")
    return auth_headers, access_token

