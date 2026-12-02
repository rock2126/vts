# VTS Test Suite

基于 **pytest** 的多层测试框架，覆盖 VTS 平台所有核心服务的 REST API、WebSocket、工具模块边界及高并发场景。

---

## 目录结构

```
tests/
├── config.py                  # 全局配置（支持环境变量 / .env 覆盖）
├── conftest.py                # 全局 fixtures（token、auth_headers、client）
├── requirements.txt           # Python 依赖
│
├── unit/                      # 单元测试（纯内存，无需外部服务）
│   ├── conftest.py            # mock fixtures（mock_response、mock_page_response 等）
│   ├── config/
│   │   └── test_config.py    # 配置默认值 & env 覆盖逻辑
│   └── utils/
│       ├── test_assertions.py # assert_blade_ok / assert_page_ok 等工具函数
│       └── test_http_client.py# VTSSession 重试逻辑、header 注入
│
├── integration/               # 集成测试（需要 Docker Compose 环境运行）
│   ├── conftest.py            # 自动打 integration 标记
│   ├── blade/                 # BladeX 平台服务
│   │   ├── test_auth.py       # 认证授权（验证码、登录、Token）
│   │   ├── test_blade_system.py
│   │   ├── test_blade_system_full.py  # 版本管理
│   │   ├── test_blade_message.py
│   │   └── test_blade_email.py
│   └── trade/                 # 交易业务服务
│       ├── test_trade_core.py
│       ├── test_trade_crm.py
│       ├── test_trade_crm_full.py
│       ├── test_trade_payment.py
│       ├── test_trade_market.py
│       ├── test_trade_social.py
│       ├── test_trade_operation.py
│       ├── test_trade_agent.py
│       ├── test_trade_activity.py
│       └── test_websocket.py
│
├── fuzz/                      # 模糊测试（Hypothesis，需要服务运行）
│   ├── conftest.py            # Hypothesis profile 配置 & access_token_or_skip fixture
│   ├── test_fuzz_auth.py      # 随机凭证 / grant_type / tenant_id / 验证码
│   └── test_fuzz_payment.py   # 越界分页 / 异常金额 / SQL注入 / XSS 检测
│
├── stress/                    # 压力测试（Locust，独立运行，不经过 pytest）
│   ├── locustfile.py          # 三类用户行为：只读(70%)、管理员(20%)、匿名(10%)
│   └── tasks/
│       ├── auth_tasks.py      # 登录获取 token
│       ├── market_tasks.py    # 行情接口任务
│       └── payment_tasks.py   # 支付接口任务
│
└── utils/                     # 共享工具（所有层均可使用）
    ├── assertions.py          # BladeX R<T> 断言工具
    ├── captcha.py             # 从 Redis 读取验证码
    └── http_client.py         # VTSSession（预鉴权 + GET 网络错误重试）
```

---

## 环境要求

- Python 3.9+
- 本地 Docker Compose 环境正常运行（网关 / 认证 / Redis）
- 单元测试无需外部依赖

---

## 安装依赖

```bash
pip install -r tests/requirements.txt
```

---

## 配置

所有配置有合理默认值（指向 `localhost`），本地开发无需修改即可运行。

如需覆盖（CI 或非标准环境），在项目根目录创建 `.env`（参考 [`.env.example`](../.env.example)）：

```bash
cp .env.example .env
```

| 环境变量 | 默认值 | 说明 |
|---|---|---|
| `VTS_GATEWAY_URL` | `http://localhost:8000` | API 网关地址 |
| `VTS_AUTH_DIRECT_URL` | `http://localhost:8100` | blade-auth 直连地址（fallback） |
| `VTS_REDIS_HOST` | `localhost` | Redis 主机 |
| `VTS_REDIS_PASSWORD` | `blade` | Redis 密码 |
| `VTS_ADMIN_USERNAME` | `admin` | 测试账户 |
| `VTS_ADMIN_PASSWORD_MD5` | `4e71002969...` | 密码 MD5（默认 `Aa123456.`） |
| `VTS_WS_URL` | `ws://localhost:19109/websocketServer` | WebSocket 地址 |
| `VTS_HTTP_TIMEOUT` | `10` | HTTP 超时（秒） |

---

## 运行测试

所有命令从**项目根目录**执行（`pytest.ini` 位于根目录）。

### 单元测试（无需服务，秒级完成）

```bash
pytest tests/unit -v
```

### 集成测试（需 Docker Compose 运行）

```bash
# 全部集成测试
pytest tests/integration -v

# 按服务筛选
pytest tests/integration/blade -v
pytest tests/integration/trade -v

# 按 marker 筛选
pytest -m auth
pytest -m payment
pytest -m crm
pytest -m ws
```

### Fuzz 测试（需服务运行）

```bash
# 默认使用 ci profile（max_examples=50）
pytest tests/fuzz -v

# 使用 dev profile 增加样本量（max_examples=200）
HYPOTHESIS_PROFILE=dev pytest tests/fuzz -v

# 穷举模式（max_examples=1000，耗时较长）
HYPOTHESIS_PROFILE=exhaustive pytest tests/fuzz -v
```

### 压力测试（Locust，独立运行）

```bash
# 命令行无 UI（推荐 CI）
locust -f tests/stress/locustfile.py \
       --headless -u 50 -r 5 --run-time 2m \
       --host http://localhost:8000

# Web UI（访问 http://localhost:8089）
locust -f tests/stress/locustfile.py --host http://localhost:8000
```

### 常用选项

```bash
# 失败快速退出
pytest tests/unit -x

# 失败时显示完整堆栈
pytest tests/integration -v --tb=long

# 不稳定测试自动重跑
pytest tests/integration --reruns 2

# 生成 HTML 报告
pytest tests/ --html=reports/report.html --self-contained-html

# 排除集成测试（仅跑单元）
pytest -m "not integration and not fuzz"
```

---

## Marker 定义

| Marker | 层 | 说明 |
|---|---|---|
| `unit` | unit/ | 纯内存单元测试，不依赖外部服务 |
| `integration` | integration/ | 需要 Docker Compose 环境 |
| `fuzz` | fuzz/ | Hypothesis 模糊测试 |
| `auth` | integration | 认证授权（验证码、登录） |
| `system` | integration | blade-system 系统服务 |
| `crm` | integration | trade-crm 客户管理 |
| `payment` | integration | trade-payment 入金出金 |
| `core` | integration | trade-core 账户/订单/品种 |
| `market` | integration | trade-market 行情数据 |
| `social` | integration | trade-social 社交跟单 |
| `operation` | integration | trade-operation 运营报表 |
| `agent` | integration | trade-agent 代理商 |
| `activity` | integration | trade-activity 活动促销 |
| `message` | integration | blade-message 消息通知 |
| `email` | integration | blade-email 邮件服务 |
| `ws` | integration | WebSocket 连接 |
| `slow` | 通用 | 执行时间较长 |

---

## 可用 Fixtures

| Fixture | Scope | 说明 |
|---|---|---|
| `captcha_pair` | function | `(captcha_key, captcha_code)` 每次新鲜验证码 |
| `access_token` | session | OAuth2 `access_token` 字符串 |
| `auth_headers` | session | 预填鉴权头（`Blade-Auth` + `Authorization`） |
| `client` | session | `VTSSession` 实例，预注入鉴权头 + GET 网络错误重试 |
| `mock_response` | function | unit/ 用 mock 响应（200 + code=200） |
| `mock_fail_response` | function | unit/ 用 mock 失败响应（code=400） |
| `mock_page_response` | function | unit/ 用 mock 分页响应 |
| `access_token_or_skip` | session | fuzz/ 用，无 token 时自动 skip |

---

## 编写新测试指南

### 单元测试

```python
# tests/unit/utils/test_my_util.py
import pytest
from tests.utils.assertions import assert_blade_ok

pytestmark = pytest.mark.unit

class TestMyUtil:
    def test_something(self, mock_response):
        result = assert_blade_ok(mock_response.json())
        assert result is not None
```

### 集成测试

```python
# tests/integration/trade/test_trade_xxx.py
import pytest, requests
from tests.config import GATEWAY_URL, HTTP_TIMEOUT

pytestmark = [pytest.mark.xxx, pytest.mark.integration]

class TestXxx:
    def test_page_no_token(self):
        resp = requests.get(f"{GATEWAY_URL}/trade-xxx/xxxApi/page", timeout=HTTP_TIMEOUT)
        assert resp.status_code == 401

    def test_page_with_token(self, auth_headers):
        resp = requests.get(
            f"{GATEWAY_URL}/trade-xxx/xxxApi/page",
            params={"current": 1, "size": 10},
            headers=auth_headers, timeout=HTTP_TIMEOUT,
        )
        assert resp.status_code != 500
```

### Fuzz 测试

```python
# tests/fuzz/test_fuzz_xxx.py
import pytest, requests
from hypothesis import given, settings
from hypothesis import strategies as st
from tests.config import GATEWAY_URL, HTTP_TIMEOUT

pytestmark = [pytest.mark.fuzz, pytest.mark.integration]

class TestFuzzXxx:
    @given(param=st.text(min_size=0, max_size=100))
    @settings(max_examples=30, deadline=5000)
    def test_random_param_no_500(self, access_token_or_skip, param):
        headers, _ = access_token_or_skip
        resp = requests.get(
            f"{GATEWAY_URL}/trade-xxx/xxxApi/search",
            params={"keyword": param},
            headers=headers, timeout=HTTP_TIMEOUT,
        )
        assert resp.status_code != 500
```
