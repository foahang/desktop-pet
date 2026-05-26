package com.pet.core;

import com.pet.behavior.BehaviorScheduler;
import com.pet.state.PetState;
import com.pet.state.PetStateMachine;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;

public class PetInteractionHandler {

    private final PetStateMachine stateMachine;
    private final BehaviorScheduler behaviorScheduler;
    private final PetWindow petWindow;
    private final PetAi petAi;

    private Point dragStart;
    private boolean isDragging = false;

    public PetInteractionHandler(PetStateMachine stateMachine, 
                                  BehaviorScheduler behaviorScheduler,
                                  PetWindow petWindow,
                                  PetAi petAi) {
        this.stateMachine = stateMachine;
        this.behaviorScheduler = behaviorScheduler;
        this.petWindow = petWindow;
        this.petAi = petAi;
    }

    public void setupMouseListeners() {
        petWindow.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON1) {
                    dragStart = e.getPoint();
                    isDragging = false;
                } else if (e.getButton() == MouseEvent.BUTTON3) {
                    showContextMenu(e.getX(), e.getY());
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON1) {
                    if (!isDragging) {
                        onPetClicked();
                    }
                    dragStart = null;
                    isDragging = false;
                }
            }
        });

        petWindow.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (dragStart != null) {
                    isDragging = true;
                    Point current = e.getLocationOnScreen();
                    petWindow.setLocation(current.x - dragStart.x, current.y - dragStart.y);
                }
            }
        });
    }

    public boolean isDragging() {
        return isDragging;
    }

    private void onPetClicked() {
        stateMachine.transitionTo(PetState.HAPPY);
        behaviorScheduler.forceTriggerBehavior("be_happy");
    }

    private void showContextMenu(int x, int y) {
        var popup = new JPopupMenu();
        popup.setBackground(new Color(255, 255, 255, 240));

        addMenuItem(popup, "🍖 喂食", e -> {
            stateMachine.transitionTo(PetState.EATING);
            behaviorScheduler.forceTriggerBehavior("eat_food");
        });

        addMenuItem(popup, "😊 逗乐", e -> {
            stateMachine.transitionTo(PetState.HAPPY);
            behaviorScheduler.forceTriggerBehavior("be_happy");
        });

        addMenuItem(popup, "🚶 散步", e -> {
            stateMachine.transitionTo(PetState.WALKING);
            behaviorScheduler.forceTriggerBehavior("wander");
        });

        addMenuItem(popup, "🏃 奔跑", e -> {
            stateMachine.transitionTo(PetState.RUNNING);
            behaviorScheduler.forceTriggerBehavior("run_around");
        });

        addMenuItem(popup, "😴 睡觉", e -> {
            stateMachine.transitionTo(PetState.SLEEPING);
            behaviorScheduler.forceTriggerBehavior("go_to_sleep");
        });

        addMenuItem(popup, "🪑 坐下", e -> {
            stateMachine.transitionTo(PetState.SITTING);
            behaviorScheduler.forceTriggerBehavior("sit_and_rest");
        });

        popup.addSeparator();

        addMenuItem(popup, "🏠 回到待机", e -> {
            stateMachine.transitionTo(PetState.IDLE);
            behaviorScheduler.forceTriggerBehavior("back_to_idle");
            petAi.resetIdleStartTime();
        });

        popup.addSeparator();

        addMenuItem(popup, "❌ 退出", e -> System.exit(0));

        popup.show(petWindow, x, y);
    }

    private void addMenuItem(JPopupMenu popup, String text, java.awt.event.ActionListener listener) {
        var item = new JMenuItem(text);
        item.addActionListener(listener);
        popup.add(item);
    }
}
