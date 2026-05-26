package com.pet.state;

import java.util.*;

public class PetStateMachine {

    private final Map<PetState, Set<PetState>> transitions = new EnumMap<>(PetState.class);
    private PetState currentState;

    public PetStateMachine() {
        transitions.put(PetState.IDLE, EnumSet.of(PetState.WALKING, PetState.RUNNING, PetState.SITTING, PetState.SLEEPING, PetState.HAPPY, PetState.EATING, PetState.FALLING));
        transitions.put(PetState.WALKING, EnumSet.of(PetState.IDLE, PetState.RUNNING, PetState.SITTING, PetState.FALLING));
        transitions.put(PetState.RUNNING, EnumSet.of(PetState.IDLE, PetState.WALKING, PetState.FALLING));
        transitions.put(PetState.SITTING, EnumSet.of(PetState.IDLE, PetState.SLEEPING, PetState.WALKING));
        transitions.put(PetState.SLEEPING, EnumSet.of(PetState.IDLE));
        transitions.put(PetState.HAPPY, EnumSet.of(PetState.IDLE));
        transitions.put(PetState.EATING, EnumSet.of(PetState.IDLE));
        transitions.put(PetState.FALLING, EnumSet.of(PetState.IDLE));

        currentState = PetState.IDLE;
    }

    public PetState getCurrentState() {
        return currentState;
    }

    public boolean canTransitionTo(PetState target) {
        var allowed = transitions.get(currentState);
        return allowed != null && allowed.contains(target);
    }

    public boolean transitionTo(PetState target) {
        if (canTransitionTo(target)) {
            currentState = target;
            return true;
        }
        currentState = PetState.IDLE;
        return false;
    }
}
