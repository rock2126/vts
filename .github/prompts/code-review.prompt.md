---
description: "Review current file or selection against VTS BladeX conventions. Checks layering, MyBatis Plus usage, error handling, security, and API doc annotations."
argument-hint: "可选：指定重点检查方面 (e.g. MyBatis Plus, 事务, Feign, 安全)"
agent: "agent"
tools: [read, search]
---

对当前文件（或用户指定的代码）进行 VTS 规范审查。

## 审查范围识别

先判断文件所属层次：
- `api/*.java` 或 `controller/*.java` → Controller 层规范
- `service/I*.java` → Service 接口规范
- `service/impl/*.java` → Service 实现规范
- `mapper/*.java` → Mapper 接口规范
- `mapper/*.xml` → Mapper XML 规范
- `entity/*.java` → 实体类规范
- `dto/*.java` / `vo/*.java` → DTO/VO 规范
- `feign/*.java` → Feign 客户端规范

## Controller 层审查

- [ ] 继承 `BladeController`
- [ ] 类注解完整：`@RestController`, `@AllArgsConstructor`, `@RequestMapping`, `@Tag(name = "...")`
- [ ] 方法注解：`@Operation(summary = "...")`, `@ApiOperationSupport(order = n)`
- [ ] 返回类型统一用 `R<T>`
- [ ] 分页用 `Query query` + `Condition.getPage(query)`
- [ ] 无 `@ApiIgnore`（已废弃），改用 `@Parameter(hidden = true)`
- [ ] 无 Springfox 旧 import

## Service 层审查

- [ ] 接口继承 `IService<Entity>`
- [ ] 实现类继承 `ServiceImpl<Mapper, Entity>`，有 `@Service`
- [ ] 写操作有 `@Transactional(rollbackFor = Exception.class)`
- [ ] 复杂查询委托给 Mapper，不在 Service 拼接 SQL

## MyBatis Plus 审查

- [ ] 无 `FieldStrategy.IGNORED`（用 `ALWAYS`）
- [ ] 金额字段类型为 `BigDecimal`（不用 `double`/`float`）
- [ ] Wrapper 查询优先用 Lambda 形式（`lambdaQuery()`）
- [ ] 分页用 `IPage<T>` + `new Page<>(current, size)`

## Mapper XML 审查

- [ ] 参数用 `#{}` 不用 `${}`（防 SQL 注入，ORDER BY 方向除外）
- [ ] 条件用 `<where>` 包裹，不手动拼 `WHERE 1=1`
- [ ] 结果映射 `resultType` 指向正确的 VO 类全路径

## 安全审查

- [ ] 无硬编码密码、密钥、IP（应在 Nacos 配置）
- [ ] 分页查询有 LIMIT（通过 `Query` 参数强制）
- [ ] 敏感字段（密码、银行卡号）不出现在 VO / 日志中
- [ ] Excel 导出无敏感字段

## Excel 审查

- [ ] import 为 `cn.idev.excel.*`（不用 `com.alibaba.excel.*`）

## 输出格式

```
✅ 通过 / ❌ 问题（说明原因 + 修复建议） / ⚠️ 建议（可选改进）
```

逐条列出，然后给出总体评价。
