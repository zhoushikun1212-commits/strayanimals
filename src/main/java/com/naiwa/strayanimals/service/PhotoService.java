package com.naiwa.strayanimals.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HexFormat;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/** Saves uploaded photos for every module. The database keeps only the file name, in photo_path. */
@Service
public class PhotoService {

    private final Path folder;

    public PhotoService(@Value("${app.photo-folder}") Path folder) {
        this.folder = folder.toAbsolutePath();
    }

    /**
     * Returns the new file name, or null when the user did not choose a photo.
     * Throws IllegalArgumentException when the file is not a JPG or PNG photo.
     */
    public String save(MultipartFile photo) {
        if (photo == null || photo.isEmpty()) {
            return null;
        }
        try {
            // A random name: photos never overwrite each other, and the user's file name is never trusted.
            String name = UUID.randomUUID() + findExtension(photo);
            Files.createDirectories(folder);
            photo.transferTo(folder.resolve(name));
            return name;
        } catch (IOException e) {
            throw new UncheckedIOException("The photo could not be saved.", e);
        }
    }

    /** Reads the first bytes of the file, because its name and type can be faked. */
    private String findExtension(MultipartFile photo) throws IOException {
        try (InputStream in = photo.getInputStream()) {
            String start = HexFormat.of().formatHex(in.readNBytes(4));
            if (start.startsWith("ffd8ff")) {
                return ".jpg";
            }
            if (start.equals("89504e47")) {
                return ".png";
            }
            throw new IllegalArgumentException("Please choose a JPG or PNG photo.");
        }
    }
}
