package dp.strategy;

public interface PaymentMethod {

    PaymentResponse pay(PaymentRequest request);

}
