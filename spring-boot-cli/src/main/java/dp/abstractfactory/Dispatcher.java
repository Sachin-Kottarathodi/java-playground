package dp.abstractfactory;

public final class Dispatcher {
    private final NotificationClient client;
    private final TemplateRenderer renderer;

    public Dispatcher(NotificationFactory factory) {
        this.client = factory.createClient();
        this.renderer = factory.createRenderer();
    }

    public void notify(String recipient, String title, String body) {
        String rendered = renderer.render(title, body);
        client.send(recipient, rendered);
    }
}
