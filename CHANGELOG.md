# CHANGELOG

## 2026-12-10 · GitHub 建仓

- 仓库：`dujeongil-galaxy/android-daily-checkin-reminder`，SEO 关键词为 Android / daily check-in / reminder。
- 首推 `5d4cda2`：仅源码 30 个文件；`.gitignore` 排除 `*.apk`、`*.aab`、`app/build/`、`.gradle/`、`local.properties`。
- 未上传 APK，未发布 Package / Release；README 明确写明本仓库只保存源码。
- 下载区提交 `013d361`：README 新增百度 / 夸克 / 蓝奏云 / UC 四个网盘外链与提取码；APK 仍不进仓库。
- 友链互通提交 `110b984` 之后：本仓库 README 新增友链段（挂账号下其他 18 个项目）；同时其余 17 个仓库全域补上本仓库友链，多语字典/生成页同步后各仓全量校验全绿、CI 全绿才推送。

## 2026-12-10 · v1.1 修复小米应用列表为空

- 真机实测发现小米 / 红米在 `QUERY_ALL_PACKAGES` 之外还有独立的“获取应用列表”权限；未申请时 `getInstalledPackages` 只返回自身，列表为空。
- Manifest 增加 `com.android.permission.GET_INSTALLED_APPS`，启动时检测 MIUI / HyperOS 是否支持并动态申请；拒绝后提供跳转系统设置引导。
- 授权成功或用户从设置页返回时重新扫描应用列表，不再用旧空列表。
- `scripts/verify.mjs` 增加 4 项权限断言，共 32 项，全部通过。
- 真机验证：应用列表正常加载、勾选打卡应用、今日待办、完成勾选、点击跳转目标 App、测试通知均通过。

## 2026-12-10 · 初始版本

- 新建独立 Android 项目 `com.dujeo.dailycheckin`（原生 Java，无 AndroidX/无网络）。
- 首次启动授权读取本机已安装应用列表；授权状态持久化。
- 「打卡应用」页：扫描可启动应用，勾选每天要提醒的对象；勾选状态存本地。
- 「今日待办」页：只列已勾选应用，点项直接 `getLaunchIntentForPackage` 跳转打开；勾选完成状态。
- 完成记录按 `done_yyyy-MM-dd` 分键，跨天自动清空。
- 每日提醒：`AlarmManager` 定点唤醒 + 通知渠道，列出未完成应用；开机广播续订闹钟。
- 新增 `scripts/verify.mjs`（28 项断言）；故障注入（快速跳转改坏）判红、恢复判绿。
- 构建产物：`app/build/outputs/apk/debug/app-debug.apk`（34K）。
