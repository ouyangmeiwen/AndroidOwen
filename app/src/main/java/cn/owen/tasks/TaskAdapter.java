package cn.owen.tasks;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.TextView;

import cn.owen.tasks.data.Task;

final class TaskAdapter extends ArrayAdapter<Task> {
    interface Listener {
        void onEdit(Task task, String source);
        void onToggle(long id, boolean done);
    }

    private final Listener listener;

    TaskAdapter(Context context, Listener listener) {
        super(context, R.layout.item_task);
        this.listener = listener;
    }

    @Override
    public View getView(int position, View recycled, ViewGroup parent) {
        View row = recycled;
        if (row == null) {
            row = LayoutInflater.from(getContext()).inflate(R.layout.item_task, parent, false);
        }

        Task task = getItem(position);
        CheckBox check = row.findViewById(R.id.check);
        check.setChecked(task.done);
        check.setContentDescription(task.title);
        check.setOnClickListener(v -> listener.onToggle(task.id, check.isChecked()));

        TextView title = row.findViewById(R.id.title);
        title.setText(task.title);
        title.setTextColor(getContext().getColor(task.done ? R.color.muted : R.color.ink));
        // 行视图会被复用，未完成的任务也要显式清除删除线。
        int flags = title.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG;
        title.setPaintFlags(task.done ? flags | Paint.STRIKE_THRU_TEXT_FLAG : flags);
        title.setOnClickListener(v -> listener.onEdit(task, "title"));
        row.findViewById(R.id.edit).setOnClickListener(v -> listener.onEdit(task, "edit"));
        return row;
    }
}
