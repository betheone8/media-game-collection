# 开发日志

## 当前仓库状态

- 仓库：`https://github.com/betheone8/media-game-collection`
- 当前分支：`main`，跟踪 `origin/main`
- 最近提交：`c6aefed docs: establish project guidelines and development plan`
- 当前阶段：M1 核心领域与持久化
- 正式业务代码：M1 最小持久化切片已完成并通过验证

## 已作出的技术决策

- 使用 Java 21 和当前 Spring Boot 版本，不为追求新版本主动升级依赖。
- 使用 Spring MVC + Thymeleaf 的服务端渲染单体架构，不采用前后端分离。
- 使用 Spring Data JPA 访问 MySQL，开发阶段保留 `ddl-auto=update`。
- 第一阶段用一个 `CollectionItem` 统一表示书籍、电影、剧集和游戏。
- 媒体类型和收藏状态使用枚举，避免自由文本造成不一致。
- 枚举通过 `EnumType.STRING` 持久化，避免枚举顺序变化破坏历史数据。
- 实体时间戳使用 JPA `@PrePersist` 和 `@PreUpdate` 回调维护，不额外启用审计配置。
- `CollectionItem` 不使用 Lombok `@Data`，不自动生成实体的 `equals`、`hashCode` 和 `toString`。
- 数据库密码由 `MYSQL_PASSWORD` 环境变量提供，不写入 Git 跟踪文件。
- 每轮只交付一个可独立验证的任务，并同步测试、项目计划和开发日志。

## 开发记录

### 2026-08-08：项目初始化与安全配置

修改内容：

- 建立 Java 21、Spring Boot、Maven Wrapper 基础工程。
- 配置 Spring MVC、Thymeleaf、Spring Data JPA、MySQL、Lombok、DevTools 和测试依赖。
- 新增最小首页控制器和 Thymeleaf 中文测试首页。
- 将数据库密码改为 `MYSQL_PASSWORD` 环境变量占位符。
- 补充 `.env`、`application-local.properties`、`target/` 和 IDE 文件忽略规则。
- 创建并推送首次提交 `564ce5c`。

测试结果：

- `mvnw.cmd test` 通过：1 个测试，0 失败。
- Spring Boot 启动成功，JPA/Hikari 成功连接 `media_game_collection`。
- `GET /` 返回 HTTP 200，Thymeleaf 正确显示指定中文内容。

后续任务：

- 建立项目协作规范、项目计划和持续开发日志。

### 2026-08-08：建立项目规范与开发计划

修改内容：

- 新增根目录 `AGENTS.md`，定义任务边界、安全、测试、文档和 Git 规则。
- 新增 `docs/PROJECT_PLAN.md`，明确第一版范围、领域模型和 M0 至 M8 路线。
- 新增 `docs/DEVELOPMENT_LOG.md`，记录初始化结果和后续开发历史。
- 未创建或修改收藏管理业务代码。

测试结果：

- `.\mvnw.cmd test` 通过：1 个测试，0 失败、0 错误。
- `.\mvnw.cmd package` 通过，成功生成可执行 JAR。
- 测试和构建期间 JPA/Hikari 成功连接 MySQL 8.4 的 `media_game_collection`。
- 仅出现 Mockito/Byte Buddy 关于未来 JDK 动态代理加载策略的非阻塞警告，本轮不为消除警告调整依赖。

后续任务：

- M1 最小持久化切片：实现领域枚举、`CollectionItem`、Repository 和 JPA 测试，不开发业务页面。

### 2026-08-08：M1 最小持久化切片

修改内容：

- 新增 `MediaType` 和 `CollectionStatus` 枚举。
- 新增统一核心实体 `CollectionItem`，明确必填列、字符串长度、长文本、日期和时间戳映射。
- 枚举以字符串形式存储；评分使用 `DECIMAL(3,1)`，并限制为 0.0～10.0。
- 使用 JPA 生命周期回调自动生成 `createdAt`，并在更新时维护 `updatedAt`。
- 新增 `CollectionItemRepository`。
- 新增事务回滚的持久化测试，未向数据库保留测试数据。
- 未实现 Service、Controller、页面、搜索、分页或删除功能。

测试结果：

- `.\mvnw.cmd test` 通过：3 个测试，0 失败、0 错误。
- `.\mvnw.cmd package` 通过，成功生成可执行 JAR。
- 持久化测试验证保存、自增 ID、枚举读取、评分校验、创建时间和更新时间。
- MySQL 实际创建 `collection_items` 表；测试结束后表中记录数为 0。
- 保留既有 Mockito/Byte Buddy 非阻塞警告；本轮新增代码没有编译警告。

后续任务：

- 提交并推送 M1；随后完善产品设计与断点恢复文档，再开始 M2 基础 CRUD。
