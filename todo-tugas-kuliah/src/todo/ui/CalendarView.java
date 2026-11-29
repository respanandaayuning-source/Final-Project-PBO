package todo.ui;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import todo.model.Status;
import todo.model.Task;

/** Halaman "Kalender": satu minggu, tujuh kolom hari. */
public class CalendarView implements Refreshable {
    private final AppContext ctx;
    private final VBox root = new VBox(24);
    private LocalDate weekStart = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

    public CalendarView(AppContext ctx) {
        this.ctx = ctx;
        refresh();
    }

    @Override
    public Node view() {
        return root;
    }

    @Override
    public void refresh() {
        LocalDate today = LocalDate.now();
        LocalDate weekEnd = weekStart.plusDays(6);

        // ---- judul + tombol tambah
        Button add = Ui.button("Tambah tugas", Icons.of("plus", 16, Ui.CARD), "btn-primary");
        add.setOnAction(e -> ctx.openAdd(today));
        HBox titleRow = Ui.row(0, Ui.serif("Kalender", "page-title"), Ui.grow(), add);

        // ---- rentang minggu + navigasi
        String range = weekStart.getMonthValue() == weekEnd.getMonthValue()
                ? weekStart.getDayOfMonth() + " – " + Ui.fullDate(weekEnd)
                : Ui.shortDate(weekStart) + " – " + Ui.fullDate(weekEnd);
        Button thisWeek = Ui.button("Minggu ini", null, "btn-white");
        thisWeek.setOnAction(e -> {
            weekStart = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            refresh();
        });
        Button prev = Ui.iconButton(Icons.of("left", 18, Ui.INK), "icon-btn-white");
        Button next = Ui.iconButton(Icons.of("right", 18, Ui.INK), "icon-btn-white");
        prev.setOnAction(e -> { weekStart = weekStart.minusWeeks(1); refresh(); });
        next.setOnAction(e -> { weekStart = weekStart.plusWeeks(1); refresh(); });
        HBox rangeRow = Ui.row(8, Ui.serif(range, "range-title"), Ui.grow(), thisWeek, prev, next);

        // ---- tujuh kolom
        List<Task> all = ctx.manager().getAll();
        HBox columns = new HBox(14);
        VBox.setVgrow(columns, Priority.ALWAYS);
        for (int i = 0; i < 7; i++) {
            LocalDate day = weekStart.plusDays(i);
            List<Task> tasks = all.stream().filter(t -> t.getDeadline().toLocalDate().equals(day))
                    .sorted(Comparator.comparing(Task::getDeadline)).collect(Collectors.toList());
            Node col = dayColumn(day, tasks, day.equals(today));
            HBox.setHgrow(col, Priority.ALWAYS);
            columns.getChildren().add(col);
        }

        // ---- ringkasan bawah
        List<Task> week = all.stream().filter(t -> {
            LocalDate d = t.getDeadline().toLocalDate();
            return !d.isBefore(weekStart) && !d.isAfter(weekEnd);
        }).collect(Collectors.toList());
        long done = week.stream().filter(Task::isDone).count();
        ProgressBar pb = new ProgressBar(week.isEmpty() ? 0 : (double) done / week.size());
        pb.setPrefWidth(96);
        pb.setMinWidth(96);
        HBox summary = Ui.row(16,
                Ui.label(week.size() + " tugas minggu ini", "s13", "dm-medium"),
                Ui.label(done + " selesai · " + (week.size() - done) + " aktif", "s12", "muted"),
                pb, Ui.grow(),
                Ui.label("Satu tugas. Satu langkah. Kamu sudah mulai.", "s12", "muted"));

        root.getChildren().setAll(titleRow, rangeRow, columns, summary);
    }

    private Node dayColumn(LocalDate day, List<Task> tasks, boolean isToday) {
        int dow = day.getDayOfWeek().getValue() - 1;
        Label name = Ui.label(Ui.DAY_FULL[dow], "s14", "dm-medium");
        Label count = Ui.label(String.valueOf(tasks.size()), "s11", "dm-medium", "count-badge");
        if (isToday) count.getStyleClass().add("count-badge-dark");
        HBox top = Ui.row(8, name, Ui.grow(), count);

        Label number = Ui.serif(String.valueOf(day.getDayOfMonth()), "day-number");
        Label mon = Ui.label(Ui.MONTH_SHORT[day.getMonthValue() - 1], "s12", "muted");
        HBox dateRow = Ui.row(6, number, mon);
        dateRow.setAlignment(Pos.BOTTOM_LEFT);
        if (isToday) {
            dateRow.getChildren().add(Ui.label("Hari ini", "s11", "dm-medium", "today-pill"));
        }
        VBox header = new VBox(2, top, dateRow);
        header.getStyleClass().add("day-header");
        if (isToday) header.getStyleClass().add("day-header-today");

        VBox list = new VBox(10);
        list.setPadding(new Insets(12, 12, 8, 12));
        if (tasks.isEmpty()) {
            VBox empty = new VBox(6, Icons.of("calendar", 30, "#8FA07F"),
                    Ui.label("Ruang untuk jeda", "s13", "dm-medium"),
                    Ui.label("Belum ada tugas.\nNikmati waktu luangmu.", "s11", "muted"));
            empty.setPadding(new Insets(40, 4, 0, 4));
            empty.setAlignment(Pos.TOP_CENTER);
            list.getChildren().add(empty);
        }
        for (Task t : tasks) {
            list.getChildren().add(taskCard(t));
        }
        ScrollPane scroll = new ScrollPane(list);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("clear-scroll");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        Button add = Ui.button("Tambah tugas", Icons.of("plus", 14, Ui.MUTED), "btn-ghost");
        add.setMaxWidth(Double.MAX_VALUE);
        add.setOnAction(e -> ctx.openAdd(day));

        VBox col = new VBox(header, scroll, add);
        col.getStyleClass().add("day-col");
        if (isToday) col.getStyleClass().add("day-col-today");
        col.setMinWidth(120);
        col.setPrefWidth(10);
        col.setMinHeight(480);
        Ui.roundClip(col, 20);
        return col;
    }

    private Node taskCard(Task t) {
        Label title = Ui.label(t.getTitle(), "s13", "dm-medium");
        title.setWrapText(true);
        title.setMinHeight(Region.USE_PREF_SIZE);
        if (t.isDone()) title.getStyleClass().add("task-done");
        HBox clock = Ui.row(6, Icons.of("clock", 13, Ui.MUTED), Ui.label(Ui.time(t.getDeadline()), "s11", "muted"));
        Status st = t.getStatus();
        Label course = Ui.label(t.getCourse().isEmpty() ? "\u2013" : t.getCourse(), "s11", "muted");
        course.setMaxWidth(Double.MAX_VALUE);
        Label statusChip = Ui.chip(Ui.statusText(st), Ui.statusChipClass(st));
        Label prioChip = Ui.chip(Ui.priorityText(t.getPriority()), Ui.priorityChipClass(t.getPriority()));
        // chip ditaruh di baris sendiri supaya kartu tidak pernah lebih lebar dari kolom tanggal
        javafx.scene.layout.FlowPane chips = new javafx.scene.layout.FlowPane(6, 6, statusChip, prioChip);

        VBox card = new VBox(8, title, clock, course, chips);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setMinWidth(0);
        card.getStyleClass().addAll("day-task", "day-task-" + st.name().toLowerCase());
        card.setCursor(javafx.scene.Cursor.HAND);
        card.setOnMouseClicked(e -> ctx.openEdit(t));
        return card;
    }
}
