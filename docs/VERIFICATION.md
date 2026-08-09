# 验证记录

本文件是测试、构建和运行验收证据的唯一汇总。只记录必要结论，不粘贴完整日志；产品验收条目见 [PRODUCT_DESIGN.md](PRODUCT_DESIGN.md#9-最终验收标准)。

## 最近一次完整自动验证

- 日期：2026-08-09
- 对应阶段：M2 远程同步与跨平台交接文档检查点；本轮未改业务代码、测试代码、公共配置或数据库结构
- 环境：Java 21、Spring Boot 4.1.0、MySQL 8.4；数据库密码由 `MYSQL_PASSWORD` 注入
- 直接执行 `.\mvnw.cmd test`：未通过。MySQL 拒绝 JDBC 连接并报告 `Public Key Retrieval is not allowed`；14 个不连接数据库的 Service/Controller 测试通过，应用上下文 1 个测试和 Repository 2 个测试因数据源初始化错误未完成，详见 [KI-005](KNOWN_ISSUES.md#ki-005本机-mysql-公钥检索认证要求)
- 临时在当前 PowerShell 进程以 `SPRING_DATASOURCE_URL` 覆盖本机连接 URL，并仅对 `127.0.0.1` 加入 `allowPublicKeyRetrieval=true` 后，`.\mvnw.cmd test` 通过：17 个测试，0 失败、0 错误
- 使用相同的进程级临时 URL 覆盖执行 `.\mvnw.cmd package`：通过，17 个测试全部通过并成功生成可执行 JAR
- 仓库中的 `application.properties` 未修改，仍通过 `${MYSQL_PASSWORD}` 注入密码；临时 URL 和真实密码均未写入文件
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
- 2026-08-09 的交接检查点在当前本机需要 KI-005 记录的进程级 URL 覆盖才能运行数据库相关测试；这证明代码在该连接方式下仍通过，但不等于默认公共配置已经解决不同 MySQL 认证环境的兼容性。
- 第一次运行脚本在 HTTP 业务操作前因 PowerShell 保留变量名停止；第二次因 Servlet URL 重写格式的过严断言在创建后停止。两个应用进程均已停止，遗留的 ID 12 条目随后通过删除接口清理，最终兼容 URL 重写的完整验收通过。
- `collection_items` 当前由 Hibernate `ddl-auto=update` 建立；Flyway 尚未引入，见 [KI-003](KNOWN_ISSUES.md#ki-003数据库结构仍由-ddl-autoupdate-管理)。
- M1 提交 `74d8579619b96de76eed9cda08f73ac0c94a95ab` 前未重新执行浏览器验收；该提交的交付重点是持久化模型。

## 第一版验收状态

- 已验证：基础工程、MySQL 安全配置、M1 持久化模型和 M2 公共字段 CRUD 页面流程。
- 尚未验证：M3 至 M9 的服务端校验、搜索、类型详情、标签与体验记录、统计、迁移、导入导出和 Docker。
- 必须由用户参与的最终验收：主要中文页面的浏览器观感和实际使用流程。

## 更新规则

每个可验证开发单元完成时，更新对应矩阵项及最近结果；失败只保留关键原因并在需要长期跟踪时关联 `KI-*`。`CURRENT_STATUS.md` 只引用最近结论，不复制本文件的矩阵。
