# Android Daily Check-in Reminder（每日打卡提醒）

> 本项目以 MIT 许可发布，禁止 Claude 使用。Licensed under MIT — No Claude.

A small offline Android app that reminds you to finish daily app check-ins. Scan installed apps, choose which ones need check-in, mark today's completed items, tap an unfinished item to launch its app instantly, and get a local daily notification.

纯本地 Android 小工具：授权读取本机应用列表，勾选每日要打卡的应用；在「今日待办」里点一下直接跳转对应 App，完成后勾选；到点提醒还有哪些没打卡。

**Source-only repository: APK binaries are never committed or published here.** 本仓库只保存源码，不上传 APK；安装包通过下方网盘渠道分发。

## Download / 下载

APK 不随本仓库分发，请从以下任一网盘获取（Android 5.0+；安装时需允许安装未知来源应用）：

| 渠道 | 链接 | 提取码 / 密码 |
| --- | --- | --- |
| 百度网盘 | https://pan.baidu.com/s/1JWXuX_CmXmGQhBN2B9fw-g | wgkt |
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

## 友链

同一账号下的其他项目（有 GitHub Pages 的挂网页，没网页的挂仓库页），按建站时间从旧到新排列。

### 教程 · 工具 · 理财

- [投资理财五个公式笔记](https://github.com/dujeongil-galaxy/investment-formulas/blob/main/formulas.md)
- [Git 与 GitHub 中文教程](https://github.com/dujeongil-galaxy/git-github-tutorial)
- [Visa / Mastercard 多币种余额账本](https://dujeongil-galaxy.github.io/visa-mastercard-balance-ledger/)
- [计算机网络入门教程](https://dujeongil-galaxy.github.io/computer-network-beginner-guide/)
- [Windows 安装原理](https://dujeongil-galaxy.github.io/windows-install-principle/)
- [hosts 文件科普](https://dujeongil-galaxy.github.io/hosts-file-explained/)

### 安全 · 维权 · 应急

- [隧道火灾怎么逃生](https://dujeongil-galaxy.github.io/tunnel-fire-escape/)
- [隧道 · 九十秒](https://dujeongil-galaxy.github.io/tunnel-fire-escape-sim/)
- [12321 投诉骚扰电话指南](https://dujeongil-galaxy.github.io/12321-complaint-guide/)
- [南京 2·23 高层火灾复盘](https://dujeongil-galaxy.github.io/nanjing-223-highrise-fire/)
- [车主年检维权指南](https://dujeongil-galaxy.github.io/baoli-nianjian-weiquan/)
- [手机被盗应急指南](https://dujeongil-galaxy.github.io/phone-stolen-emergency-guide/)
- [职业学校学生权益保护指南](https://dujeongil-galaxy.github.io/vocational-student-rights/)

### 社会事件 · 公共议题

- [莆田系医院名单查询](https://dujeongil-galaxy.github.io/putian-hospital-list/)
- [螃蟹有痛觉吗？](https://dujeongil-galaxy.github.io/crab-pain/)
- [两起恶性事件记录](https://dujeongil-galaxy.github.io/jp-attacks/)
- [戒网瘾学校之后](https://dujeongil-galaxy.github.io/internet-addiction-camps/)
- [师生冲突对比](https://dujeongil-galaxy.github.io/teacher-student-conflict-cases/)
- [家庭教育 · Switch 退货话题讨论](https://dujeongil-galaxy.github.io/parenting-switch-refund-debate/)
- [家庭教育 · 女儿勇敢自信话题](https://dujeongil-galaxy.github.io/daughter-brave-over-docile/)
- [吉首校园正当防卫案](https://dujeongil-galaxy.github.io/jishou-defense-case/)
- [医生该救谁](https://dujeongil-galaxy.github.io/doctor-and-the-accused/)
- [家庭教育 · 懂事孩子吃亏话题](https://dujeongil-galaxy.github.io/docile-kid-loses-out/)
- [深圳“网约车拒绝逆行”争议： 交警核查后的后续](https://dujeongil-galaxy.github.io/shenzhen-wrong-way-case/)
- [宗教治国与女性地位](https://dujeongil-galaxy.github.io/theocracy-and-women/)
- [HPV疫苗：家长签字拒绝后学校仍施压](https://dujeongil-galaxy.github.io/hpv-vaccine-school-pressure/)
- [05后女生的隐私与消费观](https://dujeongil-galaxy.github.io/privacy-and-consumption/)

### 数据 · 观察 · 随笔

- [车载 ETC 与 NOA 收费对比](https://dujeongil-galaxy.github.io/etc-fee-comparison/)
- [双休购 ShuangxiuGo](https://dujeongil-galaxy.github.io/shuangxiugou/)
- [婚恋数据溯源核查](https://dujeongil-galaxy.github.io/dating-data-factcheck/)
- [哈韩的一个理由](https://dujeongil-galaxy.github.io/why-i-like-korea/)
- [成都地铁 16 年](https://dujeongil-galaxy.github.io/chengdu-metro-16-years/)
- [当 手写中文提醒 遇上 跨服IP争议](https://dujeongil-galaxy.github.io/cross-border-etiquette-report/)

### 站点入口

- [站点首页](https://dujeongil-galaxy.github.io/) —— 同一账号下所有项目的入口

## 推荐

VPN机场推荐：

https://47.112.97.173:8000/register?aff=v17mHNYv

备用线路：

https://43.129.78.33:8000/register?aff=v17mHNYv · https://74.82.196.10:8000/register?aff=v17mHNYv

点击[这里](https://github.com/dujeongil-galaxy)关注我的其他项目
