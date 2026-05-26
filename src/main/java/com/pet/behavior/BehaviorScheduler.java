package com.pet.behavior;

import com.pet.action.ActionManager;

import java.util.*;

public class BehaviorScheduler {

    private final Map<String, Behavior> behaviors = new HashMap<>();
    private final List<Behavior> queue = new ArrayList<>();
    private Behavior currentBehavior;

    private final ActionManager actionManager;
    private final BehaviorContext context;

    public BehaviorScheduler(ActionManager actionManager, BehaviorContext context) {
        this.actionManager = actionManager;
        this.context = context;
    }

    public void registerBehavior(Behavior behavior) {
        behaviors.put(behavior.getName(), behavior);
    }

    public void triggerBehavior(String name) {
        var behavior = behaviors.get(name);
        if (behavior == null) {
            System.err.println("Behavior not found: " + name);
            return;
        }

        if (behavior.getRequiredState() != null
                && !behavior.getRequiredState().equals(context.getCurrentState())) {
            return;
        }

        if (currentBehavior != null && !currentBehavior.canBeInterrupted()
                && !currentBehavior.isFinished()) {
            if (behavior.getPriority().ordinal() <= currentBehavior.getPriority().ordinal()) {
                return;
            }
        }

        queue.add(behavior);
        queue.sort(Comparator.comparingInt(b -> -b.getPriority().ordinal()));
    }

    public void forceTriggerBehavior(String name) {
        var behavior = behaviors.get(name);
        if (behavior == null) {
            System.err.println("Behavior not found: " + name);
            return;
        }
        if (currentBehavior != null) {
            currentBehavior.reset();
        }
        queue.clear();
        currentBehavior = behavior;
        currentBehavior.reset();
    }

    public void tick() {
        if (currentBehavior == null || currentBehavior.isFinished()) {
            if (!queue.isEmpty()) {
                currentBehavior = queue.remove(0);
                currentBehavior.reset();
            } else {
                return;
            }
        }

        var step = currentBehavior.getCurrentStep();
        if (step == null) {
            currentBehavior = null;
            return;
        }

        switch (step.getType()) {
            case PLAY_ACTION -> {
                actionManager.forcePlayAction(step.getValue());
                currentBehavior.advanceStep();
            }
            case WAIT_ACTION_FINISH -> {
                if (actionManager.isCurrentActionFinished()) {
                    currentBehavior.advanceStep();
                }
            }
            case DELAY -> {
                if (currentBehavior.getDelayStartTime() == 0) {
                    currentBehavior.setDelayStartTime(System.currentTimeMillis());
                }
                if (System.currentTimeMillis() - currentBehavior.getDelayStartTime() >= step.getIntValue()) {
                    currentBehavior.advanceStep();
                }
            }
            case MOVE -> {
                context.moveBy((int) step.getDoubleValue1(), (int) step.getDoubleValue2());
                currentBehavior.advanceStep();
            }
            case MOVE_TO -> {
                context.moveTo((int) step.getDoubleValue1(), (int) step.getDoubleValue2());
                currentBehavior.advanceStep();
            }
            case SET_STATE -> {
                context.setCurrentState(step.getValue());
                currentBehavior.advanceStep();
            }
        }
    }

    public boolean isIdle() {
        return (currentBehavior == null || currentBehavior.isFinished()) && queue.isEmpty();
    }
}
