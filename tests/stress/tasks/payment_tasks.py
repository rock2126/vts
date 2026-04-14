"""支付相关压力任务（供 locustfile.py 引用）。"""
from locust import task, TaskSet


class PaymentTasks(TaskSet):
    @task(3)
    def deposit_page(self):
        self.client.get(
            "/trade-payment/paymentApi/deposit/page",
            params={"current": 1, "size": 10},
            name="[payment] deposit/page",
        )

    @task(2)
    def withdraw_page(self):
        self.client.get(
            "/trade-payment/paymentApi/withdrawl/page",
            params={"current": 1, "size": 10},
            name="[payment] withdrawl/page",
        )

    @task(1)
    def exchange_rate(self):
        self.client.get(
            "/trade-payment/paymentApi/exchangeRate/list",
            name="[payment] exchangeRate/list",
        )
