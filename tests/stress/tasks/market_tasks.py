"""行情相关压力任务（供 locustfile.py 引用）。"""
from locust import task, TaskSet


class MarketTasks(TaskSet):
    @task(4)
    def symbol_list(self):
        self.client.get(
            "/trade-market/marketApi/symbol/list",
            params={"current": 1, "size": 30},
            name="[market] symbol/list",
        )

    @task(2)
    def public_symbol(self):
        self.client.get(
            "/trade-market/marketApi/public/symbolList",
            name="[market] public/symbolList",
        )

    @task(1)
    def data_source_page(self):
        self.client.get(
            "/trade-market/marketApi/quoteSource/page",
            params={"current": 1, "size": 10},
            name="[market] dataSource/page",
        )
