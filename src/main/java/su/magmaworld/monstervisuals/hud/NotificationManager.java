package su.magmaworld.monstervisuals.hud;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class NotificationManager {
    public record Notification(String title, String message, long createdAt, long durationMs) {
        public float progress(long now) {
            return Math.max(0f, Math.min(1f, (now - createdAt) / (float) durationMs));
        }

        public boolean expired(long now) {
            return now - createdAt >= durationMs;
        }
    }

    private final List<Notification> items = new ArrayList<>();

    public void push(String title, String message) {
        push(title, message, 2600L);
    }

    public void push(String title, String message, long durationMs) {
        items.add(new Notification(title, message, System.currentTimeMillis(), Math.max(600L, durationMs)));
        if (items.size() > 5) {
            items.remove(0);
        }
    }

    public List<Notification> active() {
        long now = System.currentTimeMillis();
        Iterator<Notification> it = items.iterator();
        while (it.hasNext()) {
            if (it.next().expired(now)) {
                it.remove();
            }
        }
        return items;
    }
}
