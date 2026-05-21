package com.univ.gestiondemandes.util;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class FileUploadHelper {

    private static final Logger LOGGER = Logger.getLogger(FileUploadHelper.class.getName());
    private static final Path UPLOADS_DIR;

    static {
        UPLOADS_DIR = Paths.get(ConfigLoader.get("uploads.dir", "./uploads")).toAbsolutePath().normalize();
        try {
            Files.createDirectories(UPLOADS_DIR);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Impossible de creer le dossier uploads " + UPLOADS_DIR, e);
        }
    }

    private FileUploadHelper() { }

    public static String copy(File source, int demandeId) throws IOException {
        String stored = demandeId + "_" + System.currentTimeMillis() + "_" + sanitize(source.getName());
        Path target = UPLOADS_DIR.resolve(stored);
        Files.copy(source.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
        return UPLOADS_DIR.resolve(stored).toString().replace('\\', '/');
    }

    public static File resolve(String storedPath) {
        return new File(storedPath);
    }

    private static String sanitize(String name) {
        return name.replaceAll("[^A-Za-z0-9._-]", "_");
    }

    public static Path uploadsDir() { return UPLOADS_DIR; }
}
