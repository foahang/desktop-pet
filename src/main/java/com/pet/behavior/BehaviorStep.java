package com.pet.behavior;

public class BehaviorStep {

    public enum StepType {
        PLAY_ACTION,
        WAIT_ACTION_FINISH,
        DELAY,
        MOVE,
        MOVE_TO,
        SET_STATE
    }

    private final StepType type;
    private final String value;
    private final int intValue;
    private final double doubleValue1;
    private final double doubleValue2;

    private BehaviorStep(StepType type, String value, int intValue, double dv1, double dv2) {
        this.type = type;
        this.value = value;
        this.intValue = intValue;
        this.doubleValue1 = dv1;
        this.doubleValue2 = dv2;
    }

    public static BehaviorStep playAction(String actionName) {
        return new BehaviorStep(StepType.PLAY_ACTION, actionName, 0, 0, 0);
    }

    public static BehaviorStep waitActionFinish() {
        return new BehaviorStep(StepType.WAIT_ACTION_FINISH, null, 0, 0, 0);
    }

    public static BehaviorStep delay(int milliseconds) {
        return new BehaviorStep(StepType.DELAY, null, milliseconds, 0, 0);
    }

    public static BehaviorStep move(int dx, int dy) {
        return new BehaviorStep(StepType.MOVE, null, 0, dx, dy);
    }

    public static BehaviorStep moveTo(int x, int y) {
        return new BehaviorStep(StepType.MOVE_TO, null, 0, x, y);
    }

    public static BehaviorStep setState(String state) {
        return new BehaviorStep(StepType.SET_STATE, state, 0, 0, 0);
    }

    public StepType getType() {
        return type;
    }

    public String getValue() {
        return value;
    }

    public int getIntValue() {
        return intValue;
    }

    public double getDoubleValue1() {
        return doubleValue1;
    }

    public double getDoubleValue2() {
        return doubleValue2;
    }
}
