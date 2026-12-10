package com.dujeo.dailycheckin;

import android.Manifest;
import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.PermissionInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Set;

/** 主界面：授权 → 勾选打卡应用 → 今日待办（勾选完成 / 点击跳转）→ 每日提醒设置。 */
public final class MainActivity extends android.app.Activity {
    private static final int REQ_NOTIF = 7;
    private static final int REQ_APPS = 8;
    private static final String PERM_GET_INSTALLED_APPS = "com.android.permission.GET_INSTALLED_APPS";

    private Prefs prefs;
    private AppStore store;
    private List<AppInfo> allApps;
    private AppAdapter appAdapter;
    private TodoAdapter todoAdapter;
    private ListView list;
    private TextView tabApps, tabTodo, summary, hint;
    private boolean todoMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = new Prefs(this);
        buildUi();

        if (!prefs.isAuthorized()) {
            showConsent();
        } else {
            ensureAppListPermission();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 从系统设置页授权返回后，重新扫描一次应用列表
        if (prefs != null && prefs.isAuthorized() && hasAppListPermission()) enterApp();
    }

    // ---------- UI ----------
    private void buildUi() {
        int pad = dp(16);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFF4F6FB);

        TextView title = new TextView(this);
        title.setText("每日打卡提醒");
        title.setTextSize(22);
        title.setTextColor(0xFF172033);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(22), 0, dp(4));
        root.addView(title);

        summary = new TextView(this);
        summary.setTextSize(13);
        summary.setTextColor(0xFF6B7689);
        summary.setGravity(Gravity.CENTER);
        summary.setPadding(0, 0, 0, dp(12));
        root.addView(summary);

        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setPadding(pad, 0, pad, dp(10));
        tabApps = tabButton("打卡应用");
        tabTodo = tabButton("今日待办");
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        tabApps.setLayoutParams(lp);
        tabTodo.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        tabApps.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { switchMode(false); }
        });
        tabTodo.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { switchMode(true); }
        });
        tabs.addView(tabApps);
        tabs.addView(tabTodo);
        root.addView(tabs);

        hint = new TextView(this);
        hint.setTextSize(12);
        hint.setTextColor(0xFF8A94A6);
        hint.setPadding(pad, 0, pad, dp(8));
        root.addView(hint);

        list = new ListView(this);
        list.setDividerHeight(1);
        list.setCacheColorHint(0);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        list.setLayoutParams(llp);
        root.addView(list);

        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        bottom.setPadding(pad, dp(10), pad, dp(18));
        Button remindBtn = new Button(this);
        remindBtn.setText("提醒设置");
        Button testBtn = new Button(this);
        testBtn.setText("测试通知");
        Button aboutBtn = new Button(this);
        aboutBtn.setText("说明");
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        remindBtn.setLayoutParams(blp);
        testBtn.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        aboutBtn.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        remindBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openRemindSettings(); }
        });
        testBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (!prefs.isAuthorized()) { toast("请先授权读取应用列表"); return; }
                requestNotifIfNeeded();
                ReminderReceiver.test(MainActivity.this);
                toast("已发送一条测试通知");
            }
        });
        aboutBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showAbout(); }
        });
        bottom.addView(remindBtn);
        bottom.addView(testBtn);
        bottom.addView(aboutBtn);
        root.addView(bottom);

        setContentView(root);
    }

    private TextView tabButton(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(15);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, dp(12), 0, dp(12));
        t.setBackgroundResource(android.R.drawable.btn_default);
        return t;
    }

    private void switchMode(boolean todo) {
        todoMode = todo;
        refresh();
    }

    // ---------- 数据与刷新 ----------
    private void enterApp() {
        // MIUI/HyperOS 未授予“获取应用列表”时只返回自身，先不加载空列表
        if (!prefs.isAuthorized() || !hasAppListPermission()) return;
        store = new AppStore(this);
        allApps = store.all();
        appAdapter = new AppAdapter(this, allApps, prefs, new AppAdapter.Listener() {
            @Override public void onToggle(String pkg, boolean on) {
                ReminderReceiver.schedule(MainActivity.this);
                refreshSummary();
            }
        });
        todoAdapter = new TodoAdapter(this, buildTodoList(), prefs, new TodoAdapter.Listener() {
            @Override public void onDone(String pkg, boolean done) {
                prefs.setDone(pkg, done);
                refresh();
            }
            @Override public void onLaunch(String pkg) {
                launch(pkg);
            }
        });
        refresh();
        requestNotifIfNeeded();
        ReminderReceiver.schedule(this);
    }

    private List<AppInfo> buildTodoList() {
        List<AppInfo> out = new ArrayList<AppInfo>();
        Set<String> selected = prefs.getSelected();
        if (allApps == null) return out;
        for (AppInfo a : allApps) {
            if (selected.contains(a.pkg)) out.add(a);
        }
        return out;
    }

    private void refresh() {
        if (appAdapter == null || todoAdapter == null) return;
        if (todoMode) {
            todoAdapter = new TodoAdapter(this, buildTodoList(), prefs, todoAdapterListener());
            list.setAdapter(todoAdapter);
            tabTodo.setBackgroundColor(0xFF1C4ED8);
            tabTodo.setTextColor(0xFFFFFFFF);
            tabApps.setBackgroundColor(0xFFE3E8F2);
            tabApps.setTextColor(0xFF172033);
            hint.setText("点名称/图标可直接打开应用 · 勾选左侧方框代表今天已打卡");
        } else {
            list.setAdapter(appAdapter);
            tabApps.setBackgroundColor(0xFF1C4ED8);
            tabApps.setTextColor(0xFFFFFFFF);
            tabTodo.setBackgroundColor(0xFFE3E8F2);
            tabTodo.setTextColor(0xFF172033);
            hint.setText("勾选需要每天提醒打卡的应用；点整行也可勾选");
        }
        refreshSummary();
    }

    private TodoAdapter.Listener todoAdapterListener() {
        return new TodoAdapter.Listener() {
            @Override public void onDone(String pkg, boolean done) {
                prefs.setDone(pkg, done);
                refresh();
            }
            @Override public void onLaunch(String pkg) {
                launch(pkg);
            }
        };
    }

    private void refreshSummary() {
        if (prefs == null) return;
        int total = prefs.getSelected().size();
        int done = 0;
        Set<String> d = prefs.getDone();
        for (String p : prefs.getSelected()) if (d.contains(p)) done++;
        summary.setText("打卡 " + total + " 个应用 · 今日已完成 " + done + " / " + total
                + " · " + Prefs.today());
    }

    private void launch(String pkg) {
        try {
            Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
            if (i == null) { toast("无法打开：" + pkg); return; }
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } catch (Exception e) {
            toast("打开失败：" + e.getMessage());
        }
    }

    // ---------- 授权 ----------
    private void showAbout() {
        new android.app.AlertDialog.Builder(this)
                .setTitle("关于「每日打卡提醒」")
                .setMessage("1. 首次使用需授权读取本机已安装应用列表；小米 / 红米还需在系统弹窗中允许“获取应用列表”。列表不会上传，仅保存在你手机本地。\n\n"
                        + "2. 在「打卡应用」里勾选每天要签到/打卡的应用。\n\n"
                        + "3. 在「今日待办」里点应用可直接跳转打开，完成后勾选方框；每天 0 点自动清空完成状态。\n\n"
                        + "4. 可在「提醒设置」里设定每日提醒时间，到点通知你哪些还没打卡。\n\n"
                        + "说明：本应用不会替你自动打卡，也不读取任何账号数据，只做本地清单和提醒。")
                .setPositiveButton("知道了", null)
                .show();
    }

    private void showConsent() {
        new android.app.AlertDialog.Builder(this)
                .setTitle("需要授权")
                .setMessage("为了让你勾选每天要打卡的应用，需要读取本机已安装应用的名称与图标。\n\n"
                        + "这些信息只保存在你的手机本地，不会上传或发送给任何人。是否允许？")
                .setPositiveButton("允许", new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface d, int w) {
                        prefs.setAuthorized(true);
                        ensureAppListPermission();
                    }
                })
                .setNegativeButton("暂不使用", new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface d, int w) {
                        finish();
                    }
                })
                .setCancelable(false)
                .show();
    }

    // ---------- MIUI / HyperOS 获取应用列表权限 ----------
    private void ensureAppListPermission() {
        if (!prefs.isAuthorized()) return;
        if (hasAppListPermission()) {
            enterApp();
            return;
        }
        requestPermissions(new String[]{PERM_GET_INSTALLED_APPS}, REQ_APPS);
    }

    private boolean hasAppListPermission() {
        if (!miuiSupportsGetInstalledApps()) return true;
        return checkSelfPermission(PERM_GET_INSTALLED_APPS) == PackageManager.PERMISSION_GRANTED;
    }

    private boolean miuiSupportsGetInstalledApps() {
        try {
            PermissionInfo info = getPackageManager().getPermissionInfo(PERM_GET_INSTALLED_APPS, 0);
            return info != null && "com.lbe.security.miui".equals(info.packageName);
        } catch (Exception e) {
            return false;
        }
    }

    private void showAppListPermissionGuide() {
        new AlertDialog.Builder(this)
                .setTitle("需要开启应用列表权限")
                .setMessage("小米 / 红米系统在 QUERY_ALL_PACKAGES 之外，还需要单独授权“获取应用列表”。请到系统设置里开启后返回。")
                .setPositiveButton("去设置", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        try {
                            Intent i = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                            i.setData(Uri.parse("package:" + getPackageName()));
                            startActivity(i);
                        } catch (Exception e) {
                            toast("无法打开设置页面");
                        }
                    }
                })
                .setNegativeButton("稍后", null)
                .show();
    }

    // ---------- 提醒设置 ----------
    private void openRemindSettings() {
        if (!prefs.isAuthorized()) { toast("请先授权读取应用列表"); return; }
        final android.widget.Switch sw = new android.widget.Switch(this);
        sw.setChecked(prefs.isRemindOn());
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(16), dp(20), 0);
        box.addView(sw);
        TextView t = new TextView(this);
        t.setText("开启后每天到点通知你哪些应用还没打卡");
        t.setTextColor(0xFF8A94A6);
        box.addView(t);

        new android.app.AlertDialog.Builder(this)
                .setTitle("提醒设置")
                .setView(box)
                .setPositiveButton("设定时间", new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface d, int w) {
                        prefs.setRemindOn(sw.isChecked());
                        pickTime();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void pickTime() {
        int h = prefs.getRemindHour();
        int m = prefs.getRemindMin();
        new TimePickerDialog(this, new TimePickerDialog.OnTimeSetListener() {
            @Override public void onTimeSet(android.widget.TimePicker tp, int hour, int minute) {
                prefs.setRemindTime(hour, minute);
                prefs.setRemindOn(true);
                requestNotifIfNeeded();
                ReminderReceiver.schedule(MainActivity.this);
                toast("已设为每天 " + String.format("%02d:%02d", hour, minute) + " 提醒");
            }
        }, h, m, true).show();
    }

    private void requestNotifIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_NOTIF);
            }
        }
    }

    @Override public void onRequestPermissionsResult(int req, String[] perms, int[] grant) {
        super.onRequestPermissionsResult(req, perms, grant);
        if (req == REQ_APPS) {
            if (grant.length > 0 && grant[0] == PackageManager.PERMISSION_GRANTED) {
                enterApp();
            } else {
                toast("未获得应用列表权限，列表可能为空");
                showAppListPermissionGuide();
            }
            return;
        }
        if (req == REQ_NOTIF && (grant.length == 0 || grant[0] != PackageManager.PERMISSION_GRANTED)) {
            toast("未获得通知权限，提醒可能不显示");
        }
    }

    // ---------- 工具 ----------
    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
    private int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    @Override public void onBackPressed() {
        if (todoMode) { switchMode(false); return; }
        super.onBackPressed();
    }
}
