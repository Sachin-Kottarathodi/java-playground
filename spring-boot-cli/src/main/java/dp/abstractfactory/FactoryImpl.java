package dp.abstractfactory;

final class EmailNotificationFactory implements NotificationFactory {
    private final String smtpHost;
    private final int port;

    public EmailNotificationFactory(String smtpHost, int port) {
        this.smtpHost = smtpHost;
        this.port = port;
    }

    @Override
    public NotificationClient createClient() {
        return (recipient, body) ->
                System.out.printf("EMAIL via %s:%d -> %s | %s%n", smtpHost, port, recipient, body);
    }

    @Override
    public TemplateRenderer createRenderer() {
        return (title, body) -> "<h1>" + title + "</h1><p>" + body + "</p>";
    }
}

// Family 2: Slack (Webhook + Block Kit JSON)
final class SlackNotificationFactory implements NotificationFactory {
    private final String channel;

    public SlackNotificationFactory(String channel) {
        this.channel = channel;
    }

    @Override
    public NotificationClient createClient() {
        return (recipient, body) ->
                System.out.printf("SLACK %s -> @%s | %s%n", channel, recipient, body);
    }

    @Override
    public TemplateRenderer createRenderer() {
        return (title, body) -> "{\"text\":\"*" + title + "*\\n" + body + "\"}";
    }
}
