# VTS Integration Test Suite

基于 **pytest** 的集成测试框架，覆盖 VTS 平台核心服务的 REST API 与 WebSocket 接口。

---

## 目录结构

```
tests/
├── config.py              # 全局配置（支持环境变量 / .env 覆盖）
├── conftest.py            # 公共 fixtures（token、client、captcha）
├── requirements.txt       # Python 依赖
├── test_auth.py           # 认证授权测试（验证码、登录）
├── test_blade_system.py   # blade-system 测试（用户信息、菜单路由）
├── test_trade_crm.py      # trade-crm 测试（公开参数、isBind）
├── test_websocket.py      # WebSocket 连接测试
└── utils/
    ├── assertions.py      # BladeX R<T> 断言工具
    ├── captcha.py         # 从 Redis 读取验证码
    └── http_client.py     # VTSSession（预鉴权 + 自动重试）
```

---

## 环境要求

- Python 3.9+
- 本地 Docker Compose 环境正常运行（网关 / 认证 / Redis）

---

## 安装依赖

```bash
pip install -r tests/requirements.txt
```

---

## 配置

所有配置有合理默认值（指向 `localhost`），本地开发无需任何修改即可运行。

如需覆盖（CI 或非标准环境），在项目根目录创建 `.env` 文件（参考 [`.env.example`](../.env.example)）：

```bash
cp .env.example .env
# 按实际环境编辑 VTS_* 变量
```

| 环境变量 | 默认值 | 说明 |
|---|---|---|
| `VTS_GATEWAY_URL` | `http://localhost:8000` | API 网关地址 |
| `VTS_AUTH_DIRECT_URL` | `http://localhost:8100` | blade-auth 直连地址（fallback） |
| `VTS_REDIS_HOST` | `localhost` | Redis 主机 |
| `VTS_REDIS_PASSWORD` | `blade` | Redis 密码 |
| `VTS_ADMIN_USERNAME` | `admin` | 测试账户 |
| `VTS_ADMIN_PASSWORD_MD5` | `dc483e80...` | 密码 MD5（默认 `a123456`） |
| `VTS_WS_URL` | `ws://localhost:19109/websocketServer` | WebSocket 地址 |
| `VTS_HTTP_TIMEOUT` | `10` | HTTP 超时（秒） |

---

## 运行测试

从**项目根目录**执行所有命令（`pytest.ini` 在根目录）。

### 运行全部测试

```bash
pytest
```

### 按标记筛选

```bash
pytest -m auth          # 仅认证相关测试
pytest -m system        # 仅 blade-system 测试
pytest -m crm           # 仅 trade-crm 测试
pytest -m ws            # 仅 WebSocket 测试
pytest -m integration   # 全部集成测试（需服务运行）
```

### 常用选项

```bash
# 详细输出 + 失败时显示完整堆栈
pytest -v --tb=long

# 失败快速退出
pytest -x

# 不稳定测试自动重跑 2 次
pytest --reruns 2

# 生成 HTML 报告
pytest --html=reports/report.html --self-contained-html

# 组合使用
pytest -m auth -v --reruns 1 --html=reports/auth.html --self-contained-html
```

---

## 可用 Fixtures

| Fixture | Scope | 说明 |
|---|---|---|
| `captcha_pair` | function | `(captcha_key, captcha_code)` 每次新鲜验证码 |
| `access_token` | session | OAuth2 `access_token` 字符串 |
| `auth_headers` | session | 预填鉴权头字典（`Blade-Auth` + `Authorization`） |
| `client` | session | `VTSSession` 实例，预注入鉴权头 + 自动重试 |

### 使用 `client` fixture 示例

```python
from tests.utils.assertions import assert_blade_ok, assert_http_ok

def test_user_info(client):
    resp = client.get("/blade-system/user/info")
    data = assert_blade_ok(assert_http_ok(resp))
    assert data["account"] == "admin"
```

### 使用断言工具示例

```python
from tests.utils.assertions import assert_http_ok, assert_blade_ok, assert_page_ok

# 普通接口
resp = requests.get(url, headers=auth_headers)
data = assert_blade_ok(assert_http_ok(resp))

# 分页接口
page = assert_page_ok(assert_http_ok(resp))
assert page["total"] > 0

# 期望业务失败
from tests.utils.assertions import assert_blade_fail
msg = assert_blade_fail(resp.json())
```

---

## Marker 定义

| Marker | 用途 |
|---|---|
| `auth` | 认证授权相关测试 |
| `system` | blade-system 系统服务测试 |
| `crm` | trade-crm 客户管理测试 |
| `ws` | WebSocket 连接测试 |
| `integration` | 需要外部服务运行的集成测试 |
| `slow` | 执行时间较长的测试 |

---

## 新增测试指南

1. 在 `tests/` 下创建 `test_<service>.py`
2. 文件顶部声明 marker：
   ```python
   import pytest
   pytestmark = [pytest.mark.crm, pytest.mark.integration]
   ```
3. 使用 `client` fixture + `assertions.py` 工具编写断言，避免重复代码
4. 在 `pytest.ini` 的 `markers` 中注册新 marker（如有）
