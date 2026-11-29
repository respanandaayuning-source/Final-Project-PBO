package todo.ui;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Catatan menit fokus per hari (data/fokus.csv), dipakai kartu statistik "Waktu fokus". */
public class FocusLog {
    private final Path path;
    private final Map<LocalDate, Integer> minutes = new TreeMap<>();

    public FocusLog(String filePath) {
        this.path = Paths.get(filePath);
        load();
    }

    private void load() {
        if (!Files.exists(path)) return;
        try {
            for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
                String[] p = line.split(",");
                if (p.length != 2) continue;
                try {
                    minutes.put(LocalDate.parse(p[0].trim()), Integer.parseInt(p[1].trim()));
                } catch (RuntimeException ignored) {
                    // baris rusak dilewati
                }
            }
        } catch (IOException e) {
            System.err.println("Gagal memuat catatan fokus: " + e.getMessage());
        }
    }

    public void add(LocalDate day, int mins) {
        if (mins <= 0) return;
        minutes.merge(day, mins, Integer::sum);
        save();
    }

    public int minutesOn(LocalDate day) {
        return minutes.getOrDefault(day, 0);
    }

    /** Total menit pada 7 hari mulai weekStart. */
    public int minutesInWeek(LocalDate weekStart) {
        int sum = 0;
        for (int i = 0; i < 7; i++) {
            sum += minutesOn(weekStart.plusDays(i));
        }
        return sum;
    }

    private void save() {
        List<String> lines = new ArrayList<>();
        minutes.forEach((d, m) -> lines.add(d + "," + m));
        try {
            Path parent = path.toAbsolutePath().getParent();
            if (parent != null) Files.createDirectories(parent);
            Files.write(path, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Gagal menyimpan catatan fokus: " + e.getMessage());
        }
    }
}
