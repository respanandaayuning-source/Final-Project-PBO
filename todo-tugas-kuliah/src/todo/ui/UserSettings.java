package todo.ui;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/** Pengaturan pengguna yang disimpan di data/pengaturan.properties (sekarang: nama). */
public final class UserSettings {
    private UserSettings() {}

    private static final Path FILE = Paths.get("data/pengaturan.properties");
    private static final String DEFAULT_NAME = "User";
    private static final int MAX_LENGTH = 24;
    private static String name = DEFAULT_NAME;
    private static boolean loaded = false;

    public static String getName() {
        load();
        return name;
    }

    /** Mengubah nama dan langsung menyimpannya. Nama kosong diabaikan. */
    public static void setName(String newName) {
        load();
        if (newName == null || newName.isBlank()) return;
        name = newName.trim();
        if (name.length() > MAX_LENGTH) name = name.substring(0, MAX_LENGTH);
        save();
    }

    private static void load() {
        if (loaded) return;
        loaded = true;
        if (!Files.exists(FILE)) return;
        try (InputStream in = Files.newInputStream(FILE)) {
            Properties p = new Properties();
            p.load(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8));
            String n = p.getProperty("nama");
            if (n != null && !n.isBlank()) name = n.trim();
        } catch (IOException e) {
            System.err.println("Gagal memuat pengaturan: " + e.getMessage());
        }
    }

    private static void save() {
        try {
            Path parent = FILE.toAbsolutePath().getParent();
            if (parent != null) Files.createDirectories(parent);
            Properties p = new Properties();
            p.setProperty("nama", name);
            try (OutputStream out = Files.newOutputStream(FILE)) {
                p.store(new java.io.OutputStreamWriter(out, java.nio.charset.StandardCharsets.UTF_8), "Pengaturan Todolist");
            }
        } catch (IOException e) {
            System.err.println("Gagal menyimpan pengaturan: " + e.getMessage());
        }
    }
}