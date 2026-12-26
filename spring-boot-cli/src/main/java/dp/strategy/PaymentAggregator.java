package dp.strategy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;

public class PaymentAggregator {

    private static final Logger log =
            LoggerFactory.getLogger(PaymentAggregator.class);

    static void main (String[] args) {
        log.info("Args {}", Arrays.toString(args));
        PaymentMethod method = SimplePaymentFactory.getPaymentMethod(args[0]);
        method.pay(new PaymentRequest("User", 100));
    }
}
