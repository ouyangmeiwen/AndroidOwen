package cn.owen.tasks.data;

public final class Task {
    public static final long NEW_ID = -1;

    public static Task draft() {
        return new Task(NEW_ID, "", false);
    }

    public final long id;
    public final String title;
    public final boolean done;

    public Task(long id, String title, boolean done) {
        this.id = id;
        this.title = title;
        this.done = done;
    }
}

