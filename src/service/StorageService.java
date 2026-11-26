package service;

import model.Task;
import java.util.List;

/**
 * Abstraction for persisting and loading TaskBloom data.
 * Decouples business logic (TaskManager) from the underlying storage mechanism.
 */
public interface StorageService {
    void saveTasks(List<Task> tasks) throws StorageException;

    List<Task> loadTasks() throws StorageException;

    void clearTasks() throws StorageException;

    boolean hasSavedData();
}
