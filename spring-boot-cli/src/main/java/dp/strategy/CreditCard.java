package dp.strategy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CreditCard implements PaymentMethod{
    private static final Logger log =
            LoggerFactory.getLogger(CreditCard.class);
    @Override
    public PaymentResponse pay(PaymentRequest request) {
        log.info("Payment request received: {}", request.user());
        return new PaymentResponse(true, "AOK");
    }
}
