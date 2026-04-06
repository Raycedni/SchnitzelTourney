package com.schnitzeltourney.storage;

import net.coobird.thumbnailator.Thumbnails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path uploadDir;
    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/webp");
    private static final long MAX_SIZE = 2 * 1024 * 1024; // 2MB

    public FileStorageService(@Value("${app.upload.dir}") String uploadPath) {
        this.uploadDir = Path.of(uploadPath);
        try {
            Files.createDirectories(this.uploadDir);
        } catch (IOException e) {
            throw new RuntimeException("Could not create upload dir", e);
        }
    }

    public String store(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new IllegalArgumentException("File exceeds 2MB limit");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("File type not allowed. Allowed: JPEG, PNG, WebP");
        }

        String extension = switch (contentType) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> ".jpg";
        };
        String filename = UUID.randomUUID() + extension;
        Path target = uploadDir.resolve(filename);

        // Center-crop to square then resize to 800x800
        BufferedImage original = ImageIO.read(file.getInputStream());
        BufferedImage squared = centerCropSquare(original);
        Thumbnails.of(squared).size(800, 800).toFile(target.toFile());

        return filename;
    }

    public Resource loadAsResource(String filename) throws IOException {
        Path file = uploadDir.resolve(filename).normalize();
        if (!file.startsWith(uploadDir)) {
            throw new SecurityException("Path traversal attempt");
        }
        Resource resource = new UrlResource(file.toUri());
        if (!resource.exists()) {
            throw new FileNotFoundException("File not found: " + filename);
        }
        return resource;
    }

    private BufferedImage centerCropSquare(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        if (w == h) return img;
        int size = Math.min(w, h);
        int x = (w - size) / 2;
        int y = (h - size) / 2;
        return img.getSubimage(x, y, size, size);
    }

    public void delete(String filename) throws IOException {
        if (filename == null) {
            return;
        }
        Path file = uploadDir.resolve(filename).normalize();
        if (!file.startsWith(uploadDir)) {
            throw new SecurityException("Path traversal attempt");
        }
        Files.deleteIfExists(file);
    }
}
