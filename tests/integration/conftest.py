"""
integration/ 子目录 conftest：
  - 自动为所有集成测试打上 integration 标记
  - fixtures 继承自顶层 tests/conftest.py（pytest 会自动向上查找）
"""
import pytest


def pytest_collection_modifyitems(items):
    for item in items:
        if "integration" in str(item.fspath):
            item.add_marker(pytest.mark.integration)
