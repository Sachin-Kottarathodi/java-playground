package dp.proxy;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
@interface Timed {}

public interface OrderService {
    void placeOrder(String orderId);

    @Timed
    void chargeCard(String orderId);
}

final class OrderServiceImpl implements OrderService {
    @Override
    public void placeOrder(String orderId) {
        System.out.println("Placing order " + orderId);
        this.chargeCard(orderId); // <-- BUG: calls `this`, NOT the proxy! @Timed will NOT fire
    }

    @Override
    public void chargeCard(String orderId) {
        System.out.println("Charging card for " + orderId);
    }
}

final class TimedProxyFactory {
    @SuppressWarnings("unchecked")
    static <T> T wrap(T target, Class<T> iface) {
        InvocationHandler handler = (proxy, method, args) -> {
            if (method.isAnnotationPresent(Timed.class)) {
                long start = System.nanoTime();
                try {
                    return method.invoke(target, args);
                } finally {
                    long tookUs = (System.nanoTime() - start) / 1_000;
                    System.out.println("TIMED " + method.getName() + " took " + tookUs + "us");
                }
            }
            return method.invoke(target, args);
        };
        return (T) Proxy.newProxyInstance(
                iface.getClassLoader(),
                new Class<?>[]{iface},
                handler
        );
    }
}
