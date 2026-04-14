"""
单元测试：tests/config.py
验证配置模块的默认值和环境变量覆盖逻辑。
"""
import importlib
import os
import pytest

pytestmark = pytest.mark.unit


class TestConfigDefaults:
    """验证默认配置值。"""

    def test_gateway_url_default(self):
        import tests.config as cfg
        assert cfg.GATEWAY_URL.startswith("http")

    def test_admin_username_default(self):
        import tests.config as cfg
        assert cfg.ADMIN_USERNAME == "admin"

    def test_admin_password_md5_format(self):
        import tests.config as cfg
        # MD5 应是 32 位十六进制字符串
        assert len(cfg.ADMIN_PASSWORD_MD5) == 32
        assert all(c in "0123456789abcdef" for c in cfg.ADMIN_PASSWORD_MD5)

    def test_tenant_id_default(self):
        import tests.config as cfg
        assert cfg.TENANT_ID == "000000"

    def test_redis_port_is_int(self):
        import tests.config as cfg
        assert isinstance(cfg.REDIS_PORT, int)
        assert cfg.REDIS_PORT > 0

    def test_http_timeout_is_positive_int(self):
        import tests.config as cfg
        assert isinstance(cfg.HTTP_TIMEOUT, int)
        assert cfg.HTTP_TIMEOUT > 0

    def test_ws_timeout_is_positive_int(self):
        import tests.config as cfg
        assert isinstance(cfg.WS_TIMEOUT, int)
        assert cfg.WS_TIMEOUT > 0

    def test_captcha_key_prefix_set(self):
        import tests.config as cfg
        assert cfg.CAPTCHA_KEY_PREFIX

    def test_basic_auth_starts_with_basic(self):
        import tests.config as cfg
        assert cfg.BASIC_AUTH.startswith("Basic ")


class TestConfigEnvOverride:
    """验证环境变量可覆盖配置。"""

    def test_gateway_url_override(self, monkeypatch):
        monkeypatch.setenv("VTS_GATEWAY_URL", "http://custom:9999")
        import tests.config as cfg
        importlib.reload(cfg)
        assert cfg.GATEWAY_URL == "http://custom:9999"
        importlib.reload(cfg)  # 恢复

    def test_redis_port_override(self, monkeypatch):
        monkeypatch.setenv("VTS_REDIS_PORT", "6380")
        import tests.config as cfg
        importlib.reload(cfg)
        assert cfg.REDIS_PORT == 6380
        importlib.reload(cfg)

    def test_http_timeout_override(self, monkeypatch):
        monkeypatch.setenv("VTS_HTTP_TIMEOUT", "30")
        import tests.config as cfg
        importlib.reload(cfg)
        assert cfg.HTTP_TIMEOUT == 30
        importlib.reload(cfg)
