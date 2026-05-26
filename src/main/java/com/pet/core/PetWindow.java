package com.pet.core;

import com.pet.action.Action;
import com.pet.action.ActionManager;
import com.pet.behavior.BehaviorContext;
import com.pet.behavior.BehaviorScheduler;
import com.pet.state.PetState;
import com.pet.state.PetStateMachine;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class PetWindow extends JFrame implements BehaviorContext {

    private static final int FPS = 30;

    private int petWidth;
    private int petHeight;
    private int lastActionFrameWidth = 0;
    private int lastActionFrameHeight = 0;

    private final ActionManager actionManager;
    private final BehaviorScheduler behaviorScheduler;
    private final PetStateMachine stateMachine;
    private final PetAi petAi;
    private final PetInteractionHandler interactionHandler;

    private final PetPanel petPanel;

    private long lastActionTick = 0;
    private long lastAiTick = 0;
    private boolean facingLeft = false;

    private Consumer<Long> onIdleResetCallback;

    public PetWindow() {
        petWidth = 128;
        petHeight = 128;

        actionManager = new ActionManager();
        behaviorScheduler = new BehaviorScheduler(actionManager, this);
        stateMachine = new PetStateMachine();
        petAi = new PetAi(stateMachine, behaviorScheduler, actionManager);
        interactionHandler = new PetInteractionHandler(stateMachine, behaviorScheduler, this, petAi);

        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));
        setType(Type.UTILITY);
        setAlwaysOnTop(true);
        setFocusableWindowState(false);

        petPanel = new PetPanel();
        setContentPane(petPanel);
        setSize(petWidth, petHeight);

        interactionHandler.setupMouseListeners();

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        setLocation((screenSize.width - petWidth) / 2, screenSize.height - petHeight - 60);
    }

    public ActionManager getActionManager() {
        return actionManager;
    }

    public BehaviorScheduler getBehaviorScheduler() {
        return behaviorScheduler;
    }

    public PetAi getPetAi() {
        return petAi;
    }

    public void setOnIdleResetCallback(Consumer<Long> callback) {
        this.onIdleResetCallback = callback;
    }

    public void start() {
        if (!actionManager.playAction("idle")) {
            var firstAction = actionManager.getAllActions().values().stream().findFirst();
            firstAction.ifPresent(action -> actionManager.forcePlayAction(action.getName()));
        }
        stateMachine.transitionTo(PetState.IDLE);
        petAi.resetIdleStartTime();

        var activeAction = actionManager.getCurrentAction();
        if (activeAction != null) {
            resizeToFrameSize(activeAction.getDisplayWidth(), activeAction.getDisplayHeight());
            lastActionFrameWidth = activeAction.getDisplayWidth();
            lastActionFrameHeight = activeAction.getDisplayHeight();
        }

        var timer = new Timer(1000 / FPS, e -> gameLoop());
        timer.start();
    }

    private void gameLoop() {
        long now = System.currentTimeMillis();

        var activeAction = actionManager.getCurrentAction();
        if (activeAction != null) {
            int interval = activeAction.getFrameInterval();
            if (now - lastActionTick >= interval) {
                actionManager.tick();
                lastActionTick = now;
            }

            checkActionSizeChange(activeAction);
        }

        if (!interactionHandler.isDragging() && activeAction != null && activeAction.hasMovement()) {
            handleMovement(activeAction);
        }

        behaviorScheduler.tick();

        if (now - lastAiTick >= 1000) {
            petAi.tick();
            lastAiTick = now;
        }

        petPanel.repaint();
    }

    private void checkActionSizeChange(Action activeAction) {
        int displayWidth = activeAction.getDisplayWidth();
        int displayHeight = activeAction.getDisplayHeight();
        if (displayWidth > 0 && displayHeight > 0 &&
                (displayWidth != lastActionFrameWidth || displayHeight != lastActionFrameHeight)) {
            lastActionFrameWidth = displayWidth;
            lastActionFrameHeight = displayHeight;
            resizeToFrameSize(displayWidth, displayHeight);
        }
    }

    private void resizeToFrameSize(int frameWidth, int frameHeight) {
        var loc = getLocation();
        int centerX = loc.x + petWidth / 2;
        int centerY = loc.y + petHeight;

        petWidth = frameWidth;
        petHeight = frameHeight;

        int newX = centerX - petWidth / 2;
        int newY = centerY - petHeight;
        newX = Math.max(0, Math.min(newX, getScreenWidth() - petWidth));
        newY = Math.max(0, Math.min(newY, getScreenHeight() - petHeight));

        setSize(petWidth, petHeight);
        setLocation(newX, newY);
    }

    private void handleMovement(Action activeAction) {
        var loc = getLocation();
        int screenWidth = getScreenWidth();
        int screenHeight = getScreenHeight();

        double moveX = activeAction.getMoveSpeedX();
        double moveY = activeAction.getMoveSpeedY();

        if (facingLeft) {
            moveX = -moveX;
        }

        int newX = (int) (loc.x + moveX);
        int newY = (int) (loc.y + moveY);

        boolean hitLeftEdge = newX <= 0;
        boolean hitRightEdge = newX >= screenWidth - petWidth;

        if (hitLeftEdge || hitRightEdge) {
            facingLeft = hitRightEdge;
            if (activeAction.hasOppositeAction()) {
                String oppositeActionName = activeAction.getOppositeAction();
                if (!oppositeActionName.equals(activeAction.getName())) {
                    actionManager.forcePlayAction(oppositeActionName);
                }
            }
            if (hitLeftEdge) {
                newX = 0;
            } else {
                newX = screenWidth - petWidth;
            }
        }

        newY = Math.max(0, Math.min(newY, screenHeight - petHeight));

        setLocation(newX, newY);
    }

    @Override
    public void moveBy(int dx, int dy) {
        var loc = getLocation();
        int newX = loc.x + dx;
        int newY = loc.y + dy;
        newX = Math.max(0, Math.min(newX, getScreenWidth() - petWidth));
        newY = Math.max(0, Math.min(newY, getScreenHeight() - petHeight));
        setLocation(newX, newY);
    }

    @Override
    public void moveTo(int x, int y) {
        setLocation(x, y);
    }

    @Override
    public String getCurrentState() {
        return stateMachine.getCurrentState().name();
    }

    @Override
    public void setCurrentState(String state) {
        try {
            var targetState = PetState.valueOf(state);
            stateMachine.transitionTo(targetState);
            if (targetState == PetState.IDLE && onIdleResetCallback != null) {
                onIdleResetCallback.accept(System.currentTimeMillis());
            }
        } catch (IllegalArgumentException ignored) {
        }
    }

    @Override
    public int getScreenX() {
        return getLocation().x;
    }

    @Override
    public int getScreenY() {
        return getLocation().y;
    }

    @Override
    public int getScreenWidth() {
        return Toolkit.getDefaultToolkit().getScreenSize().width;
    }

    @Override
    public int getScreenHeight() {
        return Toolkit.getDefaultToolkit().getScreenSize().height;
    }

    private class PetPanel extends JPanel {
        public PetPanel() {
            setOpaque(false);
            setDoubleBuffered(true);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            var frame = actionManager.getCurrentFrame();
            var activeAction = actionManager.getCurrentAction();
            if (frame != null && activeAction != null) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

                int drawWidth = activeAction.getDisplayWidth();
                int drawHeight = activeAction.getDisplayHeight();

                if (facingLeft) {
                    g2d.translate(drawWidth, 0);
                    g2d.scale(-1, 1);
                    g2d.drawImage(frame, 0, 0, drawWidth, drawHeight, null);
                } else {
                    g2d.drawImage(frame, 0, 0, drawWidth, drawHeight, null);
                }
                g2d.dispose();
            }
        }
    }
}
