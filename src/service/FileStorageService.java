package service;

import model.Task;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Concrete StorageService implementation using Java Object Serialization.
 * Automatically manages the local data directory and protects against corrupted files.
 */
public class FileStorageService implements StorageService {
    private final Path dataDir;
    private final Path dataFile;

    public FileStorageService() {
        this("data", "tasks.dat");
    }

    public FileStorageService(String directoryName, String fileName) {
        this.dataDir = Paths.get(directoryName);
        this.dataFile = this.dataDir.resolve(fileName);
        ensureDataDirectory();
    }

    private void ensureDataDirectory() {
        try {
            if (!Files.exists(dataDir)) {
                Files.createDirectories(dataDir);
            }
        } catch (IOException e) {
            // Will surface cleanly during save/load if directory is unwritable
        }
    }

    @Override
    public boolean hasSavedData() {
        return Files.exists(dataFile) && Files.isRegularFile(dataFile);
    }

    @Override
    public void saveTasks(List<Task> tasks) throws StorageException {
        ensureDataDirectory();
        List<Task> snapshot = new ArrayList<>(tasks);
        Path tempFile = dataDir.resolve(dataFile.getFileName().toString() + ".tmp");

        try (ObjectOutputStream oos = new ObjectOutputStream(
                new BufferedOutputStream(Files.newOutputStream(tempFile)))) {
            oos.writeObject(snapshot);
            oos.flush();
        } catch (IOException e) {
            throw new StorageException("Failed to write tasks to local storage: " + e.getMessage(), e);
        }

        try {
            Files.move(tempFile, dataFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException atomicFallback) {
            try {
                Files.move(tempFile, dataFile, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                throw new StorageException("Failed to finalize saved task file: " + e.getMessage(), e);
            }
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Task> loadTasks() throws StorageException {
        ensureDataDirectory();
        if (!hasSavedData()) {
            return new ArrayList<>();
        }

        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(Files.newInputStream(dataFile)))) {
            Object obj = ois.readObject();
            if (obj instanceof List<?>) {
                List<Task> loaded = new ArrayList<>();
                for (Object item : (List<?>) obj) {
                    if (item instanceof Task) {
                        loaded.add((Task) item);
                    }
                }
                return loaded;
            }
            throw new StorageException("Saved task file format is invalid.");
        } catch (IOException | ClassNotFoundException e) {
            // Preserve the corrupted file as a backup instead of silently discarding data
            backupCorruptedFile();
            throw new StorageException(
                "Could not read saved tasks (file may be corrupted). A backup was preserved in the data folder.", e);
        }
    }

    private void backupCorruptedFile() {
        try {
            if (Files.exists(dataFile)) {
                Path backup = dataDir.resolve("tasks.corrupted." + System.currentTimeMillis() + ".bak");
                Files.copy(dataFile, backup, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ignored) {
        }
    }

    @Override
    public void clearTasks() throws StorageException {
        try {
            if (Files.exists(dataFile)) {
                Files.delete(dataFile);
            }
        } catch (IOException e) {
            throw new StorageException("Failed to clear task data file: " + e.getMessage(), e);
        }
    }

    public Path getDataFilePath() {
        return dataFile.toAbsolutePath();
    }
}
