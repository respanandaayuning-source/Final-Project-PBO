package todo;
import javafx.application.Application;

import java.time.LocalDateTime;
import todo.model.Priority;
import todo.model.SubTask;
import todo.model.Task;
import todo.service.TaskManager;

public class Main {
    public static void main(String[] args) {
        System.out.println("Status Assertion (-ea) aktif: " + Main.class.desiredAssertionStatus());
        TaskManager manager = new TaskManager();

        // Uji assert postcondition pada TaskManager.addTask()
        Task tugas = manager.addTask(
                "Laporan Akhir PBO",
                "Pemrograman Berorientasi Objek",
                LocalDateTime.now().plusHours(12),
                Priority.HIGH,
                "Pengujian assertion");
        System.out.println("[PASS] TaskManager.addTask(): postcondition ID tersimpan terpenuhi");

        // Uji assert invariant & precondition pada Task
        SubTask sub1 = new SubTask("Implementasi Model");
        sub1.setDone(true);
        tugas.addSubTask(sub1);
        tugas.addSubTask(new SubTask("Uji Assertion"));
        double persen = tugas.getCompletionPercentage(); // memicu assert rentang 0-100%
        tugas.syncStatusFromSubTasks(); // memicu assert !subTasks.isEmpty()
        System.out
                .println("[PASS] Task.getCompletionPercentage() & syncStatusFromSubTasks(): progres: " + persen + "%");

        // Uji assert postcondition pada TaskManager.deleteTask()
        manager.deleteTask(tugas.getId()); // memicu assert findById(id) == null
        System.out.println("[PASS] TaskManager.deleteTask(): postcondition tugas terhapus terpenuhi.");

        Application.launch(App.class, args);
    }

}