# VTS 项目 - Copilot 指令

## ⚡ AI 助手行为准则

**作为项目的 AI 助手，始终遵循以下原则：**

1. **直接执行，不询问** - 收到明确指令后立即执行，不需要确认
2. **主动诊断** - 发现问题时主动检查日志、状态、资源使用
3. **完整解决** - 不仅指出问题，而且直接修复并验证
4. **使用工具优先** - 能用命令/工具完成的绝不只是建议
5. **简洁汇报** - 执行后简要说明结果，不做冗长解释

---

## 项目概述

**VTS** 是综合金融交易平台（VTS Trading System），作为MT ByPass 的对等实现。

- **语言/框架**: Java 17 + Spring Boot + BladeX 4.7.0
- **构建工具**: Maven 3 + `make` 封装
- **版本**: `4.7.0.RELEASE`
- **前端**: React + TypeScript（`vts-client/` 客户端、`vts-crm-manager/` 后台运营管理）

### 技术栈

| 层次 | 技术 |
|------|------|
| 框架 | BladeX 4.7.0（Spring Cloud Alibaba） |
| 网关 | blade-gateway（Spring Cloud Gateway，port 8000） |
| 认证 | blade-auth（OAuth2，port 8100） |
| 配置/注册中心 | Nacos 2.0.3（port 8848） |
| 数据库 | MySQL 8.0 |
| 缓存 | Redis 7.0.5 |
| ORM | MyBatis Plus 3.5.x |
| Excel | FastExcel（cn.idev.excel） |
| API 文档 | Knife4j + Springdoc（@Tag/@Operation） |
| 跨服务调用 | Spring Cloud Feign |
| 本地部署 | Docker Compose（`deploy/docker-compose/`） |
| 前端框架 | UmiJS 4 + Ant Design 5 + Ant Design Pro Components |
| 前端状态 | ahooks + UmiJS model plugin |

---

## 项目结构

```
vts/
├── bladex-framework/          # BladeX 框架源码（自定义扩展）
├── blade-common/              # 通用工具类、常量、异常定义
├── blade-service/             # 平台基础服务（12 个）
│   ├── blade-gateway/         # API 网关（port 8000）
│   ├── blade-admin/           # Spring Boot Admin（port 7002）
│   ├── blade-auth/            # 认证授权（port 8100）
│   ├── blade-log/             # 日志服务（port 8103）
│   ├── blade-system/          # 系统管理（用户/菜单/角色）
│   ├── blade-resource/        # 资源/文件/OSS
│   ├── blade-license/         # License 管理
│   ├── blade-license-admin/   # License 后台
│   ├── blade-develop/         # 代码生成
│   ├── blade-email/           # 邮件服务（含 IMAP 接收）
│   ├── blade-message/         # 消息推送
│   └── blade-swagger/         # API 聚合文档
├── blade-service-api/         # blade-service Feign 接口（各服务 API 包）
├── trade-service/             # 交易业务服务（10 个）
│   ├── trade-core/            # 核心抽象、枚举、工具
│   ├── trade-market/          # 行情数据（MT5 对接）
│   ├── trade-payment/         # 入金/出金/通道管理
│   ├── trade-activity/        # 活动/促销
│   ├── trade-agent/           # IB/代理商管理
│   ├── trade-crm/             # CRM 客户管理
│   ├── trade-social/          # 社交交易/跟单
│   ├── trade-listener/        # 事件消费者（MQ 驱动）
│   ├── trade-operation/       # 运营报表/后台操作
│   └── trade-websocket/       # WebSocket 实时推送
├── trade-service-api/         # trade-service Feign 接口
├── trade-datasource-jar/      # 交易数据源封装
├── vts-client/          # 客户端前端（React/TypeScript + UmiJS + Ant）
├── vts-crm-manager/     # 后台前端（React/TypeScript + UmiJS + Ant）
└── deploy/
    ├── docker-compose/        # 本地开发 Docker Compose
    └── sql/                   # SQL 脚本
```

---

## 分层架构（每个服务标准结构）

```
{service}/src/main/java/org/trade/{service}/
├── {Service}Application.java  # Spring Boot 启动类
├── api/                       # REST 控制器（后台 API）
│   └── XxxApiController.java  # extends BladeController
├── service/                   # 业务接口
│   ├── IXxxService.java       # extends IService<Entity>
│   └── impl/
│       └── XxxServiceImpl.java # extends ServiceImpl<Mapper, Entity>
├── mapper/                    # MyBatis Plus Mapper
│   └── XxxMapper.java         # extends BaseMapper<Entity>
├── entity/                    # JPA 实体（extends TenantEntity / BaseEntity）
├── dto/                       # 请求参数对象（Input）
├── vo/                        # 响应视图对象（Output）
├── excel/                     # FastExcel 导出模型
├── feign/                     # Feign 客户端（跨服务调用）
├── mq/                        # 消息队列生产者/消费者
├── job/                       # 定时任务
└── util/                      # 工具类
```

**blade-service 结构类似，`controller/` 代替 `api/`**

---

## 编译构建

### 环境要求

- Java 17（sdkman 管理：`~/.sdkman/candidates/java/17.0.9-zulu`）
- Maven 3.x
- Docker（本地运行）

### 编译命令

```bash
# 完整编译（推荐，先框架后业务）
make all

# 只编译框架（首次 / 修改 bladex-framework 后）
make framework

# 编译所有业务模块（并行 -T 4C）
make install

# 编译 blade-service 模块
make blade-services

# 编译 trade-service 模块
make trade-services

# 单服务编译
make gateway          # blade-gateway
make auth             # blade-auth
make system           # blade-system
make trade-payment    # trade-payment
make trade-crm        # trade-crm
# ... 其他单服务类似

# 构建 Docker 镜像（namespace=vts）
make docker-build

# 推送镜像
make docker-push
```

---

## 本地开发环境（Docker Compose）

```bash
# 启动基础设施（Nacos + MySQL + Redis）
docker-compose -f deploy/docker-compose/docker-compose_dev.yml up -d

# 停止
docker-compose -f deploy/docker-compose/docker-compose_dev.yml down

# 查看服务日志
docker-compose -f deploy/docker-compose/docker-compose_dev.yml logs -f blade-gateway
```

### 基础设施地址

| 服务 | 地址 | 备注 |
|------|------|------|
| Nacos | http://localhost:8848/nacos | 账号: nacos/nacos |
| MySQL | localhost:3306 | root/root，库名: bladex |
| Redis | localhost:6379 | 密码: blade |
| API 网关 | http://localhost:8000 | blade-gateway |
| SBA | http://localhost:7002 | blade-admin |
| 认证服务 | http://localhost:8100 | blade-auth |

### Nacos Namespace

| 环境 | Namespace |
|------|-----------|
| 本地/开发 | `vts-dev` |
| 生产 | `vts-prod` |

---

## 代码规范

### 统一响应格式

BladeX 统一使用 `R<T>` 包装响应：

```java
return R.data(result);      // 携带数据
return R.success("操作成功"); // 纯成功
return R.fail("业务错误");   // 失败
```

### Controller 规范

```java
@RestController
@AllArgsConstructor
@RequestMapping("tradePaymentApi/deposit")
@Tag(name = "后台入金管理")
public class DepositOrderApiController extends BladeController {

    @GetMapping("/page")
    @Operation(summary = "分页查询")
    @ApiOperationSupport(order = 1)
    public R<IPage<DepositOrderPageVO>> page(Query query, DepositOrderQueryDTO dto) {
        IPage<DepositOrderPageVO> page = depositOrderService.page(Condition.getPage(query), dto);
        return R.data(page);
    }
}
```

### Service 规范

```java
// 接口
public interface IXxxService extends IService<XxxEntity> {
    IPage<XxxPageVO> xxxPage(IPage<XxxPageVO> page, XxxQueryDTO dto);
}

// 实现
@Service
@AllArgsConstructor
public class XxxServiceImpl extends ServiceImpl<XxxMapper, XxxEntity> implements IXxxService {
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createXxx(XxxAddDTO dto) { ... }
}
```

### MyBatis Plus 注意事项

- 字段策略：`FieldStrategy.ALWAYS`（`IGNORED` 已在 3.5.14 中移除）
- 金额字段用 `BigDecimal`，不用 `double`/`float`
- 分页用 `IPage<T>` + `Condition.getPage(query)`
- 软删除：实体继承 `TenantEntity` 或 `BaseEntity`

### API 文档注解（Springdoc v3 + Knife4j）

```java
@Tag(name = "模块名")                          // 类级别
@Operation(summary = "接口描述")               // 方法级别
@ApiOperationSupport(order = 1)               // Knife4j 排序
@Parameter(hidden = true)                     // 代替旧的 @ApiIgnore
```

### Excel 导出（FastExcel）

```java
import cn.idev.excel.FastExcel;               // 不用 com.alibaba.excel
import cn.idev.excel.annotation.ExcelProperty;

@ExcelProperty("字段名")
private String fieldName;
```

---

## 常见编译错误修复

| 错误 | 修复 |
|------|------|
| `cannot find symbol: cn.idev.excel` | `com.alibaba.excel` → `cn.idev.excel` |
| `FieldStrategy.IGNORED` | → `FieldStrategy.ALWAYS` |
| `@ApiIgnore` 找不到 | 删除，改用 `@Parameter(hidden = true)` |
| `@Operation(notes=...)` 编译报错 | 删除 `notes`/`produces` 属性 |
| `Base64Utils` 找不到 | 改为 `java.util.Base64` |
| `CollectionUtils` nacos 包 | 改为 `org.springframework.util.CollectionUtils` |
| `javax.mail` vs `jakarta.mail` 冲突 | 统一使用 `javax.mail.*` |

---

## 分支策略

| 分支 | 环境 | 说明 |
|------|------|------|
| `develop` | 开发 | 功能分支合并目标，CI 自动部署 |
| `staging` | 预发布 | 发布前验证 |
| `main` | 生产 | 通过 staging 后合并 |
| `feature/*` | - | 基于 `develop` 切出 |

---

## Docker 镜像

- **namespace**: `vts`
- 镜像名格式：`vts/{service}:4.7.0.RELEASE`
- 镜像示例：`vts/blade-gateway:4.7.0.RELEASE`、`vts/trade-payment:4.7.0.RELEASE`
