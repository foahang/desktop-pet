package com.pet.config;

import com.pet.action.Action;
import com.pet.action.ActionConfig;
import com.pet.action.ActionManager;
import com.pet.behavior.Behavior;
import com.pet.behavior.BehaviorScheduler;

import java.util.List;

public class PetConfig {

    private static String actionPath(String name) {
        return "actions/" + name;
    }

    public static void configureActions(ActionManager manager) {
        registerActionIfMaterialExists(manager, "idle", builder -> builder
                .loadFramesFromResource(actionPath("idle"))
                .loopType(Action.LoopType.LOOP)
                .canBeInterrupted(true));

        registerActionIfMaterialExists(manager, "walk", builder -> builder
                .loadFramesFromResource(actionPath("walk"))
                .loopType(Action.LoopType.LOOP)
                .canBeInterrupted(true)
                .moveSpeed(2.5, 0)
                .oppositeAction("walk"));

        registerActionIfMaterialExists(manager, "sit", builder -> builder
                .loadFramesFromResource(actionPath("sit"))
                .loopType(Action.LoopType.LOOP)
                .canBeInterrupted(true));

        registerActionIfMaterialExists(manager, "sleep", builder -> builder
                .loadFramesFromResource(actionPath("sleep"))
                .loopType(Action.LoopType.LOOP)
                .canBeInterrupted(true));

        registerActionIfMaterialExists(manager, "eat", builder -> builder
                .loadFramesFromResource(actionPath("eat"))
                .loopType(Action.LoopType.ONCE)
                .canBeInterrupted(false));

        registerActionIfMaterialExists(manager, "happy", builder -> builder
                .loadFramesFromResource(actionPath("happy"))
                .loopType(Action.LoopType.ONCE)
                .canBeInterrupted(true));

        registerActionIfMaterialExists(manager, "run", builder -> builder
                .loadFramesFromResource(actionPath("run"))
                .loopType(Action.LoopType.LOOP)
                .canBeInterrupted(true)
                .moveSpeed(5.0, 0)
                .oppositeAction("run"));

        registerActionIfMaterialExists(manager, "fall", builder -> builder
                .loadFramesFromResource(actionPath("fall"))
                .loopType(Action.LoopType.ONCE)
                .canBeInterrupted(false));
    }

    @FunctionalInterface
    private interface ActionBuilderConfigurer {
        Action.Builder configure(Action.Builder builder);
    }

    private static void registerActionIfMaterialExists(ActionManager manager, String actionName, ActionBuilderConfigurer configurer) {
        String resourcePath = actionPath(actionName);
        if (!Action.Builder.hasFramesInResource(resourcePath)) {
            System.out.println("Action '" + actionName + "' material not found, skipped.");
            return;
        }

        // 加载配置文件获取下一步动作列表
        ActionConfig config = ActionConfig.loadFromResource(resourcePath);
        List<String> nextActions = config != null ? config.getNextActions() : null;

        Action.Builder builder = new Action.Builder(actionName);
        builder.actionConfig(config);
        if (nextActions != null && !nextActions.isEmpty()) {
            builder.nextActions(nextActions);
        }

        Action action = configurer.configure(builder).build();
        if (action != null) {
            manager.registerAction(action);
            System.out.println("Action '" + actionName + "' registered successfully.");
        }
    }

    public static void configureBehaviors(BehaviorScheduler scheduler) {
        scheduler.registerBehavior(new Behavior.Builder("wander")
                .priority(Behavior.Priority.LOW)
                .setState("WALKING")
                .playAction("walk")
                .delay(2000)
                .playAction("walk")
                .delay(2000)
                .setState("IDLE")
                .playAction("idle")
                .build());

        scheduler.registerBehavior(new Behavior.Builder("sit_and_rest")
                .priority(Behavior.Priority.LOW)
                .setState("SITTING")
                .playAction("sit")
                .delay(5000)
                .setState("IDLE")
                .playAction("idle")
                .build());

        scheduler.registerBehavior(new Behavior.Builder("go_to_sleep")
                .priority(Behavior.Priority.NORMAL)
                .setState("SITTING")
                .playAction("sit")
                .delay(1000)
                .setState("SLEEPING")
                .playAction("sleep")
                .build());

        scheduler.registerBehavior(new Behavior.Builder("wake_up")
                .priority(Behavior.Priority.HIGH)
                .setState("IDLE")
                .playAction("sit")
                .delay(500)
                .playAction("idle")
                .build());

        scheduler.registerBehavior(new Behavior.Builder("be_happy")
                .priority(Behavior.Priority.HIGH)
                .setState("HAPPY")
                .playAction("happy")
                .waitActionFinish()
                .setState("IDLE")
                .playAction("idle")
                .build());

        scheduler.registerBehavior(new Behavior.Builder("eat_food")
                .priority(Behavior.Priority.HIGH)
                .setState("EATING")
                .playAction("eat")
                .waitActionFinish()
                .setState("IDLE")
                .playAction("idle")
                .build());

        scheduler.registerBehavior(new Behavior.Builder("fall")
                .priority(Behavior.Priority.CRITICAL)
                .canBeInterrupted(false)
                .setState("FALLING")
                .playAction("fall")
                .waitActionFinish()
                .setState("IDLE")
                .playAction("idle")
                .build());

        scheduler.registerBehavior(new Behavior.Builder("back_to_idle")
                .priority(Behavior.Priority.HIGH)
                .setState("IDLE")
                .playAction("idle")
                .build());

        scheduler.registerBehavior(new Behavior.Builder("run_around")
                .priority(Behavior.Priority.NORMAL)
                .setState("RUNNING")
                .playAction("run")
                .delay(1500)
                .playAction("run")
                .delay(1500)
                .setState("IDLE")
                .playAction("idle")
                .build());
    }
}
