package com.pet.action;

import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.*;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class WebmFrameLoader {

    private static final String FFMPEG_PATH = System.getProperty("ffmpeg.path", "D:\\app\\ffmpeg\\bin\\ffmpeg.exe");
    private static final String FFPROBE_PATH = System.getProperty("ffprobe.path", "D:\\app\\ffmpeg\\bin\\ffprobe.exe");

    public static List<BufferedImage> loadFramesFromResource(String webmResourcePath) throws IOException {
        var classLoader = WebmFrameLoader.class.getClassLoader();
        URL resource = classLoader.getResource(webmResourcePath);
        if (resource == null) {
            throw new IOException("Webm resource not found: " + webmResourcePath);
        }

        if ("file".equals(resource.getProtocol())) {
            File file = resolveFile(resource);
            return loadFramesFromFile(file.getAbsolutePath());
        } else if ("jar".equals(resource.getProtocol())) {
            File tempFile = extractToTempFile(classLoader, webmResourcePath);
            return loadFramesFromFile(tempFile.getAbsolutePath());
        }

        throw new IOException("Unsupported protocol: " + resource.getProtocol());
    }

    public static List<BufferedImage> loadFramesFromFile(String filePath) throws IOException {
        VideoInfo info = probeVideo(filePath);
        if (info.width <= 0 || info.height <= 0) {
            throw new IOException("Invalid video dimensions: " + info.width + "x" + info.height);
        }
        return decodeFrames(filePath, info);
    }

    public static double getFrameRate(String filePath) throws IOException {
        VideoInfo info = probeVideo(filePath);
        return info.frameRate > 0 ? info.frameRate : 30.0;
    }

    public static double getFrameRateFromResource(String webmResourcePath) throws IOException {
        var classLoader = WebmFrameLoader.class.getClassLoader();
        URL resource = classLoader.getResource(webmResourcePath);
        if (resource == null) {
            return 30.0;
        }

        if ("file".equals(resource.getProtocol())) {
            return getFrameRate(resolveFile(resource).getAbsolutePath());
        } else if ("jar".equals(resource.getProtocol())) {
            File tempFile = extractToTempFile(classLoader, webmResourcePath);
            return getFrameRate(tempFile.getAbsolutePath());
        }

        return 30.0;
    }

    static String findWebmFileInDir(File dir) {
        var webmFiles = dir.listFiles((d, name) -> name.toLowerCase().endsWith(".webm"));
        if (webmFiles != null && webmFiles.length > 0) {
            Arrays.sort(webmFiles);
            return webmFiles[0].getName();
        }
        return null;
    }

    private static VideoInfo probeVideo(String filePath) throws IOException {
        VideoInfo info = new VideoInfo();

        ProcessBuilder pb = new ProcessBuilder(
                FFPROBE_PATH,
                "-v", "error",
                "-select_streams", "v:0",
                "-show_entries", "stream=width,height,r_frame_rate",
                "-of", "csv=p=0",
                filePath
        );
        pb.redirectErrorStream(true);

        Process process = pb.start();
        String output;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            output = reader.readLine();
        }

        try {
            process.waitFor();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        if (output != null && !output.isEmpty()) {
            String[] parts = output.trim().split(",");
            if (parts.length >= 2) {
                info.width = Integer.parseInt(parts[0].trim());
                info.height = Integer.parseInt(parts[1].trim());
            }
            if (parts.length >= 3) {
                String rateStr = parts[2].trim();
                String[] rateParts = rateStr.split("/");
                if (rateParts.length == 2) {
                    info.frameRate = Double.parseDouble(rateParts[0]) / Double.parseDouble(rateParts[1]);
                } else {
                    info.frameRate = Double.parseDouble(rateParts[0]);
                }
            }
        }

        return info;
    }

    private static List<BufferedImage> decodeFrames(String filePath, VideoInfo info) throws IOException {
        List<BufferedImage> frames = new ArrayList<>();

        ProcessBuilder pb = new ProcessBuilder(
                FFMPEG_PATH,
                "-i", filePath,
                "-f", "rawvideo",
                "-pix_fmt", "bgra",
                "-v", "quiet",
                "-"
        );
        pb.redirectErrorStream(false);

        Process process = pb.start();

        int frameSize = info.width * info.height * 4;
        byte[] buffer = new byte[frameSize];

        try (InputStream is = process.getInputStream()) {
            while (readFully(is, buffer)) {
                BufferedImage frame = new BufferedImage(info.width, info.height, BufferedImage.TYPE_INT_ARGB);
                int[] pixels = ((DataBufferInt) frame.getRaster().getDataBuffer()).getData();

                for (int i = 0; i < pixels.length; i++) {
                    int b = buffer[i * 4] & 0xFF;
                    int g = buffer[i * 4 + 1] & 0xFF;
                    int r = buffer[i * 4 + 2] & 0xFF;
                    int a = buffer[i * 4 + 3] & 0xFF;
                    pixels[i] = (a << 24) | (r << 16) | (g << 8) | b;
                }

                frames.add(frame);
            }
        }

        try {
            process.waitFor();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        return frames;
    }

    private static boolean readFully(InputStream is, byte[] buffer) throws IOException {
        int offset = 0;
        while (offset < buffer.length) {
            int read = is.read(buffer, offset, buffer.length - offset);
            if (read < 0) {
                return false;
            }
            offset += read;
        }
        return true;
    }

    private static File resolveFile(URL resource) throws IOException {
        try {
            return new File(resource.toURI());
        } catch (URISyntaxException e) {
            return new File(resource.getPath());
        }
    }

    private static File extractToTempFile(ClassLoader classLoader, String resourcePath) throws IOException {
        try (InputStream is = classLoader.getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new IOException("Webm resource stream not found: " + resourcePath);
            }
            File tempFile = File.createTempFile("webm_", ".webm");
            tempFile.deleteOnExit();
            Files.copy(is, tempFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return tempFile;
        }
    }

    private static class VideoInfo {
        int width;
        int height;
        double frameRate;
    }
}
