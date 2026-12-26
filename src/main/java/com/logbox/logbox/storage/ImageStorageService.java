package com.logbox.logbox.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.DirectoryNotEmptyException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
public class ImageStorageService {

    public static final String URL_PREFIX = "/images/";
    public static final long MAX_BYTES = 8L * 1024 * 1024;

    private static final System.Logger LOG = System.getLogger(ImageStorageService.class.getName());

    private final Path imagesRoot;

    public ImageStorageService(@Value("${logbox.upload-dir:uploads}") String uploadDir) {
        this.imagesRoot = Path.of(uploadDir).toAbsolutePath().normalize().resolve("images");
        try {
            Files.createDirectories(imagesRoot.resolve("covers"));
            Files.createDirectories(imagesRoot.resolve("banners"));
            Files.createDirectories(imagesRoot.resolve("screenshots"));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not create the upload folders under " + imagesRoot, e);
        }
    }

    /** The folder as a file: URL with a trailing slash, for Spring's resource handler. */
    public String imagesLocation() {
        String uri = imagesRoot.toUri().toString();
        return uri.endsWith("/") ? uri : uri + "/";
    }

    /** Checks the upload is a real, reasonably sized JPEG/PNG/WebP and returns the extension to use. */
    public String validate(MultipartFile file, String label) {
        if (file == null || file.isEmpty()) {
            throw new InvalidImageException(label + " is missing.");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new InvalidImageException(label + " is larger than 8 MB.");
        }
        byte[] head;
        try (InputStream in = file.getInputStream()) {
            head = in.readNBytes(12);
        } catch (IOException e) {
            throw new InvalidImageException(label + " could not be read.");
        }
        String extension = ImageTypes.extensionFor(head);
        if (extension == null) {
            throw new InvalidImageException(label + " must be a JPEG, PNG or WebP image.");
        }
        return extension;
    }

    public String saveCover(String slug, MultipartFile file) {
        return store("covers", Slugs.slugify(slug), file, "Cover image");
    }

    public String saveBanner(String slug, MultipartFile file) {
        return store("banners", Slugs.slugify(slug), file, "Banner image");
    }

    public String saveScreenshot(String slug, MultipartFile file) {
        return store("screenshots/" + Slugs.slugify(slug), "shot", file, "Screenshot");
    }

    public void deleteQuietly(String url) {
        if (url == null || !url.startsWith(URL_PREFIX)) {
            return;
        }
        try {
            Path file = imagesRoot.resolve(url.substring(URL_PREFIX.length())).normalize();
            if (!file.startsWith(imagesRoot) || !Files.isRegularFile(file)) {
                return;
            }
            Files.delete(file);

            Path parent = file.getParent();
            if (parent != null && imagesRoot.resolve("screenshots").equals(parent.getParent())) {
                try {
                    Files.delete(parent);
                } catch (DirectoryNotEmptyException stillInUse) {
                    // other screenshots remain, which is fine
                }
            }
        } catch (IOException | RuntimeException e) {
            LOG.log(System.Logger.Level.WARNING, "Could not delete uploaded image " + url, e);
        }
    }

    private String store(String folder, String baseName, MultipartFile file, String label) {
        String extension = validate(file, label);
        String fileName = baseName + "-" + UUID.randomUUID().toString().substring(0, 8) + "." + extension;

        Path dir = imagesRoot.resolve(folder).normalize();
        Path target = dir.resolve(fileName).normalize();
        if (!target.startsWith(imagesRoot)) {
            throw new IllegalStateException("Refusing to write outside the upload folder: " + target);
        }

        try {
            Files.createDirectories(dir);
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target);
            }
        } catch (IOException e) {
            try {
                Files.deleteIfExists(target);
            } catch (IOException ignored) {
                // nothing more we can do
            }
            throw new UncheckedIOException("Could not save " + label.toLowerCase() + " to " + target, e);
        }
        return URL_PREFIX + imagesRoot.relativize(target).toString().replace('\\', '/');
    }

    public String saveAvatar(String username, MultipartFile file) {
        return store("avatars", Slugs.slugify(username), file, "Profile picture");
    }

    public String saveArticleImage(String title, MultipartFile file) {
        return store("articles", Slugs.slugify(title), file, "Article image");
    }
}
