# 书籍、影音和游戏收藏库项目计划

## 项目定位

本项目是面向个人使用的统一媒体收藏管理系统，用一个入口管理书籍、电影、剧集和游戏。第一版采用服务端渲染的单体 Web 应用，重点是可靠完成收藏条目的录入、维护、查询和基础统计，不追求多用户、分布式或复杂前端架构。

## 第一版范围

第一版包含：

- 统一管理书籍、电影、剧集和游戏。
- 新增、查看、编辑和删除收藏条目。
- 记录想要体验、已收藏、进行中、已完成、已搁置和已放弃等状态。
- 记录评分、平台、开始时间、完成时间和个人感想。
- 按标题、媒体类型和收藏状态搜索、筛选。
- 展示条目总数、分类数量和完成情况等基础统计。

第一版暂不包含：

- 用户注册、登录、权限或多用户数据隔离。
- 前后端分离、Vue、React、移动端客户端或公开 REST API。
- Redis、消息队列、微服务、容器化和云端部署设计。
- 封面文件上传、第三方元数据同步、社交、推荐或 AI 功能。

## 当前技术栈

- Java 21
- Spring Boot 4.1.0
- Spring MVC
- Spring Data JPA / Hibernate
- Thymeleaf
- MySQL 8.4
- Maven Wrapper（Maven 3.9.16）
- JUnit / Spring Boot Test
- Git 与 GitHub

## 架构原则

- 保持单体、分层、服务端渲染架构。
- 业务代码按领域模型、Repository、Service、Controller 和 Thymeleaf 模板组织。
- Controller 负责 Web 请求和页面模型，Service 承担业务规则，Repository 负责持久化。
- 第一阶段只使用 `CollectionItem` 聚合，避免为不同媒体类型过早拆分实体和表。
- 公共配置可以提交，敏感值必须来自环境变量。
- 优先通过自动化测试验证领域规则、持久化和 Web 行为。

## 核心领域模型

第一阶段使用 `CollectionItem` 作为统一核心实体。字段与建议 Java 类型如下；约束细节在 M1 实现时通过测试确认。

| 字段 | 建议类型 | 说明 |
| --- | --- | --- |
| `id` | `Long` | 数据库主键 |
| `title` | `String` | 必填展示标题 |
| `originalTitle` | `String` | 可选原始标题 |
| `mediaType` | `MediaType` | 媒体类型枚举 |
| `collectionStatus` | `CollectionStatus` | 收藏状态枚举 |
| `coverUrl` | `String` | 可选封面 URL |
| `description` | `String` | 可选简介，适合长文本 |
| `rating` | `BigDecimal` | 可选个人评分，范围 0.0～10.0，保留一位小数 |
| `platform` | `String` | 可选平台或载体 |
| `startDate` | `LocalDate` | 可选开始日期 |
| `finishDate` | `LocalDate` | 可选完成日期 |
| `notes` | `String` | 可选个人感想，适合长文本 |
| `createdAt` | `LocalDateTime` | 创建时间 |
| `updatedAt` | `LocalDateTime` | 最后更新时间 |

`MediaType` 枚举值：

- `BOOK`
- `MOVIE`
- `SERIES`
- `GAME`

`CollectionStatus` 枚举值：

- `WISHLIST`
- `OWNED`
- `IN_PROGRESS`
- `COMPLETED`
- `ON_HOLD`
- `DROPPED`

## 开发阶段

| 阶段 | 目标 | 可验证交付物 | 状态 |
| --- | --- | --- | --- |
| M0 | 项目基础与规范 | Spring Boot 基础工程、MySQL 安全配置、测试首页、协作规范与开发文档 | 已完成 |
| M1 | 核心领域与持久化 | 两个枚举、`CollectionItem`、Repository、数据库映射和持久化测试 | 已完成并通过验证 |
| M2 | 收藏列表与详情 | 列表页、详情页、基础查询和页面测试 | 未开始 |
| M3 | 新增与编辑 | 表单、校验、创建和更新流程及测试 | 未开始 |
| M4 | 删除与状态维护 | 删除确认、状态更新、日期与状态基础规则 | 未开始 |
| M5 | 搜索与筛选 | 按标题、媒体类型、收藏状态组合查询 | 未开始 |
| M6 | 基础统计 | 总数、分类数量、状态数量和完成情况 | 未开始 |
| M7 | 体验与质量完善 | 统一错误处理、空状态、样式、可访问性和测试补强 | 未开始 |
| M8 | 第一版验收 | 完整回归、文档整理、配置说明和发布前检查 | 未开始 |

## 当前状态与下一步

- 已完成首次仓库提交并推送 `main`。
- 已验证 Maven 测试、Spring Boot 启动、Thymeleaf 首页和 MySQL 连接。
- 已使用 `MYSQL_PASSWORD` 环境变量保护数据库密码。
- 已建立仓库协作规范、项目计划和开发日志。
- 已完成 M1 的第一个独立任务：`MediaType`、`CollectionStatus`、`CollectionItem`、Repository 和事务回滚的 JPA 持久化测试。
- `collection_items` 已由 Hibernate 创建；评分、字符串长度、必填列、枚举字符串和时间字段映射已经验证。
- M1 已通过测试、构建和数据库复核；下一步先完善产品设计与断点恢复文档，再进入 M2 基础 CRUD。
