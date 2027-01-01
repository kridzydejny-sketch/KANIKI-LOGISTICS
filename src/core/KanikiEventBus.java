package core;

import java.util.ArrayList;
import java.util.List;

public class KanikiEventBus {

    public interface EventListener {
        void onEvent(String eventName, Object eventData);
    }

    private static final List<EventListener> listeners =
            new ArrayList<EventListener>();

    private KanikiEventBus() {
    }

    public static void subscribe(EventListener listener) {
        if (listener == null) {
            return;
        }

        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public static void unsubscribe(EventListener listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    public static void publish(
            String eventName,
            Object eventData) {

        if (eventName == null || eventName.length() == 0) {
            return;
        }

        List<EventListener> snapshot =
                new ArrayList<EventListener>(listeners);

        for (int i = 0; i < snapshot.size(); i++) {
            EventListener listener = snapshot.get(i);

            if (listener != null) {
                try {
                    listener.onEvent(eventName, eventData);
                } catch (Exception exception) {
                    // One listener must not stop other listeners.
                }
            }
        }
    }

    public static void clear() {
        listeners.clear();
    }

    public static int getListenerCount() {
        return listeners.size();
    }
}