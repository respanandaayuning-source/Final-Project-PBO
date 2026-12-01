# Final Project PBO: Aplikasi Manajemen Tugas Kuliah dengan Pengingat Deadline

Final Project Java (GUI JavaFX) - Kelompok 6

## Anggota & peran
| Anggota | Peran | Folder utama |
|---|---|---|
| Phoebe (L0125060) | Logika backend | `model/`, `exception/`, `service/TaskManager`, `service/ReminderService` |
| Respananda (L0125064) | GUI | `ui/` |
| Lucyana (L0125121) | Penyimpanan, integrasi, dokumentasi | `storage/`, `Main`, `service/TaskStatistics` |

## Struktur
```
TodoApp/       aplikasi
docs/          makalah dan ppt
todo-tugas-kuliah/src/todo/
  model/       Task, Priority
  exception/   InvalidTaskException
  service/     TaskManager, ReminderService, TaskStatistics
  storage/     TaskStorage (interface), FileTaskStorage
  ui/          MainFrame, TaskDialog, TaskTableModel, TaskRowRenderer
  Main.java
data/          file penyimpanan (tasks.csv dibuat otomatis)
```

## Cara menjalankan
Butuh JDK 11+.
```
./build.sh
java -jar todo-app.jar
```
Atau jalankan `todo.Main` dari IDE (set working directory ke root proyek).

Atau extract folder TodoApp dari file .zip
