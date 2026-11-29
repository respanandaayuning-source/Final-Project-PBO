package todo.ui;

import java.time.LocalDate;
import java.util.function.Consumer;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.util.Duration;

/** Panel hijau gelap "Waktunya fokus" dengan timer pomodoro. Dibuat sekali supaya timer tetap jalan antar halaman. */
public class FocusPanel extends StackPane {
    private final FocusLog log;
    private final Runnable onLogged;
    private final Consumer<String> onFinishedMessage;

    private final Label timerLabel = Ui.serif("25:00", "timer");
    private final Label hint = Ui.label("Satu tugas. Satu langkah.", "s13", "focus-hint");
    private final Button startBtn;
    private final Timeline timeline;
    private final java.util.Map<Integer, Button> durationButtons = new java.util.HashMap<>();

    private int totalSeconds = 25 * 60;
    private int remaining = totalSeconds;
    private boolean running = false;

    public FocusPanel(FocusLog log, Runnable onLogged, Consumer<String> onFinishedMessage) {
        this.log = log;
        this.onLogged = onLogged;
        this.onFinishedMessage = onFinishedMessage;
        getStyleClass().add("focus-panel");
        setMinWidth(292);
        setPrefWidth(292);
        setMaxWidth(292);

        Label head = Ui.label("WAKTUNYA FOKUS", "s11", "dm-medium", "focus-head");
        Button more = Ui.iconButton(Icons.of("dots", 18, "#E6ECD9"), "icon-btn-ghost");
        ContextMenu menu = new ContextMenu();
        for (int m : new int[] {15, 25, 50}) {
            MenuItem item = new MenuItem("Fokus " + m + " menit");
            item.setOnAction(e -> setDuration(m));
            menu.getItems().add(item);
        }
        MenuItem reset = new MenuItem("Atur ulang");
        reset.setOnAction(e -> reset());
        menu.getItems().add(reset);
        more.setOnAction(e -> menu.show(more, javafx.geometry.Side.BOTTOM, 0, 0));
        VBox.setMargin(more, Insets.EMPTY);

        javafx.scene.layout.HBox top = Ui.row(0, head, Ui.grow(), more);
        top.setAlignment(Pos.CENTER_LEFT);

        timerLabel.getStyleClass().add("focus-timer");
        hint.getStyleClass().add("focus-hint");

        startBtn = Ui.button("Mulai fokus", Icons.of("play", 14, Ui.INK), "btn-yellow");
        startBtn.setMaxWidth(Double.MAX_VALUE);
        startBtn.setOnAction(e -> toggle());

        // pilihan durasi: tiga tombol kecil supaya tidak perlu membuka menu
        HBox durations = new HBox(8);
        for (int m : new int[] {15, 25, 50}) {
            Button b = new Button(m + " mnt");
            b.getStyleClass().add("dur-btn");
            b.setFocusTraversable(false);
            b.setOnAction(e -> setDuration(m));
            durationButtons.put(m, b);
            durations.getChildren().add(b);
        }

        VBox controls = new VBox(8, top, timerLabel, hint, durations, startBtn);
        controls.setPadding(new Insets(24));
        controls.setAlignment(Pos.TOP_LEFT);
        controls.setMaxHeight(Region.USE_PREF_SIZE);
        VBox.setMargin(durations, new Insets(6, 0, 4, 0));
        VBox.setMargin(startBtn, new Insets(6, 0, 0, 0));
        StackPane.setAlignment(controls, Pos.TOP_LEFT);

        // ilustrasi memenuhi seluruh panel (gambar aslinya 292x700), bagian bawah selalu terlihat
        Region image = Ui.coverImage("fokus-panel.png", 0.5, 1.0);
        Region shade = new Region();
        shade.getStyleClass().add("focus-shade");
        getChildren().addAll(image, shade, controls);
        Ui.roundClip(this, 28);

        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> tick()));
        timeline.setCycleCount(Timeline.INDEFINITE);
        render();
    }

    private void toggle() {
        if (running) {
            timeline.pause();
            running = false;
        } else {
            if (remaining <= 0) remaining = totalSeconds;
            timeline.play();
            running = true;
            hint.setText("Fokus berjalan. Kamu pasti bisa.");
        }
        render();
    }

    private void tick() {
        remaining--;
        if (remaining <= 0) {
            timeline.stop();
            running = false;
            int mins = totalSeconds / 60;
            log.add(LocalDate.now(), mins);
            remaining = totalSeconds;
            hint.setText("Sesi selesai. Tarik napas dulu.");
            onFinishedMessage.accept("Sesi fokus " + mins + " menit selesai.");
            onLogged.run();
        }
        render();
    }

    private void setDuration(int minutes) {
        reset();
        totalSeconds = minutes * 60;
        remaining = totalSeconds;
        render();
    }

    /** Menghentikan timer; menit yang sudah berjalan tetap dicatat. */
    private void reset() {
        timeline.stop();
        running = false;
        int elapsedMinutes = (totalSeconds - remaining) / 60;
        if (elapsedMinutes > 0) {
            log.add(LocalDate.now(), elapsedMinutes);
            onLogged.run();
        }
        remaining = totalSeconds;
        hint.setText("Satu tugas. Satu langkah.");
        render();
    }

    private void render() {
        timerLabel.setText(String.format("%02d:%02d", remaining / 60, remaining % 60));
        durationButtons.forEach((m, b) -> {
            b.getStyleClass().remove("dur-btn-active");
            if (m * 60 == totalSeconds) b.getStyleClass().add("dur-btn-active");
            b.setDisable(running);
        });
        if (running) {
            startBtn.setText("Jeda");
            startBtn.setGraphic(Icons.of("pause", 14, Ui.INK));
        } else {
            boolean midway = remaining < totalSeconds;
            startBtn.setText(midway ? "Lanjutkan" : "Mulai fokus");
            startBtn.setGraphic(Icons.of("play", 14, Ui.INK));
        }
    }
}
