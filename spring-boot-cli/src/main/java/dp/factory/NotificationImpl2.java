package dp.factory;

import java.net.URI;

final class EmailClient2 implements NotificationClient {
    private final String smtpHost;
    private final int port;

    EmailClient2(String smtpHost, int port) {
        this.smtpHost = smtpHost;
        this.port = port;
    }

    @Override
    public void send(String recipient, String message) {
        System.out.printf("EMAIL via %s:%d -> %s: %s%n", smtpHost, port, recipient, message);
    }
}