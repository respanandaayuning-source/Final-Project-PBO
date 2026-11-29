package todo.ui;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import todo.model.Status;
import todo.model.Task;

/** Halaman "Semua tugas": tampilan papan (kanban per status) atau daftar (tabel). */
public class TasksView implements Refreshable {
    private enum Mode { BOARD, LIST }

    private final AppContext ctx;
    private final VBox root = new VBox(20);

    private Mode mode = Mode.BOARD;
    private String category = null;      // null = semua kategori
    private boolean sortByPriority = false;

    public TasksView(AppContext ctx) {
        this.ctx = ctx;
        refresh();
    }

    @Override
    public Node view() {
        return root;
    }

    // ------------------------------------------------------------ data
    /** Daftar tugas setelah pencarian, filter kategori, dan urutan diterapkan (memakai method TaskManager). */
    private List<Task> visibleTasks() {
        List<Task> ordered = sortByPriority ? ctx.manager().sortByPriority() : ctx.manager().sortByDeadline();
        String q = ctx.query();
        if (!q.isBlank()) {
            Set<Task> hit = Collections.newSetFromMap(new IdentityHashMap<>());
            hit.addAll(ctx.manager().search(q));
            ordered.removeIf(t -> !hit.contains(t));
        }
        if (category != null) {
            Set<Task> hit = Collections.newSetFromMap(new IdentityHashMap<>());
            hit.addAll(ctx.manager().filterByCourse(category));
            ordered.removeIf(t -> !hit.contains(t));
        }
        return ordered;
    }

    // ------------------------------------------------------------ tampilan
    @Override
    public void refresh() {
        // kategori yang sudah tidak ada lagi (mis. tugasnya dihapus) dikembalikan ke "semua"
        if (category != null && ctx.manager().getAllCourses().stream().noneMatch(c -> c.equalsIgnoreCase(category))) {
            category = null;
        }
        List<Task> tasks = visibleTasks();

        StackPane banner = new StackPane(Ui.coverImage("banner-serangga.png"));
        banner.setMinHeight(120);
        banner.setPrefHeight(120);
        banner.setMaxHeight(120);
        Ui.roundClip(banner, 14);

        root.getChildren().setAll(banner, toolbar(), mode == Mode.BOARD ? board(tasks) : list(tasks));
    }

    private Node toolbar() {
        Button boardBtn = Ui.button("Papan", Icons.of("board", 16, mode == Mode.BOARD ? Ui.CARD : Ui.MUTED), "seg-btn");
        Button listBtn = Ui.button("Daftar", Icons.of("list", 16, mode == Mode.LIST ? Ui.CARD : Ui.MUTED), "seg-btn");
        (mode == Mode.BOARD ? boardBtn : listBtn).getStyleClass().add("seg-btn-active");
        boardBtn.setOnAction(e -> { mode = Mode.BOARD; refresh(); });
        listBtn.setOnAction(e -> { mode = Mode.LIST; refresh(); });
        HBox seg = Ui.row(0, boardBtn, listBtn);
        seg.getStyleClass().add("seg");

        // filter kategori
        Button cat = Ui.button(category == null ? "Semua kategori" : category, Icons.of("filter", 16, Ui.INK), "btn-white");
        ContextMenu catMenu = new ContextMenu();
        MenuItem allItem = new MenuItem("Semua kategori");
        allItem.setOnAction(e -> { category = null; refresh(); });
        catMenu.getItems().add(allItem);
        for (String c : ctx.manager().getAllCourses()) {
            MenuItem mi = new MenuItem(c);
            mi.setOnAction(e -> { category = c; refresh(); });
            catMenu.getItems().add(mi);
        }
        cat.setOnAction(e -> catMenu.show(cat, Side.BOTTOM, 0, 4));

        // urutan
        Button sort = Ui.button(sortByPriority ? "Prioritas tertinggi" : "Tanggal terdekat",
                Icons.of("sort", 16, Ui.INK), "btn-white");
        ContextMenu sortMenu = new ContextMenu();
        MenuItem byDate = new MenuItem("Tanggal terdekat");
        byDate.setOnAction(e -> { sortByPriority = false; refresh(); });
        MenuItem byPrio = new MenuItem("Prioritas tertinggi");
        byPrio.setOnAction(e -> { sortByPriority = true; refresh(); });
        sortMenu.getItems().addAll(byDate, byPrio);
        sort.setOnAction(e -> sortMenu.show(sort, Side.BOTTOM, 0, 4));

        Button add = Ui.button("Tambah tugas", Icons.of("plus", 16, Ui.CARD), "btn-primary");
        add.setOnAction(e -> ctx.openAdd(null));

        HBox bar = Ui.row(12, seg, cat, sort);
        if (!ctx.query().isBlank()) {
            Button clear = Ui.button("Hasil untuk “" + ctx.query() + "”", Icons.of("close", 14, Ui.INK), "btn-sage");
            clear.setContentDisplay(javafx.scene.control.ContentDisplay.RIGHT);
            clear.setOnAction(e -> ctx.clearQuery());
            bar.getChildren().add(clear);
        }
        bar.getChildren().addAll(Ui.grow(), add);
        return bar;
    }

    // ------------------------------------------------------------ papan
    private Node board(List<Task> tasks) {
        HBox cols = new HBox(16);
        cols.setAlignment(Pos.TOP_LEFT);
        Status[] order = {Status.NOT_STARTED, Status.IN_PROGRESS, Status.OVERDUE, Status.DONE};
        String[] names = {"Rencana", "Dikerjakan", "Terlambat", "Selesai"};
        String[] styles = {"rencana", "dikerjakan", "terlambat", "selesai"};
        for (int i = 0; i < order.length; i++) {
            Status st = order[i];
            List<Task> inCol = tasks.stream().filter(t -> t.getStatus() == st).collect(Collectors.toList());

            Region dot = new Region();
            dot.getStyleClass().addAll("col-dot", "col-dot-" + styles[i]);
            dot.setMinSize(8, 8);
            dot.setMaxSize(8, 8);
            Label count = Ui.label(String.valueOf(inCol.size()), "s12", "dm-medium", "count-badge");
            Button more = Ui.iconButton(Icons.of("dots", 18, Ui.MUTED), "icon-btn-ghost");
            HBox head = Ui.row(10, dot, Ui.label(names[i], "s16", "dm-bold"), Ui.grow(), count, more);
            ContextMenu menu = new ContextMenu();
            MenuItem addHere = new MenuItem("Tambah tugas");
            addHere.setOnAction(e -> ctx.openAdd(null));
            menu.getItems().add(addHere);
            more.setOnAction(e -> menu.show(more, Side.BOTTOM, 0, 0));

            VBox body = new VBox(12);
            body.getChildren().add(head);
            for (Task t : inCol) {
                body.getChildren().add(boardCard(t));
            }
            if (inCol.isEmpty()) {
                body.getChildren().add(Ui.label("Belum ada tugas di sini.", "s12", "muted"));
            }
            Button add = Ui.button("Tambah tugas", Icons.of("plus", 14, Ui.MUTED), "btn-ghost");
            add.setOnAction(e -> ctx.openAdd(null));
            body.getChildren().add(add);

            body.getStyleClass().addAll("board-col", "board-col-" + styles[i]);
            body.setPrefWidth(10);
            body.setMinWidth(200);
            body.setMinHeight(560);
            HBox.setHgrow(body, Priority.ALWAYS);
            cols.getChildren().add(body);
        }
        return cols;
    }

    private Node boardCard(Task t) {
        Status st = t.getStatus();
        double pct = t.getCompletionPercentage();

        Label cat = Ui.chip(t.getCourse().isEmpty() ? "Umum" : t.getCourse(), "chip-category-tan");
        HBox top = Ui.row(8, cat, Ui.chip(Ui.priorityText(t.getPriority()), Ui.priorityChipClass(t.getPriority())));
        top.getChildren().add(Ui.grow());
        Button more = Ui.iconButton(Icons.of("dots", 16, Ui.MUTED), "icon-btn-ghost");
        more.setOnAction(e -> taskMenu(t).show(more, Side.BOTTOM, 0, 0));
        top.getChildren().add(more);

        Label title = Ui.label(t.getTitle(), "s16", "dm-medium");
        title.setWrapText(true);
        if (t.isDone()) title.getStyleClass().add("task-done");

        Label state = Ui.label(stateText(st), "s11", "muted");
        Label percent = Ui.label(Math.round(pct) + "%", "s11", "muted");
        ProgressBar bar = new ProgressBar(pct / 100.0);
        bar.setMaxWidth(Double.MAX_VALUE);
        if (st == Status.DONE) bar.getStyleClass().add("bar-done");
        if (st == Status.OVERDUE) bar.getStyleClass().add("bar-late");
        VBox progress = new VBox(6, Ui.row(0, state, Ui.grow(), percent), bar);

        HBox foot = Ui.row(6,
                Icons.of(st == Status.DONE ? "check-circle" : "calendar", 14, Ui.MUTED),
                Ui.label(Ui.schedule(t), "s11", "muted"), Ui.grow());
        if (!t.getSubTasks().isEmpty()) {
            long d = t.getSubTasks().stream().filter(s -> s.isDone()).count();
            foot.getChildren().addAll(Icons.of("check-square", 14, Ui.MUTED),
                    Ui.label(d + "/" + t.getSubTasks().size(), "s11", "muted"));
        }

        VBox card = new VBox(12, top, title, progress, foot);
        card.getStyleClass().addAll("board-card", "board-card-" + Ui.prioritySuffix(t.getPriority()));
        card.setCursor(javafx.scene.Cursor.HAND);
        card.setOnMouseClicked(e -> ctx.openEdit(t));
        return card;
    }

    private static String stateText(Status st) {
        switch (st) {
            case DONE: return "Tuntas";
            case IN_PROGRESS: return "Progres";
            case OVERDUE: return "Lewat tenggat";
            default: return "Belum dimulai";
        }
    }

    private ContextMenu taskMenu(Task t) {
        ContextMenu m = new ContextMenu();
        MenuItem edit = new MenuItem("Ubah");
        edit.setOnAction(e -> ctx.openEdit(t));
        MenuItem toggle = new MenuItem(t.isDone() ? "Tandai belum selesai" : "Tandai selesai");
        toggle.setOnAction(e -> ctx.toggleDone(t));
        MenuItem del = new MenuItem("Hapus");
        del.setOnAction(e -> ctx.confirmDelete(t));
        m.getItems().addAll(edit, toggle, del);
        return m;
    }

    // ------------------------------------------------------------ daftar
    private Node list(List<Task> tasks) {
        GridPane grid = new GridPane();
        double[] widths = {44, -1, 120, 100, 140, 170, 180, 100};
        for (int i = 0; i < widths.length; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            if (widths[i] < 0) {
                cc.setHgrow(Priority.ALWAYS);
                cc.setMinWidth(180);
            } else {
                cc.setPrefWidth(widths[i]);
                cc.setMinWidth(widths[i]);
                cc.setMaxWidth(widths[i]);
            }
            grid.getColumnConstraints().add(cc);
        }
        String[] heads = {"", "Nama tugas", "Kategori", "Prioritas", "Status", "Jadwal", "Progres", "Aksi"};
        for (int i = 0; i < heads.length; i++) {
            Label h = Ui.label(heads[i], "s13", "muted");
            GridPane.setMargin(h, new Insets(15, 0, 15, 8));
            grid.add(h, i, 0);
        }
        // latar header
        Region headBg = new Region();
        headBg.getStyleClass().add("table-head");
        grid.add(headBg, 0, 0, widths.length, 1);
        headBg.toBack();

        int r = 1;
        for (Task t : tasks) {
            Status st = t.getStatus();
            CheckBox box = new CheckBox();
            box.setSelected(t.isDone());
            box.setOnAction(e -> ctx.toggleDone(t));

            Label title = Ui.label(t.getTitle(), "s14", "dm-medium");
            if (t.isDone()) title.getStyleClass().add("task-done");
            VBox name = new VBox(4, title, Ui.label(stateText(st), "s11", "muted"));
            name.setOnMouseClicked(e -> ctx.openEdit(t));
            name.setCursor(javafx.scene.Cursor.HAND);

            Label cat = Ui.chip(t.getCourse().isEmpty() ? "Umum" : t.getCourse(), "chip-category-tan");
            Label prio = Ui.chip(Ui.priorityText(t.getPriority()), Ui.priorityChipClass(t.getPriority()));
            Label status = Ui.chip(Ui.statusText(st), Ui.statusChipClass(st));
            status.setMinWidth(88);
            status.setAlignment(Pos.CENTER);
            HBox sched = Ui.row(8, Icons.of(st == Status.DONE ? "check-circle" : "calendar", 14, Ui.MUTED),
                    Ui.label(Ui.schedule(t), "s13"));

            double pct = t.getCompletionPercentage();
            ProgressBar bar = new ProgressBar(pct / 100.0);
            bar.setPrefWidth(96);
            if (st == Status.DONE) bar.getStyleClass().add("bar-done-dark");
            HBox prog = Ui.row(14, bar, Ui.label(Math.round(pct) + "%", "s12", "muted"));

            Button edit = Ui.iconButton(Icons.of("edit", 16, Ui.INK));
            edit.setOnAction(e -> ctx.openEdit(t));
            Button del = Ui.iconButton(Icons.of("trash", 16, Ui.DANGER), "icon-btn-danger");
            del.setOnAction(e -> ctx.confirmDelete(t));
            HBox actions = Ui.row(8, edit, del);

            Node[] cells = {box, name, cat, prio, status, sched, prog, actions};
            for (int c = 0; c < cells.length; c++) {
                GridPane.setValignment(cells[c], javafx.geometry.VPos.CENTER);
                GridPane.setMargin(cells[c], new Insets(10, 0, 10, 8));
                grid.add(cells[c], c, r);
            }
            Region line = new Region();
            line.getStyleClass().add("hline");
            GridPane.setValignment(line, javafx.geometry.VPos.BOTTOM);
            grid.add(line, 0, r, widths.length, 1);
            r++;
        }
        if (tasks.isEmpty()) {
            Label empty = Ui.label("Belum ada tugas yang cocok.", "s13", "muted");
            GridPane.setMargin(empty, new Insets(24, 0, 24, 0));
            grid.add(empty, 1, 1, 3, 1);
        }
        Button add = Ui.button("Tambah tugas", Icons.of("plus", 14, Ui.MUTED), "btn-ghost");
        add.setOnAction(e -> ctx.openAdd(null));
        GridPane.setMargin(add, new Insets(8, 0, 4, 0));
        grid.add(add, 0, r + 1, 3, 1);

        grid.getStyleClass().add("table-card");
        return grid;
    }
}
