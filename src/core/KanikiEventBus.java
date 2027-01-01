
package core;

import java.util.ArrayList;
import java.util.List;

public final class KanikiEventBus {

    public interface EventListener {
        void onEvent(String eventName, Object eventData);
    }

    private static final List<EventListener> listeners =
            new ArrayList<EventListener>();

    private KanikiEventBus() {
    }

    public static synchronized void subscribe(
            EventListener listener) {

        if (listener == null) {
            return;
        }

        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public static synchronized void unsubscribe(
            EventListener listener) {

        if (listener != null) {
            listeners.remove(listener);
        }
    }

    public static void publish(
            String eventName,
            Object eventData) {

        if (eventName == null || eventName.trim().length() == 0) {
            return;
        }

        List<EventListener> snapshot;

        synchronized (KanikiEventBus.class) {
            snapshot = new ArrayList<EventListener>(listeners);
        }

        for (int i = 0; i < snapshot.size(); i++) {
            EventListener listener = snapshot.get(i);

            if (listener == null) {
                continue;
            }

            try {
                listener.onEvent(eventName, eventData);
            } catch (Exception exception) {
                // Isolate listener failures.
            }
        }
    }

    public static synchronized void clear() {
        listeners.clear();
    }

    public static synchronized int getListenerCount() {
        return listeners.size();
    }
}
