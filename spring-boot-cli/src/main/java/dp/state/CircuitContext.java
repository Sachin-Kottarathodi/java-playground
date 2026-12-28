package dp.state;

public class CircuitContext {

    private CircuitState currentState;

    public void updateCurrentState(CircuitState state) {
        this.currentState = state;
    }

}
