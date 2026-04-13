---
description: "Scaffold a complete new API endpoint in VTS (Controller → Service → Mapper). Provide the service name, endpoint name, and what it does."
argument-hint: "服务名, 接口名, 功能描述 (e.g. trade-payment, createWithdrawalOrder, 创建出金订单)"
agent: "agent"
tools: [read, edit, search]
---

根据以下信息，在 VTS 中完整实现一个新接口，严格遵循 BladeX 分层规范。

## 输入

请用户提供（若未提供则主动询问）：
1. **服务名** (如 `trade-payment`, `trade-crm`, `blade-system`)
2. **接口名** (如 `CreateWithdrawalOrder`)
3. **功能描述** (如 "创建出金订单，校验余额后写入数据库")
4. **接口类型**: GET（查询）或 POST（写操作）
5. **入参字段** (如 `userId Long, amount BigDecimal, channelId Long`)
6. **出参字段** (如 `orderId Long, status String`)

## 执行步骤

### Step 1 — 读取现有结构
- 读取 `{service}/src/main/java/org/trade/{service}/` 目录结构
  （blade-service 路径为 `blade-service/{service}/src/main/java/org/springblade/{service}/`）
- 读取一个已有 Controller，了解路由前缀（如 `tradePaymentApi/deposit`）
- 读取相关 Entity，确认表字段
- 读取 Service 接口，了解现有方法签名

### Step 2 — 定义/更新 DTO 和 VO
在 `dto/` 追加请求对象，`vo/` 追加响应对象：
```java
@Data
public class XxxAddDTO {
    @NotNull(message = "userId 不能为空")
    private Long userId;
    private BigDecimal amount;
}
```

### Step 3 — 更新 Mapper（如需新查询）
在 `mapper/XxxMapper.java` 追加方法：
```java
IPage<XxxPageVO> selectXxxPage(IPage<XxxPageVO> page, @Param("dto") XxxQueryDTO dto);
```
在 `mapper/XxxMapper.xml` 实现 SQL（用 `#{}` 参数化，加 `<where>` 条件）。

### Step 4 — 更新 Service 接口和实现
`IXxxService.java` 追加方法签名，`impl/XxxServiceImpl.java` 实现：
- 写操作加 `@Transactional(rollbackFor = Exception.class)`
- 金额用 `BigDecimal`

### Step 5 — 实现 Controller
在 `api/XxxApiController.java` 添加方法（trade-service 用 `api/`，部分服务同时有 `controller/` 和 `api/`）：
```java
@PostMapping("/create")
@Operation(summary = "新建XXX")
@ApiOperationSupport(order = N)
public R<Long> create(@Valid @RequestBody XxxAddDTO dto) {
    return R.data(xxxService.createXxx(dto));
}
```

### Step 6 — 提示编译验证
提示用户执行：
```bash
# trade-service 单服务
make trade-{service}        # e.g. make trade-payment, make trade-crm, make trade-social

# blade-service 单服务
make {service}              # e.g. make gateway, make auth, make system

# 或编译并构建镜像
make docker-trade-{service} # e.g. make docker-trade-payment
make docker-{service}       # e.g. make docker-gateway
```

## 约束
- 不猜测字段类型，读取 Entity 后对齐
- Excel import 用 `cn.idev.excel.*`
- 字段策略用 `FieldStrategy.ALWAYS`
- API 文档注解用 Springdoc v3（`@Tag`, `@Operation`），不用 Swagger 2
- 无 `feign/`、`mq/` 目录的服务不需要强行创建，按需添加
