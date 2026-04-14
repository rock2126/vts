"""
VTS 压力测试 - Locust 主入口。

运行方式：
  # 命令行无 UI（推荐 CI 使用）
  locust -f tests/stress/locustfile.py \
         --headless -u 50 -r 5 --run-time 2m \
         --host http://localhost:8000

  # Web UI（http://localhost:8089）
  locust -f tests/stress/locustfile.py --host http://localhost:8000

环境变量：
  VTS_GATEWAY_URL   - 网关地址（默认 http://localhost:8000）
  VTS_STRESS_USERS  - 目标并发用户数（默认 50）
  VTS_STRESS_RATE   - 每秒新增用户数（默认 5）
"""
import os
import time

from locust import HttpUser, TaskSet, task, between, events

from tests.stress.tasks.auth_tasks import login_and_get_token
from tests.stress.tasks.market_tasks import MarketTasks
from tests.stress.tasks.payment_tasks import PaymentTasks


# ─── 全局 token 缓存（避免每个用户都重新登录）────────────────────────────────

_shared_token: str = ""


@events.test_start.add_listener
def on_test_start(environment, **kwargs):
    """测试开始时获取一次全局 token。"""
    global _shared_token
    host = environment.host or os.getenv("VTS_GATEWAY_URL", "http://localhost:8000")
    try:
        _shared_token = login_and_get_token(host)
        print(f"\n[stress] 全局 token 获取成功: {_shared_token[:20]}...")
    except Exception as e:
        print(f"\n[stress] 全局 token 获取失败，将使用空 token: {e}")


# ─── VTS 普通用户行为 ─────────────────────────────────────────────────────────

class VTSReadOnlyUser(HttpUser):
    """
    只读用户：模拟前端用户浏览行情、查看账户信息等高频只读操作。
    并发占比：70%（权重 7）
    """
    weight = 7
    wait_time = between(0.5, 2.0)

    def on_start(self):
        if _shared_token:
            self.client.headers.update({
                "Blade-Auth": f"bearer {_shared_token}",
                "Authorization": f"Bearer {_shared_token}",
            })

    @task(5)
    def market_symbols(self):
        self.client.get(
            "/trade-market/marketApi/symbol/list",
            params={"current": 1, "size": 20},
            name="[market] symbol/list",
        )

    @task(3)
    def core_account_list(self):
        self.client.get(
            "/trade-core/coreApi/account/page",
            params={"current": 1, "size": 10},
            name="[core] account/page",
        )

    @task(2)
    def system_user_info(self):
        self.client.get(
            "/blade-system/user/info",
            name="[system] user/info",
        )

    @task(1)
    def message_unread_size(self):
        self.client.get(
            "/blade-message/message/my/unReadSize",
            name="[message] unReadSize",
        )

    @task(2)
    def crm_country_list(self):
        self.client.get(
            "/trade-crm/crmClient/public/countryList",
            name="[crm-public] countryList",
        )


class VTSAdminUser(HttpUser):
    """
    后台管理员：模拟运营人员查询报表、审核入金等中频操作。
    并发占比：20%（权重 2）
    """
    weight = 2
    wait_time = between(1.0, 4.0)

    def on_start(self):
        if _shared_token:
            self.client.headers.update({
                "Blade-Auth": f"bearer {_shared_token}",
                "Authorization": f"Bearer {_shared_token}",
            })

    @task(3)
    def deposit_order_page(self):
        self.client.get(
            "/trade-payment/paymentApi/deposit/page",
            params={"current": 1, "size": 10},
            name="[payment] deposit/page",
        )

    @task(2)
    def withdraw_order_page(self):
        self.client.get(
            "/trade-payment/paymentApi/withdrawl/page",
            params={"current": 1, "size": 10},
            name="[payment] withdrawl/page",
        )

    @task(2)
    def crm_client_page(self):
        self.client.get(
            "/trade-crm/crmApi/client/page",
            params={"current": 1, "size": 10},
            name="[crm] client/page",
        )

    @task(1)
    def operation_stat_money(self):
        self.client.get(
            "/trade-operation/operationApi/client/statMoney",
            name="[operation] statMoney",
        )

    @task(1)
    def trading_statistics_day(self):
        self.client.get(
            "/trade-operation/operationApi/trading/statisticsDay",
            name="[operation] statisticsDay",
        )


class VTSAnonUser(HttpUser):
    """
    匿名用户：模拟未登录访问公开接口（如注册流程前置），以测试防护机制。
    并发占比：10%（权重 1）
    """
    weight = 1
    wait_time = between(1.0, 3.0)

    @task(5)
    def public_country_list(self):
        self.client.get(
            "/trade-crm/crmClient/public/countryList",
            name="[anon] countryList",
        )

    @task(3)
    def public_params(self):
        self.client.get(
            "/trade-crm/crmClient/public/params",
            name="[anon] params",
        )

    @task(2)
    def captcha(self):
        self.client.get(
            "/blade-auth/oauth/captcha",
            name="[anon] captcha",
        )
