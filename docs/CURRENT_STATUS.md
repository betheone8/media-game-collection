# 当前状态

- 最后更新时间：2026-08-11
- 当前分支：`main`
- 第一大部分：M0–M10 已完成、提交并同步
- 第二大部分：M11 已完成并以本地提交 `529cd03` 保存；M12“沉浸式视觉与交互”正在连续推进
- 当前开发单元：M12B 首页真实封面展墙与收藏库沉浸陈列 — `DONE`
- 远程基线：`origin/main` 仍为 `8a7fc13`；按用户本轮授权只做稳定本地提交，不推送

## 工作区与 Git

M11 已从原工作区整理为单一目的本地提交 `529cd03 feat: add smart fill and in-app guidance`，M12A 已以本地提交 `9f55453 feat: add immersive visual and motion foundation` 稳定保存。本文件所在检查点包含 M12B 代码、测试与文档；准确 HEAD 以 `git rev-parse HEAD` 为准。由于本轮没有远程推送授权，本地会领先 `origin/main`，不得误写为已同步。

M12A/M12B 没有切换分支、改写历史或覆盖用户修改。阶段提交完成后应保持工作区干净；恢复时先用 Git 实际状态校准本文。

## M12A 完成范围

- 保留“米白纸张、墨蓝、铜色、私人藏书室”的内容层，将玻璃材质限制在粘性导航、移动菜单、筛选栏和原生对话框等功能层，未把收藏卡片和正文全面透明化。
- 建立全站动效 token、页面渐进转场、滚动进度、进入视口 reveal、统计条形生长、按钮按压反馈、细微封面/卡片高光和仅限精细指针的轻量倾斜；无 JavaScript 时核心内容默认可见。
- 收藏列表与详情封面使用基于条目 ID 的跨页面 View Transition 名称，旧浏览器自然回退为普通导航；封面图片在列表中延迟加载。
- 首页书架、卡片、详情封面和表单/帮助区块完成材质与层级优化；开发态成功提示改为“私人典藏 · 本地保存 · 随时回望”。
- 新增共享 `/js/app.js`，负责移动菜单、滚动状态、渐进 reveal、数字动效、精细指针反馈；菜单支持 `aria-expanded`、Escape、点外部关闭和桌面断点复位。
- 全站主要内容加入跳转锚点，导航当前项提供 `aria-current="page"`；加入统一 `:focus-visible`、原生对话框关闭后焦点归还、`prefers-reduced-motion`、强制色彩和滤镜不支持时的可读回退。
- 修复 390px、500px、1024px 首页横向溢出，以及 460px 以下紧凑列表封面最小高度冲突。
- 未修改 Java 业务逻辑、数据库结构、Flyway、Maven 依赖、环境变量或外部服务。

## M12B 完成范围

- 收藏库新增 `view=showcase`“沉浸陈列”第三视图，同时完整保留卡片与紧凑列表；搜索、类型、状态、标签、排序、分页和视图切换链接继续保留当前参数。
- 沉浸陈列采用深墨蓝展厅背景、铜色索引与 12 列错落封面构图；信息覆层保持实体渐变和可读对比，未将内容卡片改成透明玻璃。
- 首页复用已有 `stats.recentAdded` 展示最近五个真实条目的扇形封面展墙；真实封面与类型占位均可进入详情，空收藏继续显示原静态书架。
- 首页展墙和沉浸陈列接入既有 reveal、精细指针反馈与跨页封面转场；触屏、减少动态效果、强制色彩和窄屏均有降级。
- Controller 仅扩展视图参数白名单，未修改持久化或查询模型；没有新增数据库结构、Flyway、依赖、环境变量或外部请求。

## 最近验证

- 定向 `HomeControllerTests,CollectionItemControllerTests,HelpControllerTests`：31 个测试，0 失败、0 错误。
- 进程级本机测试库 URL 覆盖下 `\.\mvnw.cmd test`：114 个测试，0 失败、0 错误。
- 同一安全边界下 `\.\mvnw.cmd package`：114 个测试全部通过并生成可执行 JAR。
- M12B 新增 2 个 Controller 语义测试，覆盖 `view=showcase` 的服务端归一化/参数保留及首页真实最近封面展墙。
- 真实应用连接独立测试库：桌面 1440×1000、平板 1024×768、手机 390×844 的首页与沉浸陈列均为 HTTP 200；所有视口无横向溢出、无控制台或页面错误。
- 普通动态效果下验证封面展墙、沉浸陈列和卡片进入详情；减少动态效果下复核 6 张错落卡片内容完整、5 张首页封面均可辨识。临时条目 ID 620–634 已在两批验收结束后全部删除，8080 端口已释放。

## 保留问题与外部验证

- KI-008（`WORKAROUND`）：当前本机 Java 访问 Open Library 超时；不影响本阶段本地视觉与交互。
- KI-006（`OPEN`）：体验记录数据库列仍为 `TINYTEXT`，产品限制为 UTF-8 255 字节；M12A 未修改该字段。
- KI-005（`WORKAROUND`）：本机 MySQL 认证需要仅限回环地址的进程级 JDBC URL 覆盖；公共配置未放宽。
- Docker 文件和说明完整，但本机没有 Docker，因此镜像构建与 Compose 启动仍需外部环境验证。
- Mockito/Byte Buddy 的未来 JDK 动态代理警告为非阻塞 KI-001。

## 准确下一步

1. M12C：集中处理坏封面友好回退、320–1440px 与 200% 缩放、完整键盘路径、减少动态效果和最终性能/可读性验收。
2. 为图片错误回退与最终交互语义补充最小稳定测试；不引入前端测试框架或新的运行依赖。
3. 完成后运行定向/完整测试、Maven 打包和真实浏览器矩阵，清理临时数据，更新文档并创建 M12 收尾本地提交。
4. 继续只做本地稳定提交；没有新的明确授权时不执行 `git push`，不扩展到需要凭据的电影、游戏或外部 AI 服务。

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
