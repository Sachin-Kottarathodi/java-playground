package dp.factory;

import java.net.URI;


final class EmailClient implements NotificationClient {
    private final String smtpHost;
    private final int port;

    EmailClient(String smtpHost, int port) {
        this.smtpHost = smtpHost;
        this.port = port;
    }

    @Override
    public void send(String recipient, String message) {
        System.out.printf("EMAIL via %s:%d -> %s: %s%n", smtpHost, port, recipient, message);
    }
}

final class SlackClient implements NotificationClient {
    private final URI webhookUrl;
    private final String channel;

    SlackClient(URI webhookUrl, String channel) {
        this.webhookUrl = webhookUrl;
        this.channel = channel;
    }

    @Override
    public void send(String recipient, String message) {
        System.out.printf("SLACK %s (%s) -> @%s: %s%n", channel, webhookUrl, recipient, message);
    }
}

final class WebhookClient implements NotificationClient {
    private final URI endpoint;
    private final String apiKey;

    WebhookClient(URI endpoint, String apiKey) {
        this.endpoint = endpoint;
        this.apiKey = apiKey;
    }

    @Override
    public void send(String recipient, String message) {
        System.out.printf("WEBHOOK %s (key=***) -> %s: %s%n", endpoint, recipient, message);
    }
}
