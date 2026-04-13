---
description: "为 VTS 服务生成 MyBatis Plus Mapper 方法 + XML 实现 + Service 层调用。提供服务名、表名和查询需求。触发词: mapper 查询, 写查询, 分页查询, 复杂 SQL, mybatis, mapper xml"
argument-hint: "服务名、表名、查询描述 (e.g. trade-payment, trade_deposit_order, 按 userId 分页查询状态为 processing 的入金订单)"
agent: "agent"
tools: [read, edit, search]
---

根据以下信息，为 VTS 服务生成完整的 Mapper 查询和 Service 层实现。

## 输入

请用户提供（若未提供则询问）：
1. **服务名** (如 `trade-payment`)
2. **表名** (如 `trade_deposit_order`)
3. **查询需求** (如 "按 userId 分页查询状态为 processing 的订单，按创建时间倒序")
4. **查询类型**: 单条 / 列表 / 分页 / 统计 / 更新

## 执行步骤

### Step 1 — 读取现有结构
- 读取 `{service}/src/main/java/org/trade/{service}/entity/` 确认表字段和类型
- 读取 `{service}/src/main/java/org/trade/{service}/mapper/` 了解已有 Mapper 方法
- 读取 `{service}/src/main/resources/mapper/*.xml` 了解 XML 命名规范

### Step 2 — 定义 Mapper 方法

```java
public interface XxxMapper extends BaseMapper<XxxEntity> {
    // 分页查询
    IPage<XxxPageVO> selectXxxPage(IPage<XxxPageVO> page, @Param("dto") XxxQueryDTO dto);

    // 列表查询（无需分页）
    List<XxxVO> selectXxxList(@Param("userId") Long userId, @Param("status") String status);

    // 统计
    BigDecimal sumAmountByUser(@Param("userId") Long userId);
}
```

**命名规范**：
- 查询: `selectXxxPage`, `selectXxxList`, `selectXxxById`
- 写操作: `insertXxx`, `updateXxxStatus`, `deleteXxx`（软删：`softDeleteXxx`）

### Step 3 — 实现 Mapper XML

```xml
<!-- resources/mapper/XxxMapper.xml -->
<mapper namespace="org.trade.xxx.mapper.XxxMapper">
    <select id="selectXxxPage" resultType="org.trade.xxx.vo.XxxPageVO">
        SELECT
            x.id, x.user_id, x.amount, x.status,
            x.create_time
        FROM trade_xxx x
        <where>
            x.is_deleted = 0
            <if test="dto.userId != null">
                AND x.user_id = #{dto.userId}
            </if>
            <if test="dto.status != null and dto.status != ''">
                AND x.status = #{dto.status}
            </if>
            <if test="dto.startTime != null">
                AND x.create_time &gt;= #{dto.startTime}
            </if>
            <if test="dto.endTime != null">
                AND x.create_time &lt;= #{dto.endTime}
            </if>
        </where>
        ORDER BY x.create_time DESC
    </select>
</mapper>
```

**规范**：
- 参数用 `#{}`，不用 `${}`（防 SQL 注入）
- 条件用 `<where>` 包裹
- 日期比较用 `&gt;=` / `&lt;=`（XML 转义）

### Step 4 — 实现 Service 层方法

```java
// IXxxService.java 追加
IPage<XxxPageVO> xxxPage(IPage<XxxPageVO> page, XxxQueryDTO dto);

// XxxServiceImpl.java 实现
@Override
public IPage<XxxPageVO> xxxPage(IPage<XxxPageVO> page, XxxQueryDTO dto) {
    return baseMapper.selectXxxPage(page, dto);
}
```

### Step 5 — 编译验证
提示用户：
```bash
make trade-{service}
```

## 约束
- 金额字段用 `BigDecimal`，不用 `double`
- 不在 XML 中写魔法数字（用枚举常量名称的字符串或注释说明）
- 复杂 JOIN 查询必须用 XML，简单 CRUD 用 MyBatis Plus Wrapper
