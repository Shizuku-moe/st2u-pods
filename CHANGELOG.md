# 更新日志

## v1.0 — 首个版本

基于 [PuddingPods](https://github.com/lingbai-rong/PuddingPods) 3.47 改造，从「水月雨 PUDDING 适配」
改为「太空漫游 2 Ultra 专用」。

### 适配

- 协议层重定向到太空漫游 2 Ultra：降噪命令字 `00 1D 10 xx`、档位枚举 `1/2/4`
- 电量只处理左右耳（该型号无充电盒）
- 增益三档保留（方向与 PUDDING 一致）
- 移除指示灯功能（该型号无回应）

### 功能

- 降噪三档，切换顺序与机身按键一致：通透 → 降噪 → 关闭 → 通透
- 新增 900ms 回声抑制，修复「通知栏切换降噪只在两档间跳」
- 输出增益改为三档分段按钮

### 界面

- 详情页只显示左右耳电量，移除「耳机盒」列与指示灯开关
- 暗色模式使用官方黑底产品图（右侧产品区裁切 + 圆角卡）
- 浅色模式使用透明产品图
- 默认语言改为简体中文
- 关于页精简为四行：版本、原作者（附酷安 / GitHub 链接）、修改者、来源

### 品牌与工程

- 包名 `st2upods.app`，应用名 `st2upods`，版本 1.0
- 同步 ContentProvider authority、广播 action、RemotePreferences 键、通知渠道、日志 TAG
- 删除 PUDDING 档案与仅其使用的代码路径
- 修复 provider authority 与代码常量不一致导致自定义耳机图失效的问题
- 修复关于页链接点击无反应（非 Activity Context 需要 `FLAG_ACTIVITY_NEW_TASK`）

### 已知问题

- 融合设备中心卡片的「充电盒」列无法通过数据去除，恒显示 `-`（ROM 模板固定）
- 官方 MOONDROP App 与本模块不能同时运行，会抢占 SPP 通道

### 修复：HyperOS 3 超级岛不显示

- 通知改用 Process.myUserHandle() 发布（原为 UserHandle.ALL）。OS3 下 UserHandle.ALL
  会让 SystemUI 无法解析通知归属（ppUid=-1），岛数据被判定为无效并丢弃。
- isShrinkResources 关闭。资源压缩删除了 hook 按资源 ID 访问的字符串，
  导致 createPodsNotification 抛 Resources\，岛构建中断。

## 代码审计与清理（2026-12-03）

- 删除 50 条无引用字符串、4 个无引用图标（字符串 127 → 77，图片 40 → 36）
- 删除常量文件 OppoPodsPrefsKey.kt、PodImageLoader 中两个未使用的岛图片函数
- 新增 docs/ISLAND.md：HyperOS 3 超级岛/通知卡片的实现笔记与踩坑记录
- 关于页：新增仓库入口，原作者与修改者统一为「名字 + 酷安 + GitHub」样式
- 修复原作者 GitHub 链接（此前被改名脚本误改为不存在的地址）
