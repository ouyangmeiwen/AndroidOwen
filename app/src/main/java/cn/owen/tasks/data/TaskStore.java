package cn.owen.tasks.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

import static cn.owen.tasks.Events.log;

public final class TaskStore extends SQLiteOpenHelper {
    public TaskStore(Context context) {
        super(context.getApplicationContext(), "tasks.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE tasks (id INTEGER PRIMARY KEY, title TEXT NOT NULL, "
                + "done INTEGER NOT NULL DEFAULT 0)");
        log("db.create");
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        log("db.open");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int from, int to) {
        throw new IllegalStateException("Missing migration " + from + " -> " + to);
    }

    public List<Task> load() {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT id, title, done FROM tasks ORDER BY done, id DESC";
        try (Cursor cursor = getReadableDatabase().rawQuery(sql, null)) {
            while (cursor.moveToNext()) {
                tasks.add(new Task(cursor.getLong(0), cursor.getString(1), cursor.getInt(2) != 0));
            }
        }
        return tasks;
    }

    public void save(long id, String title) {
        ContentValues values = new ContentValues();
        values.put("title", title);
        if (id == Task.NEW_ID) {
            long created = getWritableDatabase().insertOrThrow("tasks", null, values);
            log("task.create id=" + created);
        } else {
            int rows = update(id, values);
            log("task.update id=" + id + " rows=" + rows);
        }
    }

    public void setDone(long id, boolean done) {
        ContentValues values = new ContentValues();
        values.put("done", done);
        int rows = update(id, values);
        log("task.toggled id=" + id + " done=" + done + " rows=" + rows);
    }

    private int update(long id, ContentValues values) {
        return getWritableDatabase().update("tasks", values, "id=?", new String[]{Long.toString(id)});
    }

    public void delete(long id) {
        int rows = getWritableDatabase().delete("tasks", "id=?", new String[]{Long.toString(id)});
        log("task.delete id=" + id + " rows=" + rows);
    }
}
