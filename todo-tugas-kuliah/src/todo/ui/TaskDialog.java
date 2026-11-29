package todo.ui;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import todo.exception.InvalidTaskException;
import todo.model.SubTask;
import todo.model.Task;

/** Form modal "Tambah tugas" / "Ubah tugas" lengkap dengan subtugas. */
public class TaskDialog {
    private static final Pattern TIME = Pattern.compile("^\\s*(\\d{1,2})\\s*[.:]\\s*(\\d{2})\\s*$");

    /** Satu baris subtugas di form; original == null berarti subtugas baru. */
    private static class SubRow {
        final SubTask original;
        final CheckBox box = new CheckBox();
        final TextField field = new TextField();
        final HBox node = new HBox(10);

        SubRow(SubTask original, String title, boolean done) {
            this.original = original;
            box.setSelected(done);
            field.setText(title);
            field.setPromptText("Nama subtugas");
            field.getStyleClass().add("subtask-field");
            HBox.setHgrow(field, Priority.ALWAYS);
            node.setAlignment(Pos.CENTER_LEFT);
            node.getStyleClass().add("subtask-row");
        }
    }

    private final AppContext ctx;
    private final Task editing;           // null = tambah baru
    private final Runnable onClose;

    private final VBox card = new VBox(14);
    private final TextField nameField = new TextField();
    private final ComboBox<String> categoryBox = new ComboBox<>();
    private final ComboBox<todo.model.Priority> priorityBox = new ComboBox<>();
    private final DatePicker datePicker = new DatePicker();
    private final ComboBox<String> timeBox = new ComboBox<>();
    private final TextArea notesArea = new TextArea();
    private final VBox subList = new VBox(8);
    private final List<SubRow> subRows = new ArrayList<>();
    private final Label summary = Ui.label("", "s12", "muted");
    private final Label subCount = Ui.label("", "s12", "muted");
    private final Label error = Ui.label("", "s12", "error-text");

    public TaskDialog(AppContext ctx, Task editing, LocalDate presetDate, Runnable onClose) {
        this.ctx = ctx;
        this.editing = editing;
        this.onClose = onClose;
        build(presetDate);
    }

    public Node view() {
        return card;
    }

    // ------------------------------------------------------------ susunan form
    private void build(LocalDate presetDate) {
        card.getStyleClass().add("dialog-card");
        card.setPrefWidth(588);
        card.setMaxWidth(588);
        card.setMaxHeight(Region.USE_PREF_SIZE);

        // judul
        Label title = Ui.serif(editing == null ? "Tambah tugas" : "Ubah tugas", "modal-title");
        Label sub = Ui.label("Satu tugas utama, beberapa langkah kecil.", "s13", "muted");
        Button close = Ui.iconButton(Icons.of("close", 18, Ui.INK));
        close.setOnAction(e -> onClose.run());
        HBox head = new HBox(new VBox(4, title, sub), Ui.grow(), close);
        head.setAlignment(Pos.TOP_LEFT);

        // nama
        nameField.getStyleClass().add("todo-field");
        nameField.setPromptText("Contoh: Menyelesaikan laporan praktikum");

        // kategori + prioritas
        categoryBox.setEditable(true);
        categoryBox.getStyleClass().add("todo-combo");
        categoryBox.setMaxWidth(Double.MAX_VALUE);
        List<String> courses = new ArrayList<>(ctx.manager().getAllCourses());
        if (!courses.contains("Personal")) courses.add("Personal");
        categoryBox.setItems(FXCollections.observableArrayList(courses));

        priorityBox.getStyleClass().add("todo-combo");
        priorityBox.setMaxWidth(Double.MAX_VALUE);
        priorityBox.setItems(FXCollections.observableArrayList(todo.model.Priority.values()));
        priorityBox.setConverter(new StringConverter<todo.model.Priority>() {
            @Override public String toString(todo.model.Priority p) { return p == null ? "" : Ui.priorityText(p); }
            @Override public todo.model.Priority fromString(String s) { return null; }
        });

        // tanggal + jam
        datePicker.getStyleClass().add("todo-combo");
        datePicker.setMaxWidth(Double.MAX_VALUE);
        datePicker.setEditable(false);
        datePicker.setConverter(new StringConverter<LocalDate>() {
            @Override public String toString(LocalDate d) { return d == null ? "" : Ui.fullDate(d); }
            @Override public LocalDate fromString(String s) { return null; }
        });
        timeBox.setEditable(true);
        timeBox.getStyleClass().add("todo-combo");
        timeBox.setMaxWidth(Double.MAX_VALUE);
        List<String> slots = new ArrayList<>();
        for (int h = 0; h < 24; h++) {
            slots.add(String.format("%02d.00", h));
            slots.add(String.format("%02d.30", h));
        }
        timeBox.setItems(FXCollections.observableArrayList(slots));

        // catatan
        notesArea.getStyleClass().add("todo-field");
        notesArea.setPrefRowCount(2);
        notesArea.setWrapText(true);
        notesArea.setPromptText("Tulis catatan singkat (boleh dikosongkan)");

        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(6);
        for (int i = 0; i < 2; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(50);
            grid.getColumnConstraints().add(cc);
        }
        grid.add(fieldLabel("Kategori", null), 0, 0);
        grid.add(fieldLabel("Prioritas", null), 1, 0);
        grid.add(categoryBox, 0, 1);
        grid.add(priorityBox, 1, 1);
        grid.add(fieldLabel("Tanggal", null), 0, 2);
        grid.add(fieldLabel("Jam", null), 1, 2);
        grid.add(datePicker, 0, 3);
        grid.add(timeBox, 1, 3);
        GridPane.setMargin(grid.getChildren().get(4), new Insets(8, 0, 0, 0));
        GridPane.setMargin(grid.getChildren().get(5), new Insets(8, 0, 0, 0));

        // subtugas
        Label subTitle = Ui.label("Subtugas", "s14", "dm-medium");
        Label optional = Ui.label("Opsional", "s11", "dm-medium", "opt-badge");
        HBox subHead = Ui.row(10, subTitle, optional, Ui.grow(), subCount);
        Label help = Ui.label("Pecah tugas utama menjadi langkah kecil. Bagian ini boleh dikosongkan.", "s12", "muted");
        Button addSub = Ui.button("Tambah subtugas", Icons.of("plus", 14, Ui.INK), "btn-sage-sm");
        addSub.setOnAction(e -> { SubRow r = addRow(null, "", false); r.field.requestFocus(); });

        ScrollPane subScroll = new ScrollPane(subList);
        subScroll.setFitToWidth(true);
        subScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        subScroll.setMaxHeight(190);
        subScroll.prefViewportHeightProperty().bind(subList.heightProperty());
        subScroll.setMinHeight(Region.USE_PREF_SIZE);
        subScroll.getStyleClass().add("clear-scroll");

        Region sep = new Region();
        sep.getStyleClass().add("hline");

        // footer
        Button cancel = Ui.button("Batal", null, "btn-secondary");
        cancel.setOnAction(e -> onClose.run());
        Button save = Ui.button(editing == null ? "Tambah tugas" : "Simpan", null, "btn-primary");
        save.setOnAction(e -> submit());
        save.setDefaultButton(false);
        Label status = Ui.label(editing == null ? "Status awal: Rencana" : "Status: " + Ui.statusText(editing.getStatus()),
                "s11", "muted");
        HBox foot = new HBox(12, new VBox(4, summary, status), Ui.grow(), cancel, save);
        foot.setAlignment(Pos.CENTER_LEFT);

        error.setWrapText(true);
        error.setManaged(false);
        error.setVisible(false);

        card.getChildren().addAll(head, fieldLabel("Nama tugas", "*"), nameField, grid,
                fieldLabel("Catatan", "Opsional"), notesArea,
                subHead, help, subScroll, addSub, sep, error, foot);
        card.setPadding(new Insets(32));

        fill(presetDate);
        nameField.setOnAction(e -> submit());
        javafx.application.Platform.runLater(nameField::requestFocus);
    }

    private HBox fieldLabel(String text, String extra) {
        HBox h = Ui.row(8, Ui.label(text, "s13", "dm-medium"));
        if (extra != null) {
            h.getChildren().add(extra.equals("*") ? Ui.label("*", "s13", "error-text") : Ui.label(extra, "s11", "muted"));
        }
        return h;
    }

    private SubRow addRow(SubTask original, String title, boolean done) {
        SubRow row = new SubRow(original, title, done);
        Button remove = Ui.iconButton(Icons.of("close", 14, Ui.MUTED), "icon-btn-ghost");
        remove.setOnAction(e -> {
            subRows.remove(row);
            subList.getChildren().remove(row.node);
            updateSummary();
        });
        row.node.getChildren().addAll(row.box, row.field, remove);
        row.field.textProperty().addListener((o, a, b) -> updateSummary());
        subRows.add(row);
        subList.getChildren().add(row.node);
        updateSummary();
        return row;
    }

    private void updateSummary() {
        long n = subRows.stream().filter(r -> !r.field.getText().isBlank()).count();
        summary.setText("1 tugas utama · " + n + " subtugas");
        subCount.setText(n + " subtugas");
    }

    /** Mengisi form dari tugas yang diedit atau dengan nilai awal. */
    private void fill(LocalDate presetDate) {
        if (editing == null) {
            categoryBox.getEditor().setText(ctx.manager().getAllCourses().isEmpty() ? "Personal"
                    : ctx.manager().getAllCourses().get(0));
            priorityBox.setValue(todo.model.Priority.MEDIUM);
            datePicker.setValue(presetDate != null ? presetDate : LocalDate.now());
            LocalTime t = LocalTime.now().plusHours(1).withMinute(0).withSecond(0).withNano(0);
            if (!(presetDate == null || presetDate.equals(LocalDate.now())) || t.isBefore(LocalTime.of(1, 0))) {
                t = LocalTime.of(9, 0);
            }
            timeBox.getEditor().setText(String.format("%02d.%02d", t.getHour(), t.getMinute()));
        } else {
            nameField.setText(editing.getTitle());
            categoryBox.getEditor().setText(editing.getCourse());
            priorityBox.setValue(editing.getPriority());
            datePicker.setValue(editing.getDeadline().toLocalDate());
            timeBox.getEditor().setText(Ui.time(editing.getDeadline()));
            notesArea.setText(editing.getNotes());
            for (SubTask st : editing.getSubTasks()) {
                addRow(st, st.getTitle(), st.isDone());
            }
        }
        updateSummary();
    }

    // ------------------------------------------------------------ simpan
    private void showError(String msg) {
        error.setText(msg);
        error.setManaged(true);
        error.setVisible(true);
    }

    private LocalDateTime readDeadline() {
        LocalDate date = datePicker.getValue();
        if (date == null) throw new InvalidTaskException("Tanggal belum dipilih.");
        Matcher m = TIME.matcher(timeBox.getEditor().getText() == null ? "" : timeBox.getEditor().getText());
        if (!m.matches()) throw new InvalidTaskException("Format jam tidak valid. Contoh: 09.00");
        int h = Integer.parseInt(m.group(1));
        int min = Integer.parseInt(m.group(2));
        if (h > 23 || min > 59) throw new InvalidTaskException("Format jam tidak valid. Contoh: 09.00");
        return LocalDateTime.of(date, LocalTime.of(h, min));
    }

    private void submit() {
        try {
            String title = nameField.getText() == null ? "" : nameField.getText().trim();
            String course = categoryBox.getEditor().getText() == null ? "" : categoryBox.getEditor().getText().trim();
            todo.model.Priority prio = priorityBox.getValue() == null ? todo.model.Priority.MEDIUM : priorityBox.getValue();
            LocalDateTime deadline = readDeadline();
            String notes = notesArea.getText() == null ? "" : notesArea.getText();

            if (editing == null) {
                Task t = ctx.manager().addTask(title, course, deadline, prio, notes);
                for (SubRow r : subRows) {
                    String st = r.field.getText().trim();
                    if (!st.isEmpty()) {
                        ctx.manager().addSubTask(t.getId(), st);
                    }
                }
                // centang subtugas yang sudah dicentang di form (indeks mengikuti urutan penambahan)
                int idx = 0;
                for (SubRow r : subRows) {
                    if (r.field.getText().trim().isEmpty()) continue;
                    if (r.box.isSelected()) ctx.manager().toggleSubTaskDone(t.getId(), idx);
                    idx++;
                }
                ctx.toast("Tugas ditambahkan.");
            } else {
                saveEdit(title, course, deadline, prio, notes);
                ctx.toast("Perubahan disimpan.");
            }
            onClose.run();
            ctx.changed();
        } catch (InvalidTaskException ex) {
            showError(ex.getMessage());
        } catch (RuntimeException ex) {
            showError("Gagal menyimpan: " + ex.getMessage());
        }
    }

    /** Mencocokkan daftar subtugas di form dengan subtugas milik Task, lewat method TaskManager. */
    private void saveEdit(String title, String course, LocalDateTime deadline, todo.model.Priority prio, String notes) {
        int id = editing.getId();

        // validasi awal supaya tidak ada perubahan setengah jalan kalau input salah
        if (title.isBlank()) throw new InvalidTaskException("Judul tidak boleh kosong");
        if (!deadline.equals(editing.getDeadline()) && deadline.isBefore(LocalDateTime.now())) {
            throw new InvalidTaskException("Deadline tidak boleh kosong atau sudah lewat");
        }

        // 1) validasi dulu lewat updateTask (melempar InvalidTaskException jika judul/deadline salah)
        ctx.manager().updateTask(id, title, course, deadline, prio, notes, editing.isDone());

        // 2) hapus subtugas lama yang dibuang di form (dari indeks terbesar)
        List<SubTask> current = new ArrayList<>(editing.getSubTasks());
        for (int i = current.size() - 1; i >= 0; i--) {
            SubTask st = current.get(i);
            boolean kept = subRows.stream().anyMatch(r -> r.original == st && !r.field.getText().isBlank());
            if (!kept) ctx.manager().deleteSubTask(id, i);
        }
        // 3) ubah judul / status subtugas lama
        List<SubTask> remaining = new ArrayList<>(editing.getSubTasks());
        for (int i = 0; i < remaining.size(); i++) {
            SubTask st = remaining.get(i);
            for (SubRow r : subRows) {
                if (r.original != st) continue;
                String newTitle = r.field.getText().trim();
                if (!newTitle.equals(st.getTitle())) st.setTitle(newTitle);
                if (r.box.isSelected() != st.isDone()) ctx.manager().toggleSubTaskDone(id, i);
            }
        }
        // 4) tambah subtugas baru
        for (SubRow r : subRows) {
            String st = r.field.getText().trim();
            if (r.original == null && !st.isEmpty()) {
                ctx.manager().addSubTask(id, st);
                if (r.box.isSelected()) {
                    ctx.manager().toggleSubTaskDone(id, editing.getSubTasks().size() - 1);
                }
            }
        }
        ctx.manager().save();
    }
}
