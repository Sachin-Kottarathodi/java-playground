package dp.observer;

import java.util.Random;

public class ObserverRunner {
     static void main(String[] args) {
        Manager manager = new Manager();
        manager.addListener(new Email(new Random().nextInt()));
        manager.addListener(new Slack(new Random().nextInt()));
        manager.addListener(new SMS(new Random().nextInt()));

        manager.notifyListeners(new Notification("First message " + new Random().nextInt()));

        manager.removeListener();

        manager.notifyListeners(new Notification("Second message " + new Random().nextInt()));

    }
}
