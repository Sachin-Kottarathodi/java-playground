package dp.abstractfactory;

public interface NotificationClient {
    void send(String recipient, String renderedBody);
}

interface TemplateRenderer {
    String render(String title, String body);
}
