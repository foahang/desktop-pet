package com.pet;

import com.pet.config.PetConfig;
import com.pet.core.PetWindow;

import javax.swing.*;

public class DesktopPetMain {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }

            var petWindow = new PetWindow();

            PetConfig.configureActions(petWindow.getActionManager());
            PetConfig.configureBehaviors(petWindow.getBehaviorScheduler());

            petWindow.setOnIdleResetCallback(time -> petWindow.getPetAi().setIdleStartTime(time));

            petWindow.start();
            petWindow.setVisible(true);

            System.out.println("Desktop Pet started!");
            System.out.println("Right-click the pet for options.");
            System.out.println("Left-click the pet to make it happy.");
            System.out.println("Drag the pet to move it around.");
        });
    }
}
