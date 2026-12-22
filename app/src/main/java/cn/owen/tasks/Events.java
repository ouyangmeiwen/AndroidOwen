package cn.owen.tasks;

import android.util.Log;

public final class Events {
    static final String TAG = "Owen";

    private Events() {}

    public static void log(String event) {
        Log.i(TAG, event);
    }
}
