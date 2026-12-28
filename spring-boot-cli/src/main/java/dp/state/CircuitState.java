package dp.state;

public sealed interface CircuitState permits OpenState, ClosedState, HalfOpenState{
    boolean allowRequest(CircuitContext context);
    void success(CircuitContext context);
    void failure(CircuitContext context);
}
