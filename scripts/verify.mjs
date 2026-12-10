// 每日打卡提醒 App 静态校验：覆盖授权 / 应用列表勾选 / 今日待办快速跳转 / 每日重置 / 每日提醒。
import fs from 'node:fs';
import path from 'node:path';

const root = process.argv[2] || path.resolve(import.meta.dirname, '..');
const read = (p) => fs.readFileSync(path.join(root, p), 'utf8');
const must = (cond, msg) => { if (!cond) { console.error('FAIL ' + msg); process.exitCode = 1; } else console.log('OK   ' + msg); };

const manifest = read('app/src/main/AndroidManifest.xml');
const main = read('app/src/main/java/com/dujeo/dailycheckin/MainActivity.java');
const store = read('app/src/main/java/com/dujeo/dailycheckin/AppStore.java');
const appAdapter = read('app/src/main/java/com/dujeo/dailycheckin/AppAdapter.java');
const todoAdapter = read('app/src/main/java/com/dujeo/dailycheckin/TodoAdapter.java');
const prefs = read('app/src/main/java/com/dujeo/dailycheckin/Prefs.java');
const reminder = read('app/src/main/java/com/dujeo/dailycheckin/ReminderReceiver.java');
const boot = read('app/src/main/java/com/dujeo/dailycheckin/BootReceiver.java');

console.log('--- 权限与组件 ---');
must(/QUERY_ALL_PACKAGES/.test(manifest), '声明读取已安装应用权限 QUERY_ALL_PACKAGES');
must(manifest.includes('com.android.permission.GET_INSTALLED_APPS'), '声明 MIUI/HyperOS 获取应用列表权限');
must(/POST_NOTIFICATIONS/.test(manifest), '声明通知权限 POST_NOTIFICATIONS');
must(/RECEIVE_BOOT_COMPLETED/.test(manifest), '声明开机自启权限 RECEIVE_BOOT_COMPLETED');
must(/android:name="\.MainActivity"/.test(manifest), '注册 MainActivity 为启动入口');
must(/ReminderReceiver/.test(manifest) && /BootReceiver/.test(manifest), '注册提醒与开机广播');

console.log('--- 授权 ---');
must(/showConsent\(\)/.test(main) && /setAuthorized\(true\)/.test(main), '首次启动弹授权对话框，允许后进入');
must(/prefs\.isAuthorized\(\)/.test(main), '未授权不加载数据');
must(main.includes('getPermissionInfo(PERM_GET_INSTALLED_APPS'), '检测 MIUI/HyperOS 是否支持动态申请应用列表权限');
must(main.includes('requestPermissions(new String[]{PERM_GET_INSTALLED_APPS}'), '向 MIUI/HyperOS 动态申请应用列表权限');
must(main.includes('req == REQ_APPS') && main.includes('enterApp();'), '应用列表权限回调后重新加载列表');

console.log('--- 读取本机应用列表 ---');
must(/getInstalledPackages\(0\)/.test(store), '扫描本机已安装应用');
must(/getLaunchIntentForPackage/.test(store), '只列可启动的应用');
must(/FLAG_SYSTEM/.test(store), '区分系统应用');
must(/if \(self\.equals\(pi\.packageName\)\) continue/.test(store), '排除应用自身');

console.log('--- 勾选打卡应用 ---');
must(/isSelected\(/.test(appAdapter) && /onToggle/.test(appAdapter), '打卡应用列表按勾选状态显示并可切换');
must(/setSelected\(/.test(prefs) && /getStringSet\(K_SELECTED/.test(prefs), '勾选状态本地持久化');

console.log('--- 今日待办 / 快速跳转 ---');
must(/buildTodoList/.test(main) && /getSelected\(\)/.test(main), '今日待办只显示已勾选应用');
must(/onLaunch/.test(todoAdapter) && /listener\.onLaunch\(pkg\)/.test(todoAdapter), '待办项可触发跳转回调');
must(/getLaunchIntentForPackage\(pkg\)/.test(main) && /startActivity\(i\)/.test(main), '点击待办项实际打开对应应用');
must(/onDone/.test(todoAdapter) && /setDone\(pkg, done\)/.test(main), '可勾选今日已完成');

console.log('--- 每日重置 ---');
must(/PREFIX_DONE = "done_"/.test(prefs), '完成记录按日期分键');
must(/static String today\(\)/.test(prefs) && /PREFIX_DONE \+ date/.test(prefs), '每天使用独立 key，跨天自动清空完成状态');

console.log('--- 每日提醒 ---');
must(/AlarmManager/.test(reminder) && /setAndAllowWhileIdle/.test(reminder), 'AlarmManager 定点唤醒闹钟');
must(/setRemindHour|getRemindHour/.test(prefs) && /getRemindMin/.test(reminder), '可设置提醒时间');
must(/NotificationChannel/.test(reminder) && /BigTextStyle/.test(reminder), '通知渠道 + 展开显示待办清单');
must(/!done\.contains\(pkg\)/.test(reminder), '通知只列未完成的应用');
must(/showConsent|enterApp/.test(main) && /schedule\(/.test(boot), '开机后重新登记提醒');

console.log('--- 资源 ---');
for (const f of ['app/src/main/res/layout/row_app.xml', 'app/src/main/res/layout/row_todo.xml',
    'app/src/main/res/drawable/ic_stat_check.png', 'app/src/main/res/mipmap-hdpi/ic_launcher.png']) {
    must(fs.existsSync(path.join(root, f)), '资源存在 ' + path.basename(f));
}

if (process.exitCode) console.error('\nVERIFY FAIL');
else console.log('\nVERIFY OK');
