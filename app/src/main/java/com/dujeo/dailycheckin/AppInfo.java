package com.dujeo.dailycheckin;

import android.graphics.drawable.Drawable;

/** 一个可启动的本机应用。 */
final class AppInfo {
    final String label;
    final String pkg;
    final Drawable icon;
    final boolean system;

    AppInfo(String label, String pkg, Drawable icon, boolean system) {
        this.label = label;
        this.pkg = pkg;
        this.icon = icon;
        this.system = system;
    }
}
