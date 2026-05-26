package com.pet.action;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Action {

    public enum LoopType {
        ONCE,
        LOOP,
        PING_PONG
    }

    private final String name;
    private final List<BufferedImage> frames;
    private final int frameInterval;
    private final LoopType loopType;
    private final boolean canBeInterrupted;
    private final double moveSpeedX;
    private final double moveSpeedY;
    private final String oppositeAction;
    private final List<String> nextActions;
    private final int displayWidth;
    private final int displayHeight;

    private int currentFrame;
    private int direction;
    private boolean finished;

    private Action(Builder builder) {
        this.name = builder.name;
        this.frames = builder.frames;
        this.frameInterval = builder.frameInterval;
        this.loopType = builder.loopType;
        this.canBeInterrupted = builder.canBeInterrupted;
        this.moveSpeedX = builder.moveSpeedX;
        this.moveSpeedY = builder.moveSpeedY;
        this.oppositeAction = builder.oppositeAction;
        this.nextActions = builder.nextActions != null ? builder.nextActions : Collections.emptyList();
        this.currentFrame = 0;
        this.direction = 1;
        this.finished = false;

        if (builder.actionConfig != null) {
            this.displayWidth = builder.actionConfig.getWidth();
            this.displayHeight = builder.actionConfig.getHeight();
        } else if (!builder.frames.isEmpty()) {
            this.displayWidth = builder.frames.get(0).getWidth();
            this.displayHeight = builder.frames.get(0).getHeight();
        } else {
            this.displayWidth = 0;
            this.displayHeight = 0;
        }
    }

    public String getName() {
        return name;
    }

    public int getDisplayWidth() {
        return displayWidth;
    }

    public int getDisplayHeight() {
        return displayHeight;
    }

    public int getFrameInterval() {
        return frameInterval;
    }

    public boolean canBeInterrupted() {
        return canBeInterrupted;
    }

    public boolean isFinished() {
        return finished;
    }

    public double getMoveSpeedX() {
        return moveSpeedX;
    }

    public double getMoveSpeedY() {
        return moveSpeedY;
    }

    public boolean hasMovement() {
        return Math.abs(moveSpeedX) > 0.01 || Math.abs(moveSpeedY) > 0.01;
    }

    public String getOppositeAction() {
        return oppositeAction;
    }

    public boolean hasOppositeAction() {
        return oppositeAction != null && !oppositeAction.isEmpty();
    }

    public BufferedImage getCurrentFrame() {
        if (frames.isEmpty()) {
            return null;
        }
        return frames.get(currentFrame);
    }

    public void reset() {
        currentFrame = 0;
        direction = 1;
        finished = false;
    }

    public void tick() {
        if (frames.isEmpty() || finished) {
            return;
        }

        switch (loopType) {
            case ONCE -> {
                currentFrame++;
                if (currentFrame >= frames.size()) {
                    currentFrame = frames.size() - 1;
                    finished = true;
                }
            }
            case LOOP -> {
                currentFrame = (currentFrame + 1) % frames.size();
            }
            case PING_PONG -> {
                currentFrame += direction;
                if (currentFrame >= frames.size() - 1) {
                    currentFrame = frames.size() - 1;
                    direction = -1;
                } else if (currentFrame <= 0) {
                    currentFrame = 0;
                    direction = 1;
                }
            }
        }
    }

    public static class Builder {
        private final String name;
        private final List<BufferedImage> frames = new ArrayList<>();
        private int frameInterval = 100;
        private LoopType loopType = LoopType.LOOP;
        private boolean canBeInterrupted = true;
        private double moveSpeedX = 0;
        private double moveSpeedY = 0;
        private String oppositeAction = null;
        private List<String> nextActions = null;
        private ActionConfig actionConfig = null;

        public Builder(String name) {
            this.name = name;
        }

        public Builder actionConfig(ActionConfig config) {
            this.actionConfig = config;
            return this;
        }

        public Builder nextActions(List<String> actions) {
            this.nextActions = actions;
            return this;
        }

        public Builder frameInterval(int ms) {
            this.frameInterval = ms;
            return this;
        }

        public Builder loopType(LoopType type) {
            this.loopType = type;
            return this;
        }

        public Builder canBeInterrupted(boolean value) {
            this.canBeInterrupted = value;
            return this;
        }

        public Builder moveSpeed(double x, double y) {
            this.moveSpeedX = x;
            this.moveSpeedY = y;
            return this;
        }

        public Builder oppositeAction(String name) {
            this.oppositeAction = name;
            return this;
        }

        public Builder addFrame(BufferedImage image) {
            if (image != null) {
                this.frames.add(image);
            }
            return this;
        }

        private static java.io.File resolveResourceDir(java.net.URL resourceDir) {
            try {
                return new java.io.File(resourceDir.toURI());
            } catch (java.net.URISyntaxException e) {
                return new java.io.File(resourceDir.getPath());
            }
        }

        private static List<String> listImagePathsInJar(String resourcePath, String extension) throws IOException {
            var classLoader = Action.Builder.class.getClassLoader();
            var jarConnection = (java.net.JarURLConnection) classLoader.getResource(resourcePath).openConnection();
            var jarFile = jarConnection.getJarFile();
            var entries = jarFile.entries();
            List<String> framePaths = new ArrayList<>();
            while (entries.hasMoreElements()) {
                var entryName = entries.nextElement().getName();
                if (entryName.startsWith(resourcePath) && entryName.toLowerCase().endsWith(extension)) {
                    framePaths.add(entryName);
                }
            }
            java.util.Collections.sort(framePaths);
            return framePaths;
        }

        public static boolean hasFramesInResource(String resourcePath) {
            var resourceDir = Action.Builder.class.getClassLoader().getResource(resourcePath);
            if (resourceDir == null) {
                return false;
            }

            try {
                if ("file".equals(resourceDir.getProtocol())) {
                    var dir = resolveResourceDir(resourceDir);
                    var webmFiles = dir.listFiles((d, n) -> n.toLowerCase().endsWith(".webm"));
                    if (webmFiles != null && webmFiles.length > 0) {
                        return true;
                    }
                    var pngFiles = dir.listFiles((d, n) -> n.toLowerCase().endsWith(".png"));
                    return pngFiles != null && pngFiles.length > 0;
                } else if ("jar".equals(resourceDir.getProtocol())) {
                    return !listImagePathsInJar(resourcePath, ".webm").isEmpty()
                            || !listImagePathsInJar(resourcePath, ".png").isEmpty();
                }
            } catch (IOException e) {
                System.err.println("Failed to check frames in: " + resourcePath);
                e.printStackTrace();
            }
            return false;
        }

        public Builder loadFramesFromResource(String resourcePath) {
            ActionConfig config = this.actionConfig != null ? this.actionConfig : ActionConfig.loadFromResource(resourcePath);

            try {
                var resourceDir = getClass().getClassLoader().getResource(resourcePath);
                if (resourceDir == null) {
                    System.err.println("Resource directory not found: " + resourcePath);
                    return this;
                }

                if ("file".equals(resourceDir.getProtocol())) {
                    var dir = resolveResourceDir(resourceDir);
                    var webmFile = WebmFrameLoader.findWebmFileInDir(dir);
                    if (webmFile != null) {
                        loadWebmFrames(resourcePath + "/" + webmFile, config);
                    } else {
                        loadPngFramesFromFileSystem(dir, config);
                    }
                } else if ("jar".equals(resourceDir.getProtocol())) {
                    var webmPaths = listImagePathsInJar(resourcePath, ".webm");
                    if (!webmPaths.isEmpty()) {
                        loadWebmFrames(webmPaths.get(0), config);
                    } else {
                        loadPngFramesFromJar(resourcePath, config);
                    }
                }
            } catch (IOException e) {
                System.err.println("Failed to load frames from: " + resourcePath);
                e.printStackTrace();
            }

            if (config != null && !frames.isEmpty()) {
                this.frameInterval = config.calculateFrameInterval(frames.size());
            }

            return this;
        }

        public Builder loadFramesFromWebm(String webmResourcePath) {
            ActionConfig config = this.actionConfig;

            try {
                loadWebmFrames(webmResourcePath, config);
            } catch (IOException e) {
                System.err.println("Failed to load webm frames from: " + webmResourcePath);
                e.printStackTrace();
            }

            if (config != null && !frames.isEmpty()) {
                this.frameInterval = config.calculateFrameInterval(frames.size());
            }

            return this;
        }

        private void loadWebmFrames(String webmResourcePath, ActionConfig config) throws IOException {
            var webmFrames = WebmFrameLoader.loadFramesFromResource(webmResourcePath);
            for (var img : webmFrames) {
                addFrame(scaleImage(img, config));
            }
            if (config == null && !webmFrames.isEmpty()) {
                double frameRate = WebmFrameLoader.getFrameRateFromResource(webmResourcePath);
                if (frameRate > 0) {
                    this.frameInterval = (int) (1000.0 / frameRate);
                }
            }
        }

        private void loadPngFramesFromFileSystem(java.io.File dir, ActionConfig config) throws IOException {
            var pngFiles = dir.listFiles((d, n) -> n.toLowerCase().endsWith(".png"));
            if (pngFiles != null) {
                java.util.Arrays.sort(pngFiles);
                for (var pngFile : pngFiles) {
                    var img = ImageIO.read(pngFile);
                    addFrame(scaleImage(img, config));
                }
            }
        }

        private void loadPngFramesFromJar(String resourcePath, ActionConfig config) throws IOException {
            var classLoader = getClass().getClassLoader();
            for (var framePath : listImagePathsInJar(resourcePath, ".png")) {
                var img = ImageIO.read(classLoader.getResourceAsStream(framePath));
                addFrame(scaleImage(img, config));
            }
        }

        private BufferedImage scaleImage(BufferedImage src, ActionConfig config) {
            if (src == null || config == null) {
                return src;
            }
            int targetWidth = config.getWidth();
            int targetHeight = config.getHeight();
            if (src.getWidth() == targetWidth && src.getHeight() == targetHeight) {
                return src;
            }
            var scaled = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_ARGB);
            var g = scaled.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(src, 0, 0, targetWidth, targetHeight, null);
            g.dispose();
            return scaled;
        }

        public Action build() {
            if (frames.isEmpty()) {
                System.err.println("Action '" + name + "' has no frames, skipped.");
                return null;
            }
            return new Action(this);
        }
    }
}
