package dp.factory;

import java.net.URI;

public interface NotificationClient {
    void send(String recipient, String message);
}

sealed interface ChannelConfig {
    record Email(String smtpHost, int port) implements ChannelConfig {}
    record Slack(URI webhookUrl, String channel) implements ChannelConfig {}
    record Webhook(URI endpoint, String apiKey) implements ChannelConfig {}
    record Email2(String smtpHost, int port) implements ChannelConfig {}
}