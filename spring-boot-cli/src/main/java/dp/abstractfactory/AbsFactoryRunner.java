package dp.abstractfactory;

public class AbsFactoryRunner {

    static void main(String[] args) {
        Dispatcher emailDispatcher =
                new Dispatcher(new EmailNotificationFactory("smtp.internal", 587));
        emailDispatcher.notify("ops@acme.com", "Deploy Done", "v2.4 live");

        Dispatcher slackDispatcher =
                new Dispatcher(new SlackNotificationFactory("#alerts"));
        slackDispatcher.notify("oncall", "P99 Spike", "Latency > 800ms");
    }
}


