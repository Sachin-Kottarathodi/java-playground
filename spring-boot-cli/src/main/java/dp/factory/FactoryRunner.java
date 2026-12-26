package dp.factory;

import java.net.URI;

public class FactoryRunner {
    static void main(String[] args) {
        NotificationClient client = NotificationFactory.create(
                new ChannelConfig.Slack(URI.create("https://hooks.slack.com/xxx"), "#alerts")
        );
        client.send("oncall", "P99 latency spike!");
    }
}
