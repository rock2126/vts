---
name: trade-social
description: "VTS 社交交易（trade-social）服务开发指南。Use when: 修改或新增跟单接口、理解跟单业务逻辑、处理跟单/取消跟单流程、对接 MT5 跟单数据。触发词: trade-social, social trading, 跟单, 跟随, 信号源, follow, copy trade, 申购"
---

# trade-social 服务开发指南

## 服务位置

```
trade-service/trade-social/
  src/main/java/org/trade/social/
    api/               ← REST 控制器（后台管理接口）
    controller/        ← REST 控制器（部分前台/通用接口）
    service/           ← 业务接口（IXxxService）
    service/impl/      ← 业务实现（XxxServiceImpl）
    mapper/            ← MyBatis Plus Mapper
                       ← resources/mapper/*.xml（复杂 SQL）
    entity/            ← JPA 实体（extend TenantEntity / BaseEntity）
    dto/               ← 请求 DTO
    vo/                ← 响应 VO（vo/admin/, vo/detail/, vo/save/）
    constants/         ← 常量定义（不用魔法数字）
    excel/             ← FastExcel 导出模型
    handler/           ← 特殊业务处理器
    task/              ← 定时任务（用 task/ 不是 job/）
    config/            ← Spring @Configuration 配置类
    config/converter/  ← 类型转换器
    exception/         ← 自定义异常类
    wrapper/           ← 结果装配器
    util/              ← 工具类
```

**注意**：trade-social 使用 `task/` 存放定时任务（不是 `job/`），使用 `constants/` 存常量（不是 `enums/`）。

## 标准开发流程

### 1. 读取已有代码

开始前必须先读取：
- `api/` 目录下同类 Controller，了解路由前缀和注解
- `service/I*.java` 接口，了解已有方法
- `entity/` 相关实体，确认表结构

### 2. 遵循 BladeX 分层规范

```
Controller → Service → Mapper
```

- Controller 只做参数接收和响应封装，不含业务逻辑
- Service 实现处理业务规则和事务
- Mapper / XML 处理数据库查询

### 3. Feign 跨服务调用

trade-social 通常需要调用：
- `trade-payment`：查询充值状态
- `trade-market`：获取行情（MT5 数据）
- `blade-system`：用户信息

```java
@FeignClient(name = "trade-market")
public interface ITradeMarketClient {
    @GetMapping("/tradeMarketApi/xxx")
    R<XxxVO> getXxx(@RequestParam Long loginId);
}
```

### 4. 事务处理

跟单创建涉及多表，必须加事务：

```java
@Transactional(rollbackFor = Exception.class)
public boolean createFollow(FollowAddDTO dto) {
    // 1. 创建跟单记录
    // 2. 更新信号源统计
    // 3. 发送 MQ 事件
}
```

## 注意事项

- 金额字段用 `BigDecimal`
- 常量定义在 `constants/` 目录，不用魔法数字（trade-social 无 `enums/` 目录）
- 定时任务放 `task/` 目录，不是 `job/`
- Excel 导出用 `cn.idev.excel.*`（不用 easyexcel / com.alibaba.excel）
- trade-social **没有** `feign/` 和 `mq/` 目录，跨服务调用通过 HTTP client 实现
