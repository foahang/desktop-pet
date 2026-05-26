package com.pet.util;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class SpriteGenerator {

    private static final int SIZE = 128;
    private static final Color BODY_COLOR = new Color(255, 200, 100);
    private static final Color BODY_OUTLINE = new Color(180, 130, 50);
    private static final Color EYE_COLOR = new Color(40, 40, 40);
    private static final Color EYE_HIGHLIGHT = new Color(255, 255, 255);
    private static final Color MOUTH_COLOR = new Color(200, 100, 100);
    private static final Color CHEEK_COLOR = new Color(255, 150, 150, 120);
    private static final Color BELLY_COLOR = new Color(255, 230, 180);

    public static void generateAllSprites(String basePath) {
        var dir = new File(basePath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        generateIdleSprites(basePath + "/idle");
        generateWalkSprites(basePath + "/walk");
        generateSitSprites(basePath + "/sit");
        generateSleepSprites(basePath + "/sleep");
        generateEatSprites(basePath + "/eat");
        generateHappySprites(basePath + "/happy");
        generateRunSprites(basePath + "/run");
        generateFallSprites(basePath + "/fall");
    }

    private static void generateIdleSprites(String dirPath) {
        new File(dirPath).mkdirs();
        for (int i = 0; i < 4; i++) {
            var img = createBasePet();
            var g = img.createGraphics();
            enableAntialiasing(g);

            int breathOffset = (i % 2 == 0) ? 0 : -2;
            drawBody(g, 64, 80 + breathOffset);
            drawEyes(g, 64, 72 + breathOffset, true, false);
            drawMouth(g, 64, 88 + breathOffset, MouthType.SMILE);
            drawCheeks(g, 64, 82 + breathOffset);

            g.dispose();
            saveSprite(img, dirPath + "/frame_" + String.format("%03d", i) + ".png");
        }
    }

    private static void generateWalkSprites(String dirPath) {
        new File(dirPath).mkdirs();
        for (int i = 0; i < 6; i++) {
            var img = createBasePet();
            var g = img.createGraphics();
            enableAntialiasing(g);

            int legOffset = (int) (Math.sin(i * Math.PI / 3) * 5);
            int bodyBob = (int) (Math.abs(Math.sin(i * Math.PI / 3)) * -3);

            drawBody(g, 64, 80 + bodyBob);
            drawLegs(g, 64, 100 + bodyBob, legOffset, 1);
            drawEyes(g, 64 + 3, 72 + bodyBob, true, false);
            drawMouth(g, 64 + 3, 88 + bodyBob, MouthType.OPEN);

            g.dispose();
            saveSprite(img, dirPath + "/frame_" + String.format("%03d", i) + ".png");
        }
    }

    private static void generateSitSprites(String dirPath) {
        new File(dirPath).mkdirs();
        for (int i = 0; i < 3; i++) {
            var img = createBasePet();
            var g = img.createGraphics();
            enableAntialiasing(g);

            drawSittingBody(g, 64, 90);
            drawEyes(g, 64, 72, true, false);
            drawMouth(g, 64, 88, MouthType.SMALL);

            g.dispose();
            saveSprite(img, dirPath + "/frame_" + String.format("%03d", i) + ".png");
        }
    }

    private static void generateSleepSprites(String dirPath) {
        new File(dirPath).mkdirs();
        for (int i = 0; i < 4; i++) {
            var img = createBasePet();
            var g = img.createGraphics();
            enableAntialiasing(g);

            drawSittingBody(g, 64, 90);
            drawEyes(g, 64, 72, false, true);

            int zzzX = 85 + (i % 2) * 5;
            int zzzY = 55 - (i % 2) * 3;
            g.setColor(new Color(100, 100, 200));
            g.setFont(new Font("Arial", Font.BOLD, 14 + i * 2));
            g.drawString("z", zzzX, zzzY);
            if (i >= 2) {
                g.setFont(new Font("Arial", Font.BOLD, 10 + i));
                g.drawString("z", zzzX + 10, zzzY - 10);
            }

            g.dispose();
            saveSprite(img, dirPath + "/frame_" + String.format("%03d", i) + ".png");
        }
    }

    private static void generateEatSprites(String dirPath) {
        new File(dirPath).mkdirs();
        for (int i = 0; i < 6; i++) {
            var img = createBasePet();
            var g = img.createGraphics();
            enableAntialiasing(g);

            drawBody(g, 64, 80);
            drawEyes(g, 64, 72, true, false);

            if (i < 3) {
                drawMouth(g, 64, 88, MouthType.OPEN);
                g.setColor(new Color(200, 50, 50));
                g.fillOval(55, 82, 8, 8);
                g.setColor(new Color(100, 200, 50));
                g.fillOval(57, 79, 4, 4);
            } else {
                drawMouth(g, 64, 88, MouthType.CHEW);
                drawCheeks(g, 64, 82);
            }

            g.dispose();
            saveSprite(img, dirPath + "/frame_" + String.format("%03d", i) + ".png");
        }
    }

    private static void generateHappySprites(String dirPath) {
        new File(dirPath).mkdirs();
        for (int i = 0; i < 6; i++) {
            var img = createBasePet();
            var g = img.createGraphics();
            enableAntialiasing(g);

            int jumpOffset = (int) (Math.abs(Math.sin(i * Math.PI / 3)) * -10);

            drawBody(g, 64, 80 + jumpOffset);
            drawHappyEyes(g, 64, 72 + jumpOffset);
            drawMouth(g, 64, 88 + jumpOffset, MouthType.BIG_SMILE);
            drawCheeks(g, 64, 82 + jumpOffset);

            g.dispose();
            saveSprite(img, dirPath + "/frame_" + String.format("%03d", i) + ".png");
        }
    }

    private static void generateRunSprites(String dirPath) {
        new File(dirPath).mkdirs();
        for (int i = 0; i < 6; i++) {
            var img = createBasePet();
            var g = img.createGraphics();
            enableAntialiasing(g);

            int legOffset = (int) (Math.sin(i * Math.PI / 3) * 8);
            int bodyBob = (int) (Math.abs(Math.sin(i * Math.PI / 3)) * -5);

            drawBody(g, 64, 80 + bodyBob);
            drawLegs(g, 64, 100 + bodyBob, legOffset, 1);
            drawEyes(g, 64 + 5, 72 + bodyBob, true, false);
            drawMouth(g, 64 + 5, 88 + bodyBob, MouthType.OPEN);

            g.dispose();
            saveSprite(img, dirPath + "/frame_" + String.format("%03d", i) + ".png");
        }
    }

    private static void generateFallSprites(String dirPath) {
        new File(dirPath).mkdirs();
        for (int i = 0; i < 4; i++) {
            var img = createBasePet();
            var g = img.createGraphics();
            enableAntialiasing(g);

            int rotate = (i - 2) * 5;
            var g2d = (Graphics2D) g;
            g2d.rotate(Math.toRadians(rotate), 64, 80);

            drawBody(g, 64, 80);
            drawEyes(g, 64, 72, true, false);
            drawMouth(g, 64, 88, MouthType.SHOCK);

            g2d.dispose();
            saveSprite(img, dirPath + "/frame_" + String.format("%03d", i) + ".png");
        }
    }

    private static BufferedImage createBasePet() {
        return new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
    }

    private static void enableAntialiasing(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
    }

    private static void drawBody(Graphics2D g, int cx, int cy) {
        g.setColor(BODY_OUTLINE);
        g.fillOval(cx - 26, cy - 26, 52, 52);
        g.setColor(BODY_COLOR);
        g.fillOval(cx - 24, cy - 24, 48, 48);
        g.setColor(BELLY_COLOR);
        g.fillOval(cx - 14, cy - 10, 28, 28);

        g.setColor(BODY_OUTLINE);
        g.fillOval(cx - 18, cy - 38, 14, 14);
        g.fillOval(cx + 4, cy - 38, 14, 14);
        g.setColor(new Color(255, 180, 80));
        g.fillOval(cx - 16, cy - 36, 10, 10);
        g.fillOval(cx + 6, cy - 36, 10, 10);
        g.setColor(new Color(255, 150, 150));
        g.fillOval(cx - 14, cy - 34, 6, 6);
        g.fillOval(cx + 8, cy - 34, 6, 6);
    }

    private static void drawSittingBody(Graphics2D g, int cx, int cy) {
        g.setColor(BODY_OUTLINE);
        g.fillOval(cx - 28, cy - 22, 56, 40);
        g.setColor(BODY_COLOR);
        g.fillOval(cx - 26, cy - 20, 52, 36);
        g.setColor(BELLY_COLOR);
        g.fillOval(cx - 14, cy - 8, 28, 20);

        g.setColor(BODY_OUTLINE);
        g.fillOval(cx - 18, cy - 38, 14, 14);
        g.fillOval(cx + 4, cy - 38, 14, 14);
        g.setColor(new Color(255, 180, 80));
        g.fillOval(cx - 16, cy - 36, 10, 10);
        g.fillOval(cx + 6, cy - 36, 10, 10);
        g.setColor(new Color(255, 150, 150));
        g.fillOval(cx - 14, cy - 34, 6, 6);
        g.fillOval(cx + 8, cy - 34, 6, 6);

        g.setColor(BODY_OUTLINE);
        g.fillOval(cx - 30, cy + 8, 20, 12);
        g.fillOval(cx + 10, cy + 8, 20, 12);
        g.setColor(BODY_COLOR);
        g.fillOval(cx - 28, cy + 10, 16, 8);
        g.fillOval(cx + 12, cy + 10, 16, 8);
    }

    private static void drawLegs(Graphics2D g, int cx, int cy, int offset, int direction) {
        g.setColor(BODY_OUTLINE);
        g.fillOval(cx - 18, cy, 12, 10 + Math.abs(offset));
        g.fillOval(cx + 6, cy, 12, 10 + Math.abs(-offset));
        g.setColor(BODY_COLOR);
        g.fillOval(cx - 16, cy + 2, 8, 6 + Math.abs(offset));
        g.fillOval(cx + 8, cy + 2, 8, 6 + Math.abs(-offset));
    }

    private static void drawEyes(Graphics2D g, int cx, int cy, boolean open, boolean sleeping) {
        if (sleeping) {
            g.setColor(EYE_COLOR);
            g.setStroke(new BasicStroke(2));
            g.drawLine(cx - 14, cy, cx - 6, cy);
            g.drawLine(cx + 6, cy, cx + 14, cy);
            g.setStroke(new BasicStroke(1));
        } else if (open) {
            g.setColor(EYE_COLOR);
            g.fillOval(cx - 15, cy - 5, 10, 10);
            g.fillOval(cx + 5, cy - 5, 10, 10);
            g.setColor(EYE_HIGHLIGHT);
            g.fillOval(cx - 13, cy - 4, 4, 4);
            g.fillOval(cx + 7, cy - 4, 4, 4);
        } else {
            g.setColor(EYE_COLOR);
            g.drawLine(cx - 14, cy, cx - 6, cy);
            g.drawLine(cx + 6, cy, cx + 14, cy);
        }
    }

    private static void drawHappyEyes(Graphics2D g, int cx, int cy) {
        g.setColor(EYE_COLOR);
        g.setStroke(new BasicStroke(2.5f));
        g.drawArc(cx - 16, cy - 6, 12, 10, 0, 180);
        g.drawArc(cx + 4, cy - 6, 12, 10, 0, 180);
        g.setStroke(new BasicStroke(1));
    }

    private enum MouthType {
        SMILE, SMALL, OPEN, BIG_SMILE, CHEW, SHOCK
    }

    private static void drawMouth(Graphics2D g, int cx, int cy, MouthType type) {
        g.setColor(MOUTH_COLOR);
        switch (type) {
            case SMILE -> {
                g.setStroke(new BasicStroke(2));
                g.drawArc(cx - 6, cy - 4, 12, 8, 200, 140);
                g.setStroke(new BasicStroke(1));
            }
            case SMALL -> {
                g.fillOval(cx - 3, cy - 1, 6, 4);
            }
            case OPEN -> {
                g.fillOval(cx - 5, cy - 3, 10, 8);
                g.setColor(new Color(150, 50, 50));
                g.fillOval(cx - 3, cy, 6, 4);
            }
            case BIG_SMILE -> {
                g.fillArc(cx - 8, cy - 5, 16, 12, 200, 140);
                g.setColor(new Color(150, 50, 50));
                g.fillArc(cx - 6, cy - 2, 12, 8, 200, 140);
            }
            case CHEW -> {
                g.fillOval(cx - 4, cy - 2, 8, 6);
            }
            case SHOCK -> {
                g.fillOval(cx - 5, cy - 5, 10, 10);
                g.setColor(new Color(150, 50, 50));
                g.fillOval(cx - 3, cy - 2, 6, 6);
            }
        }
    }

    private static void drawCheeks(Graphics2D g, int cx, int cy) {
        g.setColor(CHEEK_COLOR);
        g.fillOval(cx - 22, cy - 2, 10, 8);
        g.fillOval(cx + 12, cy - 2, 10, 8);
    }

    private static void saveSprite(BufferedImage img, String path) {
        try {
            ImageIO.write(img, "PNG", new File(path));
        } catch (IOException e) {
            System.err.println("Failed to save sprite: " + path);
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        String basePath = args.length > 0 ? args[0] : "src/main/resources/actions";
        System.out.println("Generating sprites to: " + basePath);
        generateAllSprites(basePath);
        System.out.println("Done! Sprites generated.");
    }
}
