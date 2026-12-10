package com.dujeo.dailycheckin;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

/** 「打卡应用」列表：勾选哪些应用需要每天提醒。 */
final class AppAdapter extends BaseAdapter {
    interface Listener { void onToggle(String pkg, boolean on); }

    private final Context ctx;
    private final List<AppInfo> data;
    private final Prefs prefs;
    private final Listener listener;

    AppAdapter(Context ctx, List<AppInfo> data, Prefs prefs, Listener listener) {
        this.ctx = ctx;
        this.data = data;
        this.prefs = prefs;
        this.listener = listener;
    }

    @Override public int getCount() { return data.size(); }
    @Override public Object getItem(int i) { return data.get(i); }
    @Override public long getItemId(int i) { return i; }

    @Override public View getView(int i, View convertView, ViewGroup parent) {
        View v = convertView;
        ViewHolder h;
        if (v == null) {
            v = LayoutInflater.from(ctx).inflate(R.layout.row_app, parent, false);
            h = new ViewHolder(v);
            v.setTag(h);
        } else {
            h = (ViewHolder) v.getTag();
        }
        final AppInfo app = data.get(i);
        h.icon.setImageDrawable(app.icon);
        h.name.setText(app.label);
        h.pkg.setText(app.pkg);
        h.badge.setVisibility(app.system ? View.VISIBLE : View.GONE);

        h.check.setOnCheckedChangeListener(null);
        h.check.setChecked(prefs.isSelected(app.pkg));
        final String pkg = app.pkg;
        h.check.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(CompoundButton b, boolean on) {
                if (listener != null) listener.onToggle(pkg, on);
            }
        });
        // 点整行也能切换勾选
        v.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                boolean now = !prefs.isSelected(pkg);
                prefs.setSelected(pkg, now);
                h.check.setChecked(now);
                if (listener != null) listener.onToggle(pkg, now);
            }
        });
        return v;
    }

    private static final class ViewHolder {
        final ImageView icon;
        final TextView name;
        final TextView pkg;
        final TextView badge;
        final CheckBox check;
        ViewHolder(View v) {
            icon = v.findViewById(R.id.app_icon);
            name = v.findViewById(R.id.app_name);
            pkg = v.findViewById(R.id.app_pkg);
            badge = v.findViewById(R.id.app_badge);
            check = v.findViewById(R.id.app_check);
        }
    }
}
