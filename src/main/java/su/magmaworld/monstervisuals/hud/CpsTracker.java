package su.magmaworld.monstervisuals.hud;

import java.util.ArrayDeque;
import java.util.Deque;

public final class CpsTracker {
    private static final Deque<Long> CLICKS = new ArrayDeque<>();

    private CpsTracker() {}

    public static void recordClick() {
        long now = System.currentTimeMillis();
        CLICKS.addLast(now);
        prune(now);
    }

    public static int getCps() {
        long now = System.currentTimeMillis();
        prune(now);
        return CLICKS.size();
    }

    private static void prune(long now) {
        while (!CLICKS.isEmpty() && now - CLICKS.peekFirst() > 1000L) {
            CLICKS.pollFirst();
        }
    }
}
