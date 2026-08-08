# 验证记录

本文件是测试、构建和运行验收证据的唯一汇总。只记录必要结论，不粘贴完整日志；产品验收条目见 [PRODUCT_DESIGN.md](PRODUCT_DESIGN.md#9-最终验收标准)。

## 最近一次完整自动验证

- 日期：2026-08-08
- 对应阶段：M2 基础 CRUD
- 环境：Java 21、Spring Boot 4.1.0、MySQL 8.4；数据库密码由 `MYSQL_PASSWORD` 注入
- `.\mvnw.cmd test`：通过，共 17 个测试，0 失败、0 错误
- `.\mvnw.cmd package`：通过，成功生成可执行 JAR
- 非阻塞警告：Mockito/Byte Buddy 动态代理加载提醒，跟踪于 [KI-001](KNOWN_ISSUES.md#ki-001mockitobyte-buddy-动态代理加载警告)

## 分层覆盖矩阵

| 编号 | 范围 | 证据 | 最近结果 |
| --- | --- | --- | --- |
| V-001 | 应用上下文与数据源 | `MediaGameCollectionApplicationTests` | 通过 |
| V-002 | CollectionItem 保存、ID、枚举和时间戳 | `CollectionItemRepositoryTests.savesAndReloadsCollectionItemWithGeneratedValues` | 通过 |
| V-003 | 评分范围与一位小数 | `CollectionItemRepositoryTests.rejectsRatingsOutsideRangeOrWithTooManyDecimalPlaces` | 通过 |
| V-004 | Service CRUD 与 Form 映射 | `CollectionItemServiceTests`（6 个测试） | 通过 |
| V-005 | Controller、模板与页面流程 | `CollectionItemControllerTests`（8 个测试）及真实 HTTP CRUD | 通过 |
| V-006 | 搜索、筛选、排序与分页 | M4 Repository/Service/Web 测试 | 未开始 |
| V-007 | 类型详情、标签、进度与体验记录 | M5/M6 测试 | 未开始 |
| V-008 | 仪表盘和统计聚合 | M7 查询与页面测试 | 未开始 |
| V-009 | Flyway 空库与已有库兼容 | M8 迁移测试 | 未开始 |
| V-010 | JSON/CSV 往返和 Docker | M9 集成验证 | 未开始 |

## 运行与数据库验证

- M0 曾验证 Spring Boot 成功启动、JPA/Hikari 连接 MySQL，`GET /` 返回 HTTP 200，Thymeleaf 显示中文测试首页。
- M1 Repository 测试使用事务回滚；验证结束时 `collection_items` 记录数为 0，未残留测试行。
- M2 使用打包 JAR 和真实 MySQL 验证 `GET /`、`GET /items`、`GET /items/new`、CSS、创建、详情、编辑、更新、删除以及删除后 404；最终列表不再包含验收条目。
- 第一次运行脚本在 HTTP 业务操作前因 PowerShell 保留变量名停止；第二次因 Servlet URL 重写格式的过严断言在创建后停止。两个应用进程均已停止，遗留的 ID 12 条目随后通过删除接口清理，最终兼容 URL 重写的完整验收通过。
- `collection_items` 当前由 Hibernate `ddl-auto=update` 建立；Flyway 尚未引入，见 [KI-003](KNOWN_ISSUES.md#ki-003数据库结构仍由-ddl-autoupdate-管理)。
- M1 提交 `74d8579619b96de76eed9cda08f73ac0c94a95ab` 前未重新执行浏览器验收；该提交的交付重点是持久化模型。

## 第一版验收状态

- 已验证：基础工程、MySQL 安全配置、M1 持久化模型和 M2 公共字段 CRUD 页面流程。
- 尚未验证：M3 至 M9 的服务端校验、搜索、类型详情、标签与体验记录、统计、迁移、导入导出和 Docker。
- 必须由用户参与的最终验收：主要中文页面的浏览器观感和实际使用流程。

## 更新规则

每个可验证开发单元完成时，更新对应矩阵项及最近结果；失败只保留关键原因并在需要长期跟踪时关联 `KI-*`。`CURRENT_STATUS.md` 只引用最近结论，不复制本文件的矩阵。
