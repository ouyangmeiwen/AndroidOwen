package cn.owen.tasks;

import cn.owen.tasks.data.Task;

public class TaskFilterTest {
    public static void main(String[] args) {
        Task pending = new Task(1, "A", false);
        Task done = new Task(2, "B", true);
        check(TaskFilter.ALL, pending, true);
        check(TaskFilter.ALL, done, true);
        check(TaskFilter.PENDING, pending, true);
        check(TaskFilter.PENDING, done, false);
        check(TaskFilter.DONE, pending, false);
        check(TaskFilter.DONE, done, true);
        System.out.println("6 filter checks passed");
    }

    private static void check(TaskFilter filter, Task task, boolean expected) {
        if (filter.matches(task) != expected) {
            throw new AssertionError(filter + " done=" + task.done);
        }
    }
}
