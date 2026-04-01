---
name: new-feature
description: "VTS 新功能开发工作流。Use when: 在已有服务中新增 REST 接口、实现 Service 业务逻辑、Mapper 数据层、或跑通完整的 Controller→Service→Mapper 链路。触发词: new api, add endpoint, 新接口, 新功能, 添加接口, 实现功能, service impl, mapper"
---

# New Feature / Endpoint 开发工作流

## 适用场景

- 在已有 trade-service 或 blade-service 中新增 REST 接口
- 实现完整 BladeX 分层：Controller → Service → Mapper → Entity

---

## 分层结构速查

```
{service}/src/main/java/org/trade/{service}/
  api/XxxApiController.java      ← REST 控制器（后台）
  service/IXxxService.java       ← 服务接口
  service/impl/XxxServiceImpl.java ← 服务实现
  mapper/XxxMapper.java          ← MyBatis Plus Mapper
  mapper/XxxMapper.xml           ← SQL XML（复杂查询）
  entity/XxxEntity.java          ← 数据库实体
  dto/XxxAddDTO.java             ← 新增请求 DTO
  dto/XxxQueryDTO.java           ← 查询请求 DTO
  vo/XxxPageVO.java              ← 分页响应 VO
```

---

## 完整开发步骤

### Step 1 — 读取现有结构

```
- 读取同服务的一个已有 Controller，了解路由前缀和注解规范
- 读取对应 Service 接口和实现，了解已有方法签名
- 读取 Entity，确认表结构和字段
```

### Step 2 — 定义 Entity（如新表）

```java
@Data
@TableName("trade_xxx")
@EqualsAndHashCode(callSuper = false)
public class XxxEntity extends TenantEntity {
    @ApiModelProperty("字段说明")
    private String fieldName;

    @ApiModelProperty("金额")
    private BigDecimal amount;
}
```

### Step 3 — 定义 DTO / VO

```java
// 请求 DTO
@Data
public class XxxAddDTO {
    @NotBlank(message = "名称不能为空")
    private String name;
    private BigDecimal amount;
}

// 响应 VO
@Data
public class XxxPageVO {
    private Long id;
    private String name;
    private BigDecimal amount;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
```

### Step 4 — 定义 Mapper

```java
public interface XxxMapper extends BaseMapper<XxxEntity> {
    // 复杂查询才需要自定义方法
    IPage<XxxPageVO> selectXxxPage(IPage<XxxPageVO> page, @Param("dto") XxxQueryDTO dto);
}
```

`XxxMapper.xml` 中实现：
```xml
<select id="selectXxxPage" resultType="org.trade.xxx.vo.XxxPageVO">
    SELECT x.id, x.name, x.amount, x.create_time
    FROM trade_xxx x
    <where>
        x.is_deleted = 0
        <if test="dto.name != null and dto.name != ''">
            AND x.name LIKE CONCAT('%', #{dto.name}, '%')
        </if>
    </where>
    ORDER BY x.create_time DESC
</select>
```

### Step 5 — 定义 Service

```java
public interface IXxxService extends IService<XxxEntity> {
    IPage<XxxPageVO> xxxPage(IPage<XxxPageVO> page, XxxQueryDTO dto);
    boolean createXxx(XxxAddDTO dto);
}
```

```java
@Service
@AllArgsConstructor
public class XxxServiceImpl extends ServiceImpl<XxxMapper, XxxEntity> implements IXxxService {

    @Override
    public IPage<XxxPageVO> xxxPage(IPage<XxxPageVO> page, XxxQueryDTO dto) {
        return baseMapper.selectXxxPage(page, dto);
    }

    @Override
    public boolean createXxx(XxxAddDTO dto) {
        XxxEntity entity = new XxxEntity();
        BeanUtils.copyProperties(dto, entity);
        return save(entity);
    }
}
```

### Step 6 — 实现 Controller

```java
@RestController
@AllArgsConstructor
@RequestMapping("tradeXxxApi/xxx")
@Tag(name = "后台XXX管理")
public class XxxApiController extends BladeController {

    private final IXxxService xxxService;

    @GetMapping("/page")
    @Operation(summary = "分页查询")
    @ApiOperationSupport(order = 1)
    public R<IPage<XxxPageVO>> page(Query query, XxxQueryDTO dto) {
        IPage<XxxPageVO> page = xxxService.xxxPage(Condition.getPage(query), dto);
        return R.data(page);
    }

    @PostMapping("/create")
    @Operation(summary = "新建")
    @ApiOperationSupport(order = 2)
    public R<Boolean> create(@Valid @RequestBody XxxAddDTO dto) {
        return R.data(xxxService.createXxx(dto));
    }
}
```

---

## 约束

- 不猜测字段类型，读取现有 Entity 后对齐
- 金额统一用 `BigDecimal`
- 字段策略用 `FieldStrategy.ALWAYS`，不用 `IGNORED`
- Excel import 用 `cn.idev.excel.*`
- 新增功能后提示用户运行 `make trade-{service}` 验证编译
