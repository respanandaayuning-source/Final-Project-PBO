package todo.storage;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import todo.model.Priority;
import todo.model.SubTask;
import todo.model.Task;

public class FileTaskStorage implements TaskStorage {
    private static final String HEADER = "id,title,course,deadline,priority,done,notes,subtasks";
<<<<<<< HEAD
    private static final int COLUMN_COUNT = 8;       // kolom ke-8 (subtasks) opsional saat membaca file lama
    private static final int MIN_COLUMN_COUNT = 7;
=======
    private static final int COLUMN_COUNT = 8;
    private static final int LEGACY_COLUMN_COUNT = 7; // versi lama tanpa kolom subtasks
>>>>>>> ad566ff (method restore)

    private final Path path;
    private int lastSkippedCount = 0;

    public FileTaskStorage(String filePath) {
        this.path = Paths.get(filePath);
    }

    public int getLastSkippedCount() {
        return lastSkippedCount;
    }

    @Override
    public void save(List<Task> tasks) throws IOException {
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write(HEADER);
            writer.write("\n");
            for (Task t : tasks) {
                writer.write(toCsvLine(t));
                writer.write("\n");
            }
        }
    }

    private String toCsvLine(Task t) {
        String[] cols = {
            String.valueOf(t.getId()),
            t.getTitle(),
            t.getCourse(),
            t.getDeadline() == null ? "" : t.getDeadline().format(Task.DEADLINE_FORMATTER),
            t.getPriority() == null ? "" : t.getPriority().name(),
            String.valueOf(t.isDone()),
            t.getNotes(),
<<<<<<< HEAD
            encodeSubTasks(t)
=======
            encodeSubTasks(t.getSubTasks())
>>>>>>> ad566ff (method restore)
        };
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cols.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(escape(cols[i]));
        }
        return sb.toString();
    }

    // format subtask: "1|judul;0|judul lain" (1 = selesai); karakter % | ; di-escape dengan %25 %7C %3B
    private String encodeSubTasks(Task t) {
        StringBuilder sb = new StringBuilder();
        for (SubTask st : t.getSubTasks()) {
            if (sb.length() > 0) sb.append(';');
            sb.append(st.isDone() ? '1' : '0').append('|')
              .append(st.getTitle().replace("%", "%25").replace("|", "%7C").replace(";", "%3B"));
        }
        return sb.toString();
    }

    private void decodeSubTasks(Task task, String raw) {
        if (raw == null || raw.isBlank()) return;
        for (String part : raw.split(";")) {
            int bar = part.indexOf('|');
            if (bar < 1) continue;
            String title = part.substring(bar + 1).replace("%3B", ";").replace("%7C", "|").replace("%25", "%");
            if (title.isBlank()) continue;
            SubTask st = new SubTask(title);
            st.setDone(part.charAt(0) == '1');
            task.addSubTask(st);
        }
    }

    private String escape(String value) {
        if (value == null) return "";
        boolean needsQuote = value.contains(",") || value.contains("\"")
                || value.contains("\n") || value.contains("\r");
        if (!needsQuote) return value;
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

<<<<<<< HEAD
    
=======
    private String encodeSubTasks(List<SubTask> subs) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < subs.size(); i++) {
            if (i > 0) sb.append(';');
            SubTask s = subs.get(i);
            sb.append(s.isDone() ? '1' : '0');
            for (char c : s.getTitle().toCharArray()) {
                if (c == '\\' || c == ';') sb.append('\\');
                sb.append(c);
            }
        }
        return sb.toString();
    }
>>>>>>> ad566ff (method restore)

    @Override
    public List<Task> load() throws IOException {
        lastSkippedCount = 0;
        List<Task> result = new ArrayList<>();

        // File belum ada (pertama kali aplikasi dijalankan) -> bukan error
        if (!Files.exists(path)) {
            return result;
        }

        String text = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
        List<List<String>> records = parseCsv(text);

        for (int i = 0; i < records.size(); i++) {
            List<String> row = records.get(i);

            if (i == 0 && !row.isEmpty() && row.get(0).equals("id")) {
                continue; // lewati header
            }
            if (row.size() == 1 && row.get(0).isEmpty()) {
                continue; // baris kosong
            }
            try {
                result.add(toTask(row));
            } catch (RuntimeException e) {
                // IllegalArgumentException mencakup NumberFormatException & Priority.valueOf gagal
                lastSkippedCount++;
                System.err.println("Baris data ke-" + (i + 1) + " dilewati (rusak): " + e.getMessage());
            }
        }
        if (lastSkippedCount > 0) {
            Files.copy(path, Paths.get(path.toString() + ".bak"), StandardCopyOption.REPLACE_EXISTING);
        }
        return result;
    }

    private Task toTask(List<String> row) {
<<<<<<< HEAD
        if (row.size() != COLUMN_COUNT && row.size() != MIN_COLUMN_COUNT) {
            throw new IllegalArgumentException("jumlah kolom " + row.size() + ", seharusnya " + COLUMN_COUNT);
=======
        if (row.size() != COLUMN_COUNT && row.size() != LEGACY_COLUMN_COUNT) {
            throw new IllegalArgumentException("jumlah kolom " + row.size() + ", seharusnya " + COLUMN_COUNT + " (atau " + LEGACY_COLUMN_COUNT + " untuk versi lama)");
>>>>>>> ad566ff (method restore)
        }
        int id = Integer.parseInt(row.get(0).trim());
        String title = row.get(1);
        String course = row.get(2);
        LocalDateTime deadline = LocalDateTime.parse(row.get(3).trim(), Task.DEADLINE_FORMATTER);
        Priority priority = Priority.valueOf(row.get(4).trim());
        boolean done = Boolean.parseBoolean(row.get(5).trim());
        String notes = row.get(6);
        List<SubTask> subs = (row.size() == COLUMN_COUNT) ? decodeSubTasks (row.get(7)) : new ArrayList<>();

<<<<<<< HEAD
        // restore(): id asli dipertahankan & deadline yang sudah lewat tetap bisa dimuat
        Task task = Task.restore(id, title, course, deadline, priority, notes);
        if (row.size() == COLUMN_COUNT) {
            decodeSubTasks(task, row.get(7));
        }
        task.setDone(done);
        return task;
=======
        return Task.restore(id, title, course, deadline, priority, done, notes, subs);
    }

    private List<SubTask> decodeSubTasks(String text) {
        List<SubTask> result = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            return result;
        }

        StringBuilder entry = new StringBuilder();
        for (int i = 0; i <= text.length(); i++) {
            boolean end = (i == text.length());
            char c = end ? ';' : text.charAt(i);

            if (!end && c == '\\' && i + 1 < text.length()) {
                entry.append(text.charAt(++i)); // karakter ter-escape dipakai apa adanya
            } else if (c == ';') {
                addSubTask(result, entry.toString());
                entry.setLength(0);
            } else {
                entry.append(c);
            }
        }
        return result;
    }

    private void addSubTask(List<SubTask> target, String entry) {
        if (entry.isEmpty()) return;
        char flag = entry.charAt(0);
        if (flag != '0' && flag != '1') {
            throw new IllegalArgumentException("format subtask salah: " + entry);
        }
        SubTask s = new SubTask(entry.substring(1)); // judul kosong -> InvalidTaskException
        s.setDone(flag == '1');
        target.add(s);
>>>>>>> ad566ff (method restore)
    }

    private List<List<String>> parseCsv(String text) {
        List<List<String>> records = new ArrayList<>();
        List<String> row = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        int len = text.length();

        for (int i = 0; i < len; i++) {
            char c = text.charAt(i);

            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < len && text.charAt(i + 1) == '"') {
                        field.append('"'); // "" -> "
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    field.append(c);
                }
            } else {
                if (c == '"') {
                    inQuotes = true;
                } else if (c == ',') {
                    row.add(field.toString());
                    field.setLength(0);
                } else if (c == '\n' || c == '\r') {
                    if (c == '\r' && i + 1 < len && text.charAt(i + 1) == '\n') {
                        i++; // CRLF dihitung satu baris baru
                    }
                    row.add(field.toString());
                    field.setLength(0);
                    records.add(row);
                    row = new ArrayList<>();
                } else {
                    field.append(c);
                }
            }
        }

        // Baris terakhir tanpa newline di ujung file
        if (field.length() > 0 || !row.isEmpty()) {
            row.add(field.toString());
            records.add(row);
        }
        return records;
    }
}