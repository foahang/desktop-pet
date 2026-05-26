package com.pet.action;

import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class ActionConfig {

    private final int time;
    private final int width;
    private final int height;
    private final List<String> nextActions;

    private ActionConfig(int time, int width, int height, List<String> nextActions) {
        this.time = time;
        this.width = width;
        this.height = height;
        this.nextActions = nextActions != null ? nextActions : Collections.emptyList();
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public List<String> getNextActions() {
        return nextActions;
    }

    public int calculateFrameInterval(int frameCount) {
        if (frameCount <= 0) {
            return 100;
        }
        return time / frameCount;
    }

    @SuppressWarnings("unchecked")
    public static ActionConfig loadFromResource(String resourcePath) {
        var classLoader = ActionConfig.class.getClassLoader();
        String configPath = resourcePath + "/config.yaml";
        InputStream is = classLoader.getResourceAsStream(configPath);
        if (is == null) {
            return null;
        }

        try (is) {
            Yaml yaml = new Yaml();
            Map<String, Object> data = yaml.load(is);
            int time = getIntValue(data, "time", 1000);
            int width = getIntValue(data, "width", 720);
            int height = getIntValue(data, "height", 720);
            List<String> nextActions = getStringList(data, "nextActions");
            return new ActionConfig(time, width, height, nextActions);
        } catch (Exception e) {
            System.err.println("Failed to parse config: " + configPath);
            e.printStackTrace();
            return null;
        }
    }

    private static int getIntValue(Map<String, Object> data, String key, int defaultValue) {
        Object value = data.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return defaultValue;
    }

    @SuppressWarnings("unchecked")
    private static List<String> getStringList(Map<String, Object> data, String key) {
        Object value = data.get(key);
        if (value instanceof List) {
            return (List<String>) value;
        }
        return null;
    }
}
