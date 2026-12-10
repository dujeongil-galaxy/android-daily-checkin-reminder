package com.dujeo.dailycheckin;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 扫描本机可启动应用；供列表与通知按包名取名称。 */
final class AppStore {
    private final Context ctx;
    private final PackageManager pm;
    private final List<AppInfo> apps = new ArrayList<AppInfo>();
    private final Map<String, String> labels = new HashMap<String, String>();

    AppStore(Context c) {
        ctx = c;
        pm = c.getPackageManager();
        scan();
    }

    private void scan() {
        apps.clear();
        labels.clear();
        List<PackageInfo> installed;
        try {
            installed = pm.getInstalledPackages(0);
        } catch (Exception e) {
            installed = Collections.emptyList();
        }
        String self = ctx.getPackageName();
        for (PackageInfo pi : installed) {
            if (pi == null || pi.packageName == null) continue;
            if (self.equals(pi.packageName)) continue; // 不列自己
            ApplicationInfo ai = pi.applicationInfo;
            if (ai == null) continue;
            // 只保留能被用户直接打开的应用（有启动入口）
            if (pm.getLaunchIntentForPackage(pi.packageName) == null) continue;
            String label;
            try {
                Object l = ai.loadLabel(pm);
                label = l == null ? pi.packageName : l.toString();
            } catch (Exception e) {
                label = pi.packageName;
            }
            Drawable icon;
            try { icon = ai.loadIcon(pm); }
            catch (Exception e) { icon = null; }
            boolean system = (ai.flags & ApplicationInfo.FLAG_SYSTEM) != 0;
            apps.add(new AppInfo(label, pi.packageName, icon, system));
            labels.put(pi.packageName, label);
        }
        Collections.sort(apps, new Comparator<AppInfo>() {
            @Override public int compare(AppInfo a, AppInfo b) {
                return a.label.compareToIgnoreCase(b.label);
            }
        });
    }

    List<AppInfo> all() { return apps; }

    String labelOf(String pkg) {
        String l = labels.get(pkg);
        if (l != null) return l;
        // 通知进程里 map 可能是空的，按需查一次
        try {
            ApplicationInfo ai = pm.getApplicationInfo(pkg, 0);
            Object v = ai.loadLabel(pm);
            return v == null ? pkg : v.toString();
        } catch (Exception e) {
            return pkg;
        }
    }
}
