package dp.observer;

import java.util.ArrayList;
import java.util.List;

public class Manager {
    final private List<Listener> listeners;

    public Manager() {
        listeners = new ArrayList<>();
    }
    public void addListener(Listener listener) {
        listeners.add(listener);
    }


    public void removeListener() {

        listeners.removeFirst();
    }

    public void removeListener(Listener listener) {
        listeners.remove(listener);
    }

    public void notifyListeners(Notification notification) {
        for (Listener listener : listeners) {
            listener.notify(notification);
        }
    }

}
