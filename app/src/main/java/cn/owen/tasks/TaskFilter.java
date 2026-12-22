package cn.owen.tasks;

import cn.owen.tasks.data.Task;

enum TaskFilter {
    ALL(R.id.all, R.string.empty),
    PENDING(R.id.pending, R.string.no_pending),
    DONE(R.id.done, R.string.no_done);

    final int tab;
    final int emptyMessage;

    TaskFilter(int tab, int emptyMessage) {
        this.tab = tab;
        this.emptyMessage = emptyMessage;
    }

    boolean matches(Task task) {
        return this == ALL || (this == DONE && task.done) || (this == PENDING && !task.done);
    }
}
