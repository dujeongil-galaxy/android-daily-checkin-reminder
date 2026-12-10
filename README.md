# Android Daily Check-in Reminder（每日打卡提醒）

A small offline Android app that reminds you to finish daily app check-ins. Scan installed apps, choose which ones need check-in, mark today's completed items, tap an unfinished item to launch its app instantly, and get a local daily notification.

纯本地 Android 小工具：授权读取本机应用列表，勾选每日要打卡的应用；在「今日待办」里点一下直接跳转对应 App，完成后勾选；到点提醒还有哪些没打卡。

**Source-only repository: APK binaries are never committed or published here.** 本仓库只保存源码，不上传 APK；安装包通过下方网盘渠道分发。

## Download / 下载

APK 不随本仓库分发，请从以下任一网盘获取（Android 5.0+；安装时需允许安装未知来源应用）：

| 渠道 | 链接 | 提取码 / 密码 |
| --- | --- | --- |
| 百度网盘 | https://pan.baidu.com/s/1JWXuX_CmXmGQhBN2B9fw-g?pwd=wgkt | wgkt |
| 夸克网盘 | https://pan.quark.cn/s/c2dd1b84279f | Uv1d |
| 蓝奏云 | https://wwaph.lanzouu.com/iVa0z4j8xjkj | 1234 |
| UC 网盘 | https://drive.uc.cn/s/62bebb04cb494 | nRsS |

## Features

- **App list authorization**：首次打开弹授权说明；MIUI / HyperOS 13+ 会再申请系统「获取应用列表」权限。
- **Daily check-in list**：勾选需要每天提醒的已安装应用，状态保存在本机。
- **Today's todo + quick launch**：已勾选应用出现在今日待办；点名称/图标直接打开对应 App。
- **Daily reset**：完成记录按 `done_yyyy-MM-dd` 分键，跨天自动清空。
- **Local reminder**：`AlarmManager` 定点提醒，通知列出未完成应用；开机后自动续订。
- **Test notification / About**：可立即发测试通知，或查看简短说明。

## Privacy

- 无网络权限、无账号、无第三方 SDK。
- 应用列表、勾选和完成记录只存本机 `SharedPreferences`。
- 本应用不会替你自动打卡，也不读取任何账号数据。

## Build

```
gradle assembleDebug
```

Debug APK 生成在 `app/build/outputs/apk/debug/app-debug.apk`，不会进入 Git 仓库。

Requirements: JDK 17+, Gradle 8.9, Android SDK 35. Tested on Android 10+; MIUI / HyperOS has been verified.

## Verify

```
node scripts/verify.mjs
```

32 static assertions cover permissions, app list, check-in selection, quick launch, daily reset and reminders.

## Permissions

- `QUERY_ALL_PACKAGES` + `com.android.permission.GET_INSTALLED_APPS`：读取应用列表；后者是 MIUI / HyperOS 13+ 的额外系统权限，首次动态申请。
- `POST_NOTIFICATIONS`：Android 13+ 每日提醒通知。
- `RECEIVE_BOOT_COMPLETED`：开机后恢复提醒闹钟。
- `VIBRATE`：通知震动。

## Keywords

android daily check-in reminder, daily checkin app, 每日打卡提醒, 每日签到提醒, app check-in tracker, offline reminder
