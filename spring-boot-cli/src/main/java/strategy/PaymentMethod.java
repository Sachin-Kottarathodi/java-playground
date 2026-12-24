package strategy;

public interface PaymentMethod {

    PaymentResponse pay(PaymentRequest request);

}
