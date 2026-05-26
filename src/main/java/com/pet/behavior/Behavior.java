package com.pet.behavior;

import java.util.ArrayList;
import java.util.List;

public class Behavior {

    public enum Priority {
        LOW,
        NORMAL,
        HIGH,
        CRITICAL
    }

    private final String name;
    private final List<BehaviorStep> steps;
    private final Priority priority;
    private final boolean canBeInterrupted;
    private final String requiredState;

    private int currentStepIndex;
    private long delayStartTime;
    private boolean waitingForAction;
    private boolean finished;

    private Behavior(Builder builder) {
        this.name = builder.name;
        this.steps = builder.steps;
        this.priority = builder.priority;
        this.canBeInterrupted = builder.canBeInterrupted;
        this.requiredState = builder.requiredState;
        this.currentStepIndex = 0;
        this.delayStartTime = 0;
        this.waitingForAction = false;
        this.finished = false;
    }

    public String getName() {
        return name;
    }

    public Priority getPriority() {
        return priority;
    }

    public boolean canBeInterrupted() {
        return canBeInterrupted;
    }

    public String getRequiredState() {
        return requiredState;
    }

    public boolean isFinished() {
        return finished;
    }

    public BehaviorStep getCurrentStep() {
        if (currentStepIndex >= steps.size()) {
            return null;
        }
        return steps.get(currentStepIndex);
    }

    public void advanceStep() {
        currentStepIndex++;
        delayStartTime = 0;
        waitingForAction = false;
        if (currentStepIndex >= steps.size()) {
            finished = true;
        }
    }

    public void setDelayStartTime(long time) {
        this.delayStartTime = time;
    }

    public long getDelayStartTime() {
        return delayStartTime;
    }

    public void setWaitingForAction(boolean waiting) {
        this.waitingForAction = waiting;
    }

    public boolean isWaitingForAction() {
        return waitingForAction;
    }

    public void reset() {
        currentStepIndex = 0;
        delayStartTime = 0;
        waitingForAction = false;
        finished = false;
    }

    public static class Builder {
        private final String name;
        private final List<BehaviorStep> steps = new ArrayList<>();
        private Priority priority = Priority.NORMAL;
        private boolean canBeInterrupted = true;
        private String requiredState = null;

        public Builder(String name) {
            this.name = name;
        }

        public Builder priority(Priority p) {
            this.priority = p;
            return this;
        }

        public Builder canBeInterrupted(boolean value) {
            this.canBeInterrupted = value;
            return this;
        }

        public Builder requiredState(String state) {
            this.requiredState = state;
            return this;
        }

        public Builder playAction(String actionName) {
            steps.add(BehaviorStep.playAction(actionName));
            return this;
        }

        public Builder waitActionFinish() {
            steps.add(BehaviorStep.waitActionFinish());
            return this;
        }

        public Builder delay(int milliseconds) {
            steps.add(BehaviorStep.delay(milliseconds));
            return this;
        }

        public Builder move(int dx, int dy) {
            steps.add(BehaviorStep.move(dx, dy));
            return this;
        }

        public Builder moveTo(int x, int y) {
            steps.add(BehaviorStep.moveTo(x, y));
            return this;
        }

        public Builder setState(String state) {
            steps.add(BehaviorStep.setState(state));
            return this;
        }

        public Behavior build() {
            return new Behavior(this);
        }
    }
}
