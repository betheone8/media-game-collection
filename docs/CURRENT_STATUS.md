# 当前状态

- 最后更新时间：2026-08-11
- 当前分支：`main`
- 第一大部分：M0–M10 已完成、提交并同步
- 第二大部分：M11–M12 已完成、验证并同步；M12 由 M12A、M12B、M12C 三个稳定单元组成
- 当前开发单元：M12C 响应式、无障碍与运行韧性收尾 — `DONE`
- 任务状态：已按用户要求暂停，等待后续指令

## 工作区与 Git

M11、M12A、M12B 分别由 `529cd03 feat: add smart fill and in-app guidance`、`9f55453 feat: add immersive visual and motion foundation`、`ef963bc feat: add immersive collection showcase` 保存；本文件所在的最新提交是 M12C 收尾检查点。阶段结束时使用普通 `git push origin main` 同步，不改写历史；准确 HEAD 与远程状态必须以 `git rev-parse HEAD`、`git rev-parse origin/main` 和 `git status --short --branch` 复核。

M12 没有切换分支、覆盖用户修改或提交 `target/`、日志、截图及本机专属配置。交付后工作区应保持干净，`main` 与 `origin/main` 应指向同一提交。

## M12 完成范围

- M12A：建立“私人藏书室内容层 + 暖色展柜玻璃功能层”的视觉边界，加入共享渐进增强脚本、移动菜单、滚动/reveal/数字/按钮/卡片反馈、跨页封面转场，以及键盘、触屏、无 JavaScript、减少动态效果、强制色彩和无滤镜降级。
- M12B：收藏库增加 `view=showcase` 沉浸陈列，完整保留卡片/紧凑列表、组合查询与分页参数；首页复用 `stats.recentAdded` 展示最多五个真实最近封面，空库继续使用静态书架。
- M12C：所有真实封面入口预置可访问类型占位；远程图片加载或解码失败时由浏览器切换回退，不在服务端探测用户 URL，避免请求延迟和 SSRF 面。
- 新增/编辑表单提供步骤语义、必填完成反馈、可访问的原生自动填写对话框、44px 级操作目标和始终可达的底部保存操作；无 JavaScript 时提供普通自动填写 POST 表单、可见类型面板及移动端添加入口。
- 修复紧凑列表在 940/720px 错变多列、320px 长文本/筛选布局、键盘聚焦展墙层级、强制色彩焦点、减少动态效果仍发生空间位移等问题；三种收藏视图在窄屏和 200% 缩放等效视口保持可用。
- 未修改 Java 业务规则、数据库结构、Flyway、Maven 依赖、环境变量或外部服务；开发库未用于 M12C 验收。

## 最近验证

- JavaScript 语法检查与 `git diff --check` 通过。
- 定向 `HomeControllerTests,CollectionItemControllerTests,MetadataControllerTests,HelpControllerTests`：38 个测试，0 失败、0 错误。
- 按 KI-005 的本机回环测试库进程级 URL 执行 `.\mvnw.cmd test`：114 个测试，0 失败、0 错误；Flyway V1–V3 校验正常。
- 使用相同安全边界执行 `.\mvnw.cmd package`：114 个测试全部通过并生成可执行 JAR。
- Edge/Chromium 真实应用矩阵覆盖 1440×1000、1024×768、720×900（200% 缩放等效）、390×844、320×640；首页、三种收藏视图、详情、新增表单与帮助页均无横向溢出、控制台错误或页面错误。
- 坏封面运行时回退、移动菜单与对话框 Enter/Escape/焦点归还、表单步骤、无 JavaScript 降级、减少动态效果、强制色彩焦点及固定保存操作均通过浏览器复核。
- M12C 临时条目 ID 685–690 已删除并以详情 404 复核；验收应用进程已停止，8080 端口已释放。

## 保留问题与外部验证

- KI-008（`WORKAROUND`）：当前本机 Java 访问 Open Library 超时；不影响本地收藏与 M12。
- KI-006（`OPEN`）：体验记录数据库列仍为 `TINYTEXT`，产品限制为 UTF-8 255 字节；M12 未修改该字段。
- KI-005（`WORKAROUND`）：本机 MySQL 认证需要仅限回环地址的进程级 JDBC URL 覆盖；公共配置未放宽。
- Docker 文件和说明完整，但本机没有 Docker，因此镜像构建与 Compose 启动仍需外部环境验证。
- Mockito/Byte Buddy 的未来 JDK 动态代理警告为非阻塞 KI-001。

## 准确下一步

不自动开始新里程碑，不继续实现计划候选，也不接入需要凭据的电影、游戏或外部 AI 服务。任务保持暂停；收到用户新指令后，先执行下列只读复核并以实际 Git 状态校准文档，再确定新的单一开发单元。

## 恢复与复核命令

```powershell
git status --short --branch
git log -8 --oneline --decorate
git rev-parse HEAD
git rev-parse origin/main
Get-Content -Raw -Encoding UTF8 docs/CURRENT_STATUS.md
$env:SPRING_DATASOURCE_URL='jdbc:mysql://127.0.0.1:3306/media_game_collection_test?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai&characterEncoding=utf8'
.\mvnw.cmd test
.\mvnw.cmd package
```

上述 URL 只能用于已确认目标为本机 `127.0.0.1` 的测试库，不得写入公共配置或用于远程数据库；不得输出 `MYSQL_PASSWORD` 的值。
