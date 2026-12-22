package cn.owen.tasks;

import android.app.Activity;
import android.app.AlertDialog;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.EditText;

import cn.owen.tasks.data.Task;

import static cn.owen.tasks.Events.log;

final class TaskEditor {
    interface Listener {
        void onSave(long id, String title);
        void onDelete(long id);
    }

    private final Activity activity;
    private final Listener listener;

    TaskEditor(Activity activity, Listener listener) {
        this.activity = activity;
        this.listener = listener;
    }

    void show(Task task, String source) {
        long id = task.id;
        log("editor.open source=" + source + " id=" + id);
        EditText input = createInput(task);
        AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                .setTitle(id == Task.NEW_ID ? R.string.create : R.string.modify)
                .setView(input)
                .setOnCancelListener(d -> log("editor.dismiss id=" + id))
                .setNegativeButton(android.R.string.cancel, (d, w) -> log("editor.cancel id=" + id))
                .setPositiveButton(R.string.save, null);

        if (id != Task.NEW_ID) {
            builder.setNeutralButton(R.string.delete, (d, w) -> confirmDelete(task));
        }

        // 覆盖默认点击行为，校验未通过时保留输入框。
        AlertDialog dialog = builder.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            log("editor.save id=" + id);
            String title = input.getText().toString().trim();
            if (title.isEmpty()) {
                Log.w(Events.TAG, "editor.invalid empty");
                input.setError(activity.getString(R.string.required));
                return;
            }
            listener.onSave(id, title);
            dialog.dismiss();
        });
    }

    private EditText createInput(Task task) {
        EditText input = new EditText(activity);
        input.setHint(R.string.hint);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(120)});
        input.setText(task.title);
        input.setSelection(input.length());
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                log("editor.changed id=" + task.id);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
        return input;
    }

    private void confirmDelete(Task task) {
        log("delete.request id=" + task.id);
        new AlertDialog.Builder(activity)
                .setTitle(R.string.confirm)
                .setMessage(task.title)
                .setOnCancelListener(d -> log("delete.dismiss id=" + task.id))
                .setNegativeButton(android.R.string.cancel, (d, w) -> log("delete.cancel id=" + task.id))
                .setPositiveButton(R.string.delete, (d, w) -> {
                    log("delete.confirm id=" + task.id);
                    listener.onDelete(task.id);
                })
                .show();
    }
}
