package org.customserverlist.client;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

final class IconImporter {
    private static final int SIZE = 64;

    private IconImporter() {}

    static String save(Path source, Path entries, BufferedImage icon) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(icon, "png", output);
        byte[] png = output.toByteArray();
        Path directory = Files.createDirectories(entries.resolve("icons")).toRealPath();
        if (!directory.startsWith(entries.toRealPath())) throw new IOException("Invalid icons directory");
        String filename = source.getFileName().toString();
        int dot = filename.lastIndexOf('.');
        String stem = dot > 0 ? filename.substring(0, dot) : "icon";
        for (int i = 0; ; i++) {
            Path target = directory.resolve(stem + (i == 0 ? "" : "-" + i) + ".png");
            try {
                Files.write(target, png, StandardOpenOption.CREATE_NEW);
            } catch (FileAlreadyExistsException e) {
                if (Files.isSymbolicLink(target) || !Files.isRegularFile(target)
                        || Files.size(target) != png.length || !java.util.Arrays.equals(png, Files.readAllBytes(target))) {
                    continue;
                }
            }
            return "icons/" + target.getFileName();
        }
    }

    static BufferedImage read(Path source) throws IOException {
        ImageReader reader = ImageIO.getImageReadersByFormatName("png").next();
        try (ImageInputStream stream = ImageIO.createImageInputStream(source.toFile())) {
            if (stream == null) throw new IOException("Cannot open PNG");
            reader.setInput(stream, true, true);
            if (Math.max(reader.getWidth(0), reader.getHeight(0)) > 4096) throw new IOException("PNG too large");
            return reader.read(0);
        } finally {
            reader.dispose();
        }
    }

    static final class Crop {
        private final BufferedImage image;
        private final int longest;
        private double centerX, centerY, side;

        Crop(BufferedImage image) {
            this.image = image;
            longest = Math.max(image.getWidth(), image.getHeight());
            reset(false);
        }

        void reset(boolean fit) {
            centerX = image.getWidth() / 2.0;
            centerY = image.getHeight() / 2.0;
            side = fit ? longest : Math.min(image.getWidth(), image.getHeight());
        }

        void zoom(double factor) {
            side = Math.max(1, Math.min(longest, side / factor));
            pan(0, 0);
        }

        // Drag distances are fractions of the visible square.
        void pan(double dx, double dy) {
            centerX = clamp(centerX - dx * side, image.getWidth());
            centerY = clamp(centerY - dy * side, image.getHeight());
        }

        private double clamp(double value, int extent) {
            double margin = Math.min(side, extent) / 2;
            return Math.max(margin, Math.min(extent - margin, value));
        }

        BufferedImage source() { return image; }
        double left() { return centerX - side / 2; }
        double top() { return centerY - side / 2; }
        double side() { return side; }

        BufferedImage render() {
            BufferedImage icon = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = icon.createGraphics();
            try {
                double scale = SIZE / side;
                graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, scale >= 1
                        ? RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR : RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                graphics.scale(scale, scale);
                graphics.translate(-left(), -top());
                graphics.drawImage(image, 0, 0, null);
            } finally {
                graphics.dispose();
            }
            return icon;
        }
    }
}
