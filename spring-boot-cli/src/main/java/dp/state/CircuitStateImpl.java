package dp.state;

public class CircuitStateImpl {
}

final class OpenState implements  CircuitState {

    @Override
    public boolean allowRequest(CircuitContext context) {
        return false;
    }

    @Override
    public void success(CircuitContext context) {
        context.updateCurrentState(new HalfOpenState());
    }

    @Override
    public void failure(CircuitContext context) {

    }
}


final class ClosedState implements  CircuitState {

    @Override
    public boolean allowRequest(CircuitContext context) {
        return false;
    }

    @Override
    public void success(CircuitContext context) {

    }

    @Override
    public void failure(CircuitContext context) {
        context.updateCurrentState(new OpenState());
    }
}


final class HalfOpenState implements  CircuitState {

    @Override
    public boolean allowRequest(CircuitContext context) {
        return true;
    }

    @Override
    public void success(CircuitContext context) {
        context.updateCurrentState(new ClosedState());
    }

    @Override
    public void failure(CircuitContext context) {
        context.updateCurrentState(new OpenState());
    }
}