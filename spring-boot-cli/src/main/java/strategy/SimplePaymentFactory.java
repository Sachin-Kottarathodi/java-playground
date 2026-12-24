package strategy;


import org.springframework.stereotype.Component;

public class SimplePaymentFactory {

    private SimplePaymentFactory() {
    }

    static PaymentMethod getPaymentMethod(String PaymentType) {
        PaymentTypes paymentTypeEnum = PaymentTypes.valueOf(PaymentType);
        return
                switch (paymentTypeEnum) {
                    case PaymentTypes.CREDIT_CARD -> new CreditCard();
                    case PaymentTypes.UPI -> new UPI();
//                    default -> throw new IllegalArgumentException();
                };
    }
}
