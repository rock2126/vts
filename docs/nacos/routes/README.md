动态网关配置

## 路由配置说明

普通服务的 `filters` 为空。`im-manager` 配置 `PreserveHostHeader`，用于按站点域名识别访客租户和品牌。

路径剥离（Strip Prefix）由网关全局过滤器 `RequestFilter`（order=-1000）统一处理，
会自动去掉请求路径的第一段（即服务名，如 `/trade-operation`），**不需要在路由级别重复配置 StripPrefix**。

如果路由和 RequestFilter 同时配置了 StripPrefix=1，会导致双重剥离，服务收到的路径缺少 API 前缀（如 `operationApi`）从而 404。

## 路由格式

```json
{
  "id": "trade-xxx-route",
  "order": 0,
  "predicates": [{"name": "Path", "args": {"pattern": "/trade-xxx/**"}}],
  "filters": [],
  "uri": "lb://trade-xxx"
}
```