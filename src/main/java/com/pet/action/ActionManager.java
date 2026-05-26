package com.pet.action;

import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

public class ActionManager {

    private final Map<String, Action> actions = new HashMap<>();
    private Action currentAction;

    public void registerAction(Action action) {
        if (action == null) {
            return;
        }
        actions.put(action.getName(), action);
    }

    public Action getCurrentAction() {
        return currentAction;
    }

    public boolean playAction(String name) {
        if (currentAction != null && !currentAction.canBeInterrupted() && !currentAction.isFinished()) {
            return false;
        }
        var action = actions.get(name);
        if (action == null) {
            System.err.println("Action not found: " + name);
            return false;
        }
        if (currentAction != null) {
            currentAction.reset();
        }
        currentAction = action;
        currentAction.reset();
        return true;
    }

    public boolean forcePlayAction(String name) {
        var action = actions.get(name);
        if (action == null) {
            System.err.println("Action not found: " + name);
            return false;
        }
        if (currentAction != null) {
            currentAction.reset();
        }
        currentAction = action;
        currentAction.reset();
        return true;
    }

    public BufferedImage getCurrentFrame() {
        if (currentAction == null) {
            return null;
        }
        return currentAction.getCurrentFrame();
    }

    public void tick() {
        if (currentAction != null) {
            currentAction.tick();
        }
    }

    public boolean isCurrentActionFinished() {
        return currentAction == null || currentAction.isFinished();
    }

    public Map<String, Action> getAllActions() {
        return actions;
    }
}
