package dp.abstractfactory;


public final class FactoryDispatcher {
    private final NotificationClient client;
    private final TemplateRenderer renderer;

    public FactoryDispatcher(NotificationFactory factory) {
        this.client = factory.createClient();
        this.renderer = factory.createRenderer();
    }

    public void notify(String recipient, String title, String body) {
        String rendered = renderer.render(title, body);
        client.send(recipient, rendered);
    }
}
