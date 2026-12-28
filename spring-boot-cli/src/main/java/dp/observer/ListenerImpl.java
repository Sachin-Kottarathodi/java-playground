package dp.observer;


public class ListenerImpl {
}




record Email (int id) implements  Listener {


    @Override
    public void notify(Notification notification) {
        System.out.println("Email " + notification.message());
    }


}

record Slack(int id) implements  Listener {

    @Override
    public void notify(Notification notification) {
        System.out.println("Slack " + notification.message());
    }
}

record SMS(int id) implements  Listener {

    @Override
    public void notify(Notification notification) {
        System.out.println("SMS " + notification.message());
    }
}
