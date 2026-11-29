package todo.ui;

import java.time.LocalDate;

import todo.model.Task;
import todo.service.ReminderService;
import todo.service.TaskManager;

/** Yang boleh dipanggil tiap halaman ke jendela utama. */
public interface AppContext {
    enum Tab { RINGKASAN, SEMUA_TUGAS, KALENDER }

    TaskManager manager();

    ReminderService reminder();

    FocusLog focusLog();

    /** Kata kunci di kotak pencarian navbar ("" jika kosong). */
    String query();

    void clearQuery();

    void navigate(Tab tab);

    /** Buka form tambah tugas; presetDate boleh null (default hari ini). */
    void openAdd(LocalDate presetDate);

    void openEdit(Task task);

    void confirmDelete(Task task);

    void toggleDone(Task task);

    /** Dipanggil setelah data berubah supaya halaman aktif digambar ulang. */
    void changed();

    void toast(String message);
}
