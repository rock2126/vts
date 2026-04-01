---
name: data-layer
description: "VTS 数据层开发模式。Use when: 编写 MyBatis Plus Mapper、Mapper XML 复杂查询、使用 Redis 缓存、实现 MQ 生产者或消费者、处理数据库事务。触发词: mapper, mybatis, redis cache, mq producer, mq consumer, db transaction, 数据库查询, SQL 查询, 缓存, 消息队列, 事务"
---

# Data Layer 开发模式

## MyBatis Plus（标准 CRUD）

### 简单查询（Wrapper）

```java
// 单条
XxxEntity entity = getOne(Wrappers.<XxxEntity>lambdaQuery()
    .eq(XxxEntity::getUserId, userId)
    .eq(XxxEntity::getStatus, "active"));

// 列表
List<XxxEntity> list = list(Wrappers.<XxxEntity>lambdaQuery()
    .eq(XxxEntity::getTenantId, tenantId)
    .orderByDesc(XxxEntity::getCreateTime));

// 更新
update(Wrappers.<XxxEntity>lambdaUpdate()
    .set(XxxEntity::getStatus, "closed")
    .set(XxxEntity::getUpdateTime, LocalDateTime.now())
    .eq(XxxEntity::getId, id));
```

### 分页查询

```java
// Service 实现
IPage<XxxPageVO> page = baseMapper.selectXxxPage(
    new Page<>(current, size), dto);
```

### 复杂 Mapper XML

```xml
<select id="selectXxxPage" resultType="org.trade.xxx.vo.XxxPageVO">
    SELECT
        x.id, x.user_id, x.amount, x.status,
        u.real_name AS userName
    FROM trade_xxx x
    LEFT JOIN blade_user u ON x.user_id = u.id
    <where>
        x.is_deleted = 0
        <if test="dto.userId != null">
            AND x.user_id = #{dto.userId}
        </if>
        <if test="dto.status != null and dto.status != ''">
            AND x.status = #{dto.status}
        </if>
        <if test="dto.startTime != null">
            AND x.create_time >= #{dto.startTime}
        </if>
        <if test="dto.endTime != null">
            AND x.create_time &lt;= #{dto.endTime}
        </if>
    </where>
    ORDER BY x.create_time DESC
</select>
```

### 字段策略（重要）

```java
// 允许更新 null 值的字段
@TableField(updateStrategy = FieldStrategy.ALWAYS)
private String remark;
// 注意：FieldStrategy.IGNORED 已在 MyBatis Plus 3.5.14 中移除，统一用 ALWAYS
```

---

## Redis 缓存

```java
// 注入
@Autowired
private RedisTemplate<String, Object> redisTemplate;
// 或 BladeX 的 BladeRedis
@Autowired
private BladeRedis bladeRedis;

// 设置（带 TTL）
bladeRedis.set("vts:xxx:" + id, value, Duration.ofMinutes(10));

// 获取
XxxVO cached = bladeRedis.get("vts:xxx:" + id);

// 删除
bladeRedis.del("vts:xxx:" + id);

// 分布式锁（用 Redisson）
RLock lock = redissonClient.getLock("vts:lock:xxx:" + id);
lock.lock(10, TimeUnit.SECONDS);
try {
    // 临界区
} finally {
    lock.unlock();
}
```

**Key 命名规范**: `vts:{service}:{entity}:{id}` 或 `vts:{service}:{feature}`

---

## MQ（RocketMQ / Kafka）

### 生产者

```java
@Component
@AllArgsConstructor
public class XxxProducer {
    private final RocketMQTemplate rocketMQTemplate;

    public void sendXxxEvent(XxxEventDTO dto) {
        rocketMQTemplate.convertAndSend("TOPIC_XXX", dto);
    }
}
```

### 消费者

```java
@Component
@RocketMQMessageListener(
    topic = "TOPIC_XXX",
    consumerGroup = "vts-xxx-group"
)
public class XxxConsumer implements RocketMQListener<XxxEventDTO> {

    @Override
    public void onMessage(XxxEventDTO message) {
        // 处理消息
        log.info("Received xxx event: {}", message);
    }
}
```

---

## 数据库事务

```java
@Transactional(rollbackFor = Exception.class)
public boolean createXxxWithRelated(XxxAddDTO dto) {
    // 1. 保存主记录
    XxxEntity entity = new XxxEntity();
    BeanUtils.copyProperties(dto, entity);
    save(entity);

    // 2. 保存关联记录（同一事务）
    relatedService.createRelated(entity.getId(), dto);

    return true;
}
```

---

## 注意事项

- **金额字段**：统一用 `BigDecimal`，不用 `double`/`float`
- **时间字段**：用 `LocalDateTime`，JSON 序列化用 `@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")`
- **软删除**：继承 `BaseEntity` 或 `TenantEntity` 自动有 `isDeleted` 字段
- **SQL 注入**：Mapper XML 中用 `#{}` 参数化，不用 `${}`（ORDER BY 方向除外）
- **N+1 问题**：批量查询用 `selectBatchIds()` 或 JOIN，不要在循环内查询
