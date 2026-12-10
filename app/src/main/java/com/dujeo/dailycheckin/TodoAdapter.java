package com.dujeo.dailycheckin;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

/** 「今日待办」列表：勾选完成；点未完成的项直接跳转打开应用。 */
final class TodoAdapter extends BaseAdapter {
    interface Listener {
        void onDone(String pkg, boolean done);
        void onLaunch(String pkg);
    }

    private final Context ctx;
    private final List<AppInfo> data;
    private final Prefs prefs;
    private final Listener listener;

    TodoAdapter(Context ctx, List<AppInfo> data, Prefs prefs, Listener listener) {
        this.ctx = ctx;
        this.data = data;
        this.prefs = prefs;
        this.listener = listener;
    }

    @Override public int getCount() { return data.size(); }
    @Override public Object getItem(int i) { return data.get(i); }
    @Override public long getItemId(int i) { return i; }

    @Override public View getView(final int i, View convertView, ViewGroup parent) {
        View v = convertView;
        ViewHolder h;
        if (v == null) {
            v = LayoutInflater.from(ctx).inflate(R.layout.row_todo, parent, false);
            h = new ViewHolder(v);
            v.setTag(h);
        } else {
            h = (ViewHolder) v.getTag();
        }
        final AppInfo app = data.get(i);
        final boolean done = prefs.isDone(app.pkg);
        h.icon.setImageDrawable(app.icon);
        h.icon.setAlpha(done ? 0.45f : 1f);
        h.name.setText(app.label);
        h.name.setTextColor(done ? Color.parseColor("#9AA4B5") : Color.parseColor("#172033"));
        h.pkg.setText(app.pkg);

        h.check.setOnCheckedChangeListener(null);
        h.check.setChecked(done);
        final String pkg = app.pkg;
        h.check.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(CompoundButton b, boolean on) {
                if (listener != null) listener.onDone(pkg, on);
            }
        });
        // 点整行（非复选框）：未完成的快速跳转打开
        v.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (listener != null) listener.onLaunch(pkg);
            }
        });
        return v;
    }

    private static final class ViewHolder {
        final ImageView icon;
        final TextView name;
        final TextView pkg;
        final CheckBox check;
        ViewHolder(View v) {
            icon = v.findViewById(R.id.todo_icon);
            name = v.findViewById(R.id.todo_name);
            pkg = v.findViewById(R.id.todo_pkg);
            check = v.findViewById(R.id.todo_check);
        }
    }
}
