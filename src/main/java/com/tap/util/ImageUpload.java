package com.tap.util;

import jakarta.servlet.http.Part;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Iterator;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

public final class ImageUpload {
    public static final long MAX_BYTES = 5L * 1024 * 1024;
    private static final long MAX_PIXELS = 6_000_000;
    private static final int MAX_DIMENSION = 6000;
    private static final Pattern FILE_NAME =
            Pattern.compile("^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.(jpg|png|gif)$");

    private ImageUpload() {}

    public static String save(Part part) throws IOException {
        if (part == null || part.getSize() == 0) return null;
        if (part.getSize() > MAX_BYTES) {
            throw new IllegalArgumentException("Cover images must be 5 MB or smaller.");
        }

        String extension = validateImage(part);
        Path directory = uploadDirectory();
        Files.createDirectories(directory);
        String name = UUID.randomUUID() + "." + extension;
        Path target = directory.resolve(name);
        try (InputStream input = part.getInputStream();
             OutputStream output = Files.newOutputStream(target, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)) {
            input.transferTo(output);
        } catch (IOException e) {
            try {
                Files.deleteIfExists(target);
            } catch (IOException cleanupError) {
                e.addSuppressed(cleanupError);
            }
            throw e;
        }
        return "/uploads/" + name;
    }

    public static boolean isUploadedCover(String value) {
        if (value == null || !value.startsWith("/uploads/")) return false;
        return FILE_NAME.matcher(value.substring("/uploads/".length())).matches();
    }

    public static Path fileForName(String name) {
        if (name == null || !FILE_NAME.matcher(name).matches()) return null;
        Path directory = uploadDirectory();
        Path file = directory.resolve(name).normalize();
        return directory.equals(file.getParent()) ? file : null;
    }

    public static String contentType(String name) {
        if (name != null && name.endsWith(".png")) return "image/png";
        if (name != null && name.endsWith(".gif")) return "image/gif";
        return "image/jpeg";
    }

    public static void delete(String imageUrl) throws IOException {
        if (!isUploadedCover(imageUrl)) return;
        Path file = fileForName(imageUrl.substring("/uploads/".length()));
        if (file != null) Files.deleteIfExists(file);
    }

    private static String validateImage(Part part) throws IOException {
        try (InputStream input = part.getInputStream();
             ImageInputStream imageInput = ImageIO.createImageInputStream(input)) {
            if (imageInput == null) throw invalidImage();
            Iterator<ImageReader> readers = ImageIO.getImageReaders(imageInput);
            if (!readers.hasNext()) throw invalidImage();

            ImageReader reader = readers.next();
            try {
                reader.setInput(imageInput, true, true);
                String format = reader.getFormatName().toLowerCase(Locale.ROOT);
                String extension = switch (format) {
                    case "jpeg", "jpg" -> "jpg";
                    case "png" -> "png";
                    case "gif" -> "gif";
                    default -> throw new IllegalArgumentException("Use a JPEG, PNG, or GIF image.");
                };
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width <= 0 || height <= 0 || width > MAX_DIMENSION || height > MAX_DIMENSION
                        || (long) width * height > MAX_PIXELS) {
                    throw new IllegalArgumentException("Image dimensions must be at most 6000 px per side and 6 megapixels total.");
                }
                BufferedImage decoded = reader.read(0);
                if (decoded == null) throw invalidImage();
                decoded.flush();
                return extension;
            } finally {
                reader.dispose();
            }
        } catch (javax.imageio.IIOException e) {
            throw new IllegalArgumentException("The selected file is not a valid image.", e);
        }
    }

    private static IllegalArgumentException invalidImage() {
        return new IllegalArgumentException("Choose a valid JPEG, PNG, or GIF image.");
    }

    private static Path uploadDirectory() {
        String configured = System.getProperty("inkwell.upload.dir");
        if (configured == null || configured.isBlank()) configured = System.getenv("INKWELL_UPLOAD_DIR");
        if (configured != null && !configured.isBlank()) {
            return Path.of(configured).toAbsolutePath().normalize();
        }

        String base = System.getProperty("catalina.base");
        if (base == null || base.isBlank()) base = System.getProperty("user.home");
        if (base == null || base.isBlank()) throw new IllegalStateException("No image upload directory is configured.");
        return Path.of(base, "inkwell-uploads").toAbsolutePath().normalize();
    }
}
