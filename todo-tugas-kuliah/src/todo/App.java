
package todo;

import java.io.IOException;

import javafx.application.Application;
import javafx.stage.Stage;

import todo.service.ReminderService;
import todo.service.TaskManager;
import todo.storage.FileTaskStorage;
import todo.storage.TaskStorage;
import todo.ui.MainFrame;

/** Titik masuk aplikasi JavaFX. */
public class App extends Application {

    private TaskManager manager;
    private TaskStorage storage;
    private ReminderService reminder;

    @Override
    public void start(Stage stage) {

        // Membuat pengelola tugas dan penyimpanan
        // TaskManager memuat data dari file saat dibuat dan menyimpan otomatis setiap ada perubahan
        storage = new FileTaskStorage("data/tasks.csv");
        manager = new TaskManager(storage);

        // Membuat layanan pengingat
        reminder = new ReminderService(manager);

        // Membuat jendela utama
        MainFrame frame = new MainFrame(manager, reminder);

        // Menampilkan aplikasi
        frame.show(stage);

        // Menyimpan data ketika aplikasi ditutup
        stage.setOnCloseRequest(event -> {
            try {
                storage.save(manager.getAll());
                System.out.println("Data tugas berhasil disimpan.");
            } catch (IOException e) {
                System.err.println("Gagal menyimpan data: " + e.getMessage());
            }
        });
    }


}
