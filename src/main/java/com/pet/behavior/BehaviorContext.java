package com.pet.behavior;

public interface BehaviorContext {

    void moveBy(int dx, int dy);

    void moveTo(int x, int y);

    String getCurrentState();

    void setCurrentState(String state);

    int getScreenX();

    int getScreenY();

    int getScreenWidth();

    int getScreenHeight();
}
