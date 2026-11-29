package todo.ui;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;

import todo.model.Task;

/** Helper kecil untuk GUI: font, format tanggal Indonesia, pembuat label/chip/tombol. */
public final class Ui {
    private Ui() {}

    public static final String RES = "/todo/main/resources/";
    public static final String CSS = "/todo/ui/style.css";

    public static final String[] DAY_SHORT = {"Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"};
    public static final String[] DAY_FULL = {"Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"};
    public static final String[] MONTH_FULL = {"Januari", "Februari", "Maret", "April", "Mei", "Juni", "Juli",
            "Agustus", "September", "Oktober", "November", "Desember"};
    public static final String[] MONTH_SHORT = {"Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep",
            "Okt", "Nov", "Des"};

    // warna yang dipakai langsung di kode (ikon) - sama dengan token di style.css
    public static final String INK = "#283B29";
    public static final String MUTED = "#77806D";
    public static final String CARD = "#FFFFF9";
    public static final String SAGE = "#E6ECD9";
    public static final String DANGER = "#B5523B";

    // ---------- font ----------
    public static void loadFonts() {
        for (String f : new String[] {"DMSans-Regular", "DMSans-Medium", "DMSans-Bold", "Fraunces-Regular"}) {
            try (var in = Ui.class.getResourceAsStream(RES + "fonts/" + f + ".ttf")) {
                if (in == null || Font.loadFont(in, 12) == null) {
                    System.err.println("Font tidak bisa dimuat: " + f);
                }
            } catch (java.io.IOException e) {
                System.err.println("Font tidak bisa dimuat: " + f);
            }
        }
    }

    // ---------- format tanggal / teks ----------
    public static String dayName(LocalDate d) {
        return DAY_FULL[d.getDayOfWeek().getValue() - 1];
    }

    public static String time(LocalDateTime t) {
        return String.format("%02d.%02d", t.getHour(), t.getMinute());
    }

    public static String fullDate(LocalDate d) {
        return d.getDayOfMonth() + " " + MONTH_FULL[d.getMonthValue() - 1] + " " + d.getYear();
    }

    public static String shortDate(LocalDate d) {
        return d.getDayOfMonth() + " " + MONTH_SHORT[d.getMonthValue() - 1];
    }

    /** "Hari ini", "Besok", "Kemarin", atau "29 Nov". */
    public static String relativeDay(LocalDate d) {
        LocalDate today = LocalDate.now();
        if (d.equals(today)) return "Hari ini";
        if (d.equals(today.plusDays(1))) return "Besok";
        if (d.equals(today.minusDays(1))) return "Kemarin";
        return shortDate(d);
    }

    public static String schedule(Task t) {
        return relativeDay(t.getDeadline().toLocalDate()) + " · " + time(t.getDeadline());
    }

    public static String priorityText(todo.model.Priority p) {
        switch (p) {
            case HIGH: return "Tinggi";
            case LOW: return "Rendah";
            default: return "Sedang";
        }
    }

    /** Kelas CSS chip untuk tingkat prioritas. */
    public static String priorityChipClass(todo.model.Priority p) {
        switch (p) {
            case HIGH: return "chip-tinggi";
            case LOW: return "chip-rendah";
            default: return "chip-sedang";
        }
    }

    /** Akhiran kelas CSS untuk warna kartu: high / mid / low. */
    public static String prioritySuffix(todo.model.Priority p) {
        switch (p) {
            case HIGH: return "high";
            case LOW: return "low";
            default: return "mid";
        }
    }

    public static String statusText(todo.model.Status s) {
        switch (s) {
            case DONE: return "Selesai";
            case IN_PROGRESS: return "Dikerjakan";
            case OVERDUE: return "Terlambat";
            default: return "Rencana";
        }
    }

    public static String statusChipClass(todo.model.Status s) {
        switch (s) {
            case DONE: return "chip-selesai";
            case IN_PROGRESS: return "chip-dikerjakan";
            case OVERDUE: return "chip-late";
            default: return "chip-rencana";
        }
    }

    public static String decimal(double v) {
        return String.format(Locale.GERMANY, "%.1f", v); // koma desimal: 12,5
    }

    // ---------- pembuat node ----------
    public static Label label(String text, String... styleClasses) {
        Label l = new Label(text);
        l.getStyleClass().addAll(styleClasses);
        return l;
    }

    /** Teks berfont Fraunces (judul). sizeClass mis. "page-title", "section-title". */
    public static Label serif(String text, String sizeClass) {
        return label(text, "fraunces", sizeClass);
    }

    public static Label chip(String text, String chipClass) {
        Label l = label(text, "chip", chipClass);
        l.setMinWidth(Region.USE_PREF_SIZE);
        return l;
    }

    public static Region grow() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        javafx.scene.layout.VBox.setVgrow(r, Priority.ALWAYS);
        return r;
    }

    /** Tombol dengan ikon opsional di kiri teks. */
    public static Button button(String text, Node icon, String styleClass) {
        Button b = new Button(text);
        b.getStyleClass().add(styleClass);
        if (icon != null) {
            b.setGraphic(icon);
            b.setGraphicTextGap(8);
        }
        b.setFocusTraversable(false);
        return b;
    }

    public static Button iconButton(Node icon, String... extraClasses) {
        Button b = new Button();
        b.setGraphic(icon);
        b.getStyleClass().add("icon-btn");
        b.getStyleClass().addAll(extraClasses);
        b.setFocusTraversable(false);
        return b;
    }

    /** Memotong isi region dengan sudut membulat (supaya gambar tidak keluar dari kartu). */
    public static void roundClip(Region r, double radius) {
        Rectangle clip = new Rectangle();
        clip.setArcWidth(radius * 2);
        clip.setArcHeight(radius * 2);
        clip.widthProperty().bind(r.widthProperty());
        clip.heightProperty().bind(r.heightProperty());
        r.setClip(clip);
    }

    /** Region berlatar gambar mode "cover" (memenuhi area, dipotong tengah). */
    public static Region coverImage(String resourceName) {
        return coverImage(resourceName, 0.5, 0.5);
    }

    /** Sama seperti di atas, dengan titik fokus gambar (0..1; y=1 berarti bagian bawah gambar diutamakan). */
    public static Region coverImage(String resourceName, double posX, double posY) {
        Region r = new Region();
        java.net.URL url = Ui.class.getResource(RES + "images/" + resourceName);
        if (url != null) {
            Image img = new Image(url.toExternalForm());
            r.setBackground(new Background(new BackgroundImage(img, BackgroundRepeat.NO_REPEAT,
                    BackgroundRepeat.NO_REPEAT,
                    new BackgroundPosition(javafx.geometry.Side.LEFT, posX, true, javafx.geometry.Side.TOP, posY, true),
                    new BackgroundSize(1, 1, true, true, false, true))));
        }
        return r;
    }

    public static HBox row(double spacing, Node... children) {
        HBox h = new HBox(spacing, children);
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }
}
