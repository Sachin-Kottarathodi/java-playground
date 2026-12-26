package dp.factory;

public final class NotificationFactory {
    private NotificationFactory() {}

    // Closed set: add a new ChannelConfig subtype -> compiler forces you to handle it here
    public static NotificationClient create(ChannelConfig config) {
        return switch (config) {
            case ChannelConfig.Email2 e2 -> new EmailClient2(e2.smtpHost(), e2.port());
            case ChannelConfig.Email e   -> new EmailClient(e.smtpHost(), e.port());
            case ChannelConfig.Slack s   -> new SlackClient(s.webhookUrl(), s.channel());
            case ChannelConfig.Webhook w -> new WebhookClient(w.endpoint(), w.apiKey());
        };
    }
}
