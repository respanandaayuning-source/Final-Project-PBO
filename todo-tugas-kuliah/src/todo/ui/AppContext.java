package todo.ui;
import java.time.LocalDate;
import todo.model.Task;
import todo.service.ReminderService;
import todo.service.TaskManager;

public interface AppContext {
    enum Tab { RINGKASAN, SEMUA_TUGAS, KALENDER }
    TaskManager manager();
    ReminderService reminder();
    FocusLog focusLog();
    String query();
    void clearQuery();
    void navigate(Tab tab);
    void openAdd(LocalDate presetDate);
    void openEdit(Task task);
    void confirmDelete(Task task);
    void toggleDone(Task task);
    void changed();
    void toast(String message);
}
