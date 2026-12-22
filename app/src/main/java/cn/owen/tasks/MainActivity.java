package cn.owen.tasks;

import android.app.Activity;
import android.database.SQLException;
import android.os.Bundle;
import android.util.Log;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import cn.owen.tasks.data.Task;
import cn.owen.tasks.data.TaskStore;

import static cn.owen.tasks.Events.log;

public class MainActivity extends Activity implements TaskAdapter.Listener, TaskEditor.Listener {
    // 跨屏幕旋转保持写入、关闭和重新读取的执行顺序。
    private static final ExecutorService DATABASE = Executors.newSingleThreadExecutor();
    private static final String STATE_FILTER = "filter";

    private TaskStore store;
    private TaskEditor editor;
    private TaskAdapter adapter;
    private List<Task> tasks = Collections.emptyList();
    private TaskFilter filter = TaskFilter.ALL;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        log("onCreate restored=" + (state != null));
        setContentView(R.layout.activity_main);
        if (state != null) {
            filter = TaskFilter.valueOf(state.getString(STATE_FILTER, "ALL"));
        }

        store = new TaskStore(this);
        editor = new TaskEditor(this, this);
        adapter = new TaskAdapter(this, this);
        ListView list = findViewById(R.id.tasks);
        list.setAdapter(adapter);
        list.setEmptyView(findViewById(R.id.empty));
        findViewById(R.id.add).setOnClickListener(v -> editor.show(Task.draft(), "add"));
        for (TaskFilter option : TaskFilter.values()) {
            findViewById(option.tab).setOnClickListener(v -> {
                filter = option;
                log("filter.select " + option);
                render();
            });
        }
        DATABASE.execute(this::reload);
    }

    @Override
    public void onEdit(Task task, String source) {
        editor.show(task, source);
    }

    @Override
    public void onSave(long id, String title) {
        if (id == Task.NEW_ID && filter == TaskFilter.DONE) {
            filter = TaskFilter.ALL;
        }
        write(() -> store.save(id, title));
    }

    @Override
    public void onToggle(long id, boolean done) {
        log("task.toggle id=" + id);
        write(() -> store.setDone(id, done));
    }

    @Override
    public void onDelete(long id) {
        write(() -> store.delete(id));
    }

    private void write(Runnable change) {
        DATABASE.execute(() -> {
            try {
                change.run();
            } catch (SQLException error) {
                reportError(error);
            }
            reload();
        });
    }

    private void reload() {
        try {
            List<Task> result = store.load();
            runOnUiThread(() -> {
                if (isDestroyed() || isFinishing()) return;
                tasks = result;
                render();
            });
        } catch (SQLException error) {
            reportError(error);
        }
    }

    private void reportError(SQLException error) {
        Log.e(Events.TAG, "db.error " + error.getClass().getSimpleName());
        runOnUiThread(() -> {
            if (!isDestroyed() && !isFinishing()) {
                Toast.makeText(this, R.string.error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void render() {
        for (TaskFilter option : TaskFilter.values()) {
            findViewById(option.tab).setSelected(option == filter);
        }
        List<Task> visible = new ArrayList<>();
        int completed = 0;
        for (Task task : tasks) {
            if (task.done) completed++;
            if (filter.matches(task)) visible.add(task);
        }

        TextView progress = findViewById(R.id.progress);
        progress.setText(getString(R.string.progress, completed, tasks.size(), tasks.size() - completed));
        TextView empty = findViewById(R.id.empty);
        empty.setText(filter.emptyMessage);
        adapter.setNotifyOnChange(false);
        adapter.clear();
        adapter.addAll(visible);
        adapter.notifyDataSetChanged();
        log("list.refresh filter=" + filter + " total=" + tasks.size()
                + " completed=" + completed + " visible=" + visible.size());
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        out.putString(STATE_FILTER, filter.name());
        super.onSaveInstanceState(out);
        log("onSaveInstanceState");
    }

    @Override
    protected void onStart() {
        super.onStart();
        log("onStart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        log("onResume");
    }

    @Override
    protected void onPause() {
        super.onPause();
        log("onPause");
    }

    @Override
    protected void onStop() {
        super.onStop();
        log("onStop");
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        log("onRestart");
    }

    @Override
    protected void onDestroy() {
        DATABASE.execute(() -> {
            store.close();
            log("db.close");
        });
        log("onDestroy");
        super.onDestroy();
    }
}
