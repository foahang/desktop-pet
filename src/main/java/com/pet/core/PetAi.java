package com.pet.core;

import com.pet.action.ActionManager;
import com.pet.behavior.BehaviorScheduler;
import com.pet.state.PetState;
import com.pet.state.PetStateMachine;

import java.util.Random;

public class PetAi {

    private final PetStateMachine stateMachine;
    private final BehaviorScheduler behaviorScheduler;
    private final ActionManager actionManager;
    private final Random random = new Random();

    private long idleStartTime = 0;
    private String pendingBehavior = null;

    public PetAi(PetStateMachine stateMachine, BehaviorScheduler behaviorScheduler, ActionManager actionManager) {
        this.stateMachine = stateMachine;
        this.behaviorScheduler = behaviorScheduler;
        this.actionManager = actionManager;
    }

    public void setIdleStartTime(long time) {
        this.idleStartTime = time;
    }

    public void resetIdleStartTime() {
        this.idleStartTime = System.currentTimeMillis();
    }

    public void tick() {
        if (!behaviorScheduler.isIdle()) {
            return;
        }

        long now = System.currentTimeMillis();
        var state = stateMachine.getCurrentState();

        if (pendingBehavior != null) {
            behaviorScheduler.triggerBehavior(pendingBehavior);
            pendingBehavior = null;
            return;
        }

        switch (state) {
            case IDLE -> handleIdleState(now);
            case SLEEPING -> handleSleepingState();
            case HAPPY -> handleTransientState(now);
            case EATING -> handleTransientState(now);
            case FALLING -> {
            }
            default -> {
            }
        }
    }

    private void handleIdleState(long now) {
        long idleDuration = now - idleStartTime;
        if (idleDuration > 15000) {
            int r = random.nextInt(100);
            if (r < 25) {
                pendingBehavior = "wander";
            } else if (r < 35) {
                pendingBehavior = "run_around";
            } else if (r < 55) {
                pendingBehavior = "sit_and_rest";
            } else if (r < 70) {
                pendingBehavior = "go_to_sleep";
            } else if (r < 80) {
                pendingBehavior = "be_happy";
            }
        } else if (idleDuration > 8000) {
            int r = random.nextInt(100);
            if (r < 15) {
                pendingBehavior = "wander";
            } else if (r < 20) {
                pendingBehavior = "run_around";
            }
        }
    }

    private void handleSleepingState() {
        if (random.nextInt(100) < 3) {
            behaviorScheduler.triggerBehavior("wake_up");
        }
    }

    private void handleTransientState(long now) {
        if (actionManager.isCurrentActionFinished()) {
            behaviorScheduler.triggerBehavior("back_to_idle");
            idleStartTime = now;
        }
    }
}
