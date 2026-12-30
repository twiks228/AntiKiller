package dev.antikiller;

import java.util.*;

/** Отправленные ping без ответа. Клиент обязан отвечать по порядку. Только главный поток. */
public final class Transactions {
    private final LinkedHashMap<Integer, Long> pending = new LinkedHashMap<>();

    public void sent(int id, long time) { pending.put(id, time); }

    /** -1: чужой id; 0: по порядку; N: пропущено N ответов. */
    public int received(int id) {
        if (!pending.containsKey(id)) return -1;
        int skipped = 0;
        for (var it = pending.keySet().iterator(); it.hasNext(); skipped++) {
            int next = it.next();
            it.remove();
            if (next == id) break;
        }
        return skipped;
    }

    public boolean timedOut(long now, long limit) {
        var it = pending.values().iterator();
        return it.hasNext() && now - it.next() > limit;
    }

    public void clear() { pending.clear(); }
}
