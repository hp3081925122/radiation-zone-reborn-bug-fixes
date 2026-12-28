package com.hp.radiationzonerebornbugfix;

import java.util.Queue;


public final class QueueLifecycle {
    private static Queue<?> pending;
    private static Queue<?> scheduled;

    private QueueLifecycle() {}

    public static void bind(Queue<?> next, Queue<?> active) {
        pending = next;
        scheduled = active;
    }

    public static void clear() {
        if (pending == null) return;
        int count = pending.size() + scheduled.size();
        pending.clear();
        scheduled.clear();
        Radiationzonerebornbugfix.LOG.debug("Cleared {} delayed tasks at server shutdown", count);
    }
}
