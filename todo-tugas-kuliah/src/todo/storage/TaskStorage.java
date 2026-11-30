package todo.storage;

import java.io.IOException;
import java.util.List;

import todo.model.Task;

public interface TaskStorage {
    void save(List<Task> tasks) throws IOException;
    List<Task> load() throws IOException;
}
