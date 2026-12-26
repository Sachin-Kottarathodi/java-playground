package dp.proxy;

public class ProxyRunner {
    public static void main(String[] args) {
        OrderService svc = TimedProxyFactory.wrap(new OrderServiceImpl(), OrderService.class);

        svc.chargeCard("ord-1"); // goes THROUGH proxy -> prints TIMED chargeCard took ...us
        svc.placeOrder("ord-2"); // calls this.chargeCard() -> SKIPS proxy -> NO TIMED log!
    }
}
