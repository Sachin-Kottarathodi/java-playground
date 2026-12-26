package dp.abstractfactory;

public interface NotificationFactory {
    NotificationClient createClient();
    TemplateRenderer createRenderer();
}