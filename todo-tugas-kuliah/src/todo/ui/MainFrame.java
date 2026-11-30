package todo.ui;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Stage;

import todo.exception.InvalidTaskException;
import todo.model.Task;
import todo.service.ReminderService;
import todo.service.TaskManager;

/** Jendela utama: navbar, halaman, dan lapisan overlay (form, konfirmasi, notifikasi, toast). */
public class MainFrame implements AppContext {
    private final TaskManager manager;
    private final ReminderService reminder;
    private final FocusLog focusLog = new FocusLog("data/fokus.csv");

    // halaman
    private final FocusPanel focusPanel;
    private final Map<Tab, Refreshable> pages = new EnumMap<>(Tab.class);
    private final Map<Tab, Button> tabButtons = new EnumMap<>(Tab.class);
    private Tab current = Tab.RINGKASAN;

    // kerangka
    private final StackPane root = new StackPane();
    private final StackPane pageHolder = new StackPane();
    private final StackPane overlay = new StackPane();
    private final Label toast = Ui.label("", "s13", "toast");
    private final TextField searchField = new TextField();
    private final Button bellButton;
    private final Region bellDot = new Region();
    private PauseTransition toastTimer;

    // notifikasi
    private final Set<String> readKeys = new HashSet<>();
    private final List<NotificationPanel.Item> focusNotes = new ArrayList<>();

    public MainFrame(TaskManager manager, ReminderService reminder) {
        this.manager = manager;
        this.reminder = reminder;
        Ui.loadFonts();

        focusPanel = new FocusPanel(focusLog, this::changed, msg -> {
            focusNotes.add(0, new NotificationPanel.Item("focus-" + System.nanoTime(), "Sesi fokus selesai", msg,
                    "Baru saja"));
            toast(msg);
        });
        pages.put(Tab.RINGKASAN, new DashboardView(this, focusPanel));
        pages.put(Tab.SEMUA_TUGAS, new TasksView(this));
        pages.put(Tab.KALENDER, new CalendarView(this));

        bellButton = new Button();
        buildLayout();
        navigate(Tab.RINGKASAN);
    }

    public void show(Stage stage) {
        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        Scene scene = new Scene(root, Math.min(1440, screen.getWidth()), Math.min(1000, screen.getHeight()));
        scene.getStylesheets().add(getClass().getResource(Ui.CSS).toExternalForm());
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) closeOverlay();
        });
        stage.setTitle("Todolist — Manajemen Tugas Kuliah");
        stage.setMinWidth(1100);
        stage.setMinHeight(640);
        stage.setScene(scene);
        stage.show();
        showStartupReminder();
    }

    // ------------------------------------------------------------ kerangka
    private void buildLayout() {
        root.getStyleClass().add("root");

        ScrollPane scroll = new ScrollPane(pageHolder);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("clear-scroll");
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        pageHolder.setPadding(new Insets(24, 40, 40, 40));
        pageHolder.setAlignment(Pos.TOP_LEFT);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        VBox shell = new VBox(0, navBar(), scroll);
        VBox.setMargin(shell.getChildren().get(0), new Insets(28, 40, 0, 40));

        overlay.setPickOnBounds(false);
        toast.setVisible(false);
        toast.setMouseTransparent(true);
        StackPane.setAlignment(toast, Pos.BOTTOM_CENTER);
        StackPane.setMargin(toast, new Insets(0, 0, 32, 0));

        root.getChildren().addAll(shell, overlay, toast);
    }

    private Node navBar() {
        HBox nav = new HBox(8);
        nav.getStyleClass().add("nav-bar");
        nav.setAlignment(Pos.CENTER_LEFT);

        Button menu = Ui.iconButton(Icons.of("menu", 20, "#E6ECD9"), "icon-btn-ghost");
        ContextMenu menuPopup = new ContextMenu();
        for (Tab t : Tab.values()) {
            MenuItem mi = new MenuItem(tabTitle(t));
            mi.setOnAction(e -> navigate(t));
            menuPopup.getItems().add(mi);
        }
        menu.setOnAction(e -> menuPopup.show(menu, javafx.geometry.Side.BOTTOM, 0, 8));

        Label logo = Ui.serif("todolist.", "logo");
        logo.getStyleClass().add("nav-logo");
        HBox.setMargin(logo, new Insets(0, 24, 0, 8));

        nav.getChildren().addAll(menu, logo);
        for (Tab t : Tab.values()) {
            Button b = new Button(tabTitle(t));
            b.getStyleClass().add("nav-tab");
            b.setFocusTraversable(false);
            b.setOnAction(e -> navigate(t));
            tabButtons.put(t, b);
            nav.getChildren().add(b);
        }

        searchField.setPromptText("Cari tugasmu…");
        searchField.getStyleClass().add("search-field");
        searchField.setPrefWidth(190);
        searchField.textProperty().addListener((o, a, b) -> {
            if (!b.isBlank() && current != Tab.SEMUA_TUGAS) {
                navigate(Tab.SEMUA_TUGAS);
            } else {
                pages.get(current).refresh();
            }
        });
        HBox search = Ui.row(10, Icons.of("search", 18, "#E6ECD9"), searchField);

        Region vline = new Region();
        vline.getStyleClass().add("nav-vline");
        vline.setMinWidth(1);
        vline.setMaxWidth(1);
        vline.setPrefHeight(28);
        vline.setMaxHeight(28);

        bellButton.setGraphic(Icons.of("bell", 20, "#E6ECD9"));
        bellButton.getStyleClass().addAll("icon-btn", "icon-btn-ghost");
        bellButton.setFocusTraversable(false);
        bellButton.setOnAction(e -> showNotifications());
        bellDot.getStyleClass().add("bell-dot");
        bellDot.setMinSize(8, 8);
        bellDot.setMaxSize(8, 8);
        bellDot.setMouseTransparent(true);
        StackPane bellStack = new StackPane(bellButton, bellDot);
        StackPane.setAlignment(bellDot, Pos.TOP_RIGHT);
        StackPane.setMargin(bellDot, new Insets(6, 6, 0, 0));

        nav.getChildren().addAll(Ui.grow(), search, vline, bellStack);
        HBox.setMargin(vline, new Insets(0, 8, 0, 16));
        updateBell();
        return nav;
    }

    private static String tabTitle(Tab t) {
        switch (t) {
            case SEMUA_TUGAS: return "Semua tugas";
            case KALENDER: return "Kalender";
            default: return "Ringkasan";
        }
    }

    // ------------------------------------------------------------ AppContext
    @Override public TaskManager manager() { return manager; }

    @Override public ReminderService reminder() { return reminder; }

    @Override public FocusLog focusLog() { return focusLog; }

    @Override public String query() { return searchField.getText() == null ? "" : searchField.getText().trim(); }

    @Override public void clearQuery() { searchField.clear(); }

    @Override
    public void navigate(Tab tab) {
        current = tab;
        Refreshable page = pages.get(tab);
        page.refresh();
        pageHolder.getChildren().setAll(page.view());
        tabButtons.forEach((t, b) -> {
            b.getStyleClass().remove("active");
            if (t == tab) b.getStyleClass().add("active");
        });
    }

    @Override
    public void openAdd(LocalDate presetDate) {
        openDialog(null, presetDate);
    }

    @Override
    public void openEdit(Task task) {
        openDialog(task, null);
    }

    private void openDialog(Task task, LocalDate preset) {
        TaskDialog dialog = new TaskDialog(this, task, preset, this::closeOverlay);
        showModal(dialog.view());
    }

    @Override
    public void confirmDelete(Task task) {
        Label title = Ui.serif("Hapus tugas?", "modal-title");
        Label text = Ui.label("“" + task.getTitle() + "” akan dihapus beserta subtugasnya. "
                + "Tindakan ini tidak bisa dibatalkan.", "s14", "muted");
        text.setWrapText(true);
        Button cancel = Ui.button("Batal", null, "btn-secondary");
        cancel.setOnAction(e -> closeOverlay());
        Button del = Ui.button("Hapus", null, "btn-danger");
        del.setOnAction(e -> {
            try {
                manager.deleteTask(task.getId());
                closeOverlay();
                toast("Tugas dihapus.");
                changed();
            } catch (InvalidTaskException ex) {
                closeOverlay();
                toast(ex.getMessage());
            }
        });
        HBox buttons = Ui.row(12, Ui.grow(), cancel, del);
        VBox card = new VBox(14, title, text, buttons);
        card.getStyleClass().add("dialog-card");
        card.setPadding(new Insets(28));
        card.setPrefWidth(440);
        card.setMaxWidth(440);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        showModal(card);
    }

    @Override
    public void toggleDone(Task task) {
        try {
            manager.toggleTaskDone(task.getId());
        } catch (InvalidTaskException ex) {
            toast(ex.getMessage());
        }
        changed();
    }

    @Override
    public void changed() {
        pages.get(current).refresh();
        // halaman lain disegarkan saat dibuka (navigate memanggil refresh)
        updateBell();
    }

    @Override
    public void toast(String message) {
        toast.setText(message);
        toast.setOpacity(1);
        toast.setVisible(true);
        if (toastTimer != null) toastTimer.stop();
        toastTimer = new PauseTransition(javafx.util.Duration.seconds(2.4));
        toastTimer.setOnFinished(e -> {
            FadeTransition ft = new FadeTransition(javafx.util.Duration.millis(300), toast);
            ft.setToValue(0);
            ft.setOnFinished(x -> toast.setVisible(false));
            ft.play();
        });
        toastTimer.play();
    }

    // ------------------------------------------------------------ overlay
    private void showModal(Node card) {
        StackPane wrapper = new StackPane(card);
        wrapper.setAlignment(Pos.CENTER);
        wrapper.setPadding(new Insets(24));
        wrapper.setOnMousePressed(e -> {
            if (e.getTarget() == wrapper) closeOverlay();
        });
        ScrollPane sp = new ScrollPane(wrapper);
        sp.setFitToWidth(true);
        sp.setFitToHeight(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sp.getStyleClass().add("scrim");
        overlay.getChildren().setAll(sp);
    }

    private void closeOverlay() {
        overlay.getChildren().clear();
    }

    // ------------------------------------------------------------ notifikasi
    private static String ago(LocalDateTime t) {
        long min = Duration.between(t, LocalDateTime.now()).toMinutes();
        if (min < 1) return "Baru saja";
        if (min < 60) return min + " menit lalu";
        if (min < 60 * 24) return (min / 60) + " jam lalu";
        return (min / (60 * 24)) + " hari lalu";
    }

    private static String until(LocalDateTime t) {
        long min = Duration.between(LocalDateTime.now(), t).toMinutes();
        if (min < 1) return "Sebentar lagi";
        if (min < 60) return "Dalam " + min + " menit";
        return "Dalam " + (min / 60) + " jam";
    }

    private List<NotificationPanel.Item> notificationItems() {
        List<NotificationPanel.Item> items = new ArrayList<>();
        for (Task t : reminder.getDueSoon()) {
            items.add(new NotificationPanel.Item("soon-" + t.getId() + "-" + t.getFormattedDeadline(),
                    t.getTitle() + " sebentar lagi",
                    (t.getCourse().isEmpty() ? "" : t.getCourse() + " · ") + Ui.schedule(t), until(t.getDeadline())));
        }
        for (Task t : reminder.getOverdue()) {
            items.add(new NotificationPanel.Item("late-" + t.getId() + "-" + t.getFormattedDeadline(),
                    t.getTitle() + " belum selesai",
                    "Jadwal " + Ui.time(t.getDeadline()) + " sudah lewat.", ago(t.getDeadline())));
        }
        items.addAll(focusNotes);
        return items;
    }

    private void updateBell() {
        boolean unread = notificationItems().stream().anyMatch(i -> !readKeys.contains(i.key()));
        bellDot.setVisible(unread);
    }

    private void showNotifications() {
        List<NotificationPanel.Item> items = notificationItems();
        Node card = NotificationPanel.build(items, readKeys, this::closeOverlay, () -> {
            items.forEach(i -> readKeys.add(i.key()));
            updateBell();
            showNotifications();
        });
        StackPane catcher = new StackPane(card);
        catcher.setAlignment(Pos.TOP_RIGHT);
        catcher.setPadding(new Insets(108, 40, 0, 40));
        catcher.setPickOnBounds(true);
        catcher.setOnMousePressed(e -> {
            if (e.getTarget() == catcher) closeOverlay();
        });
        overlay.getChildren().setAll(catcher);
    }

    /** Sekali saat aplikasi dibuka: ingatkan kalau ada tugas yang mendekati deadline atau terlambat. */
    private void showStartupReminder() {
        Platform.runLater(() -> {
            int soon = reminder.getDueSoon().size();
            int late = reminder.getOverdue().size();
            if (soon + late > 0) {
                toast(soon + " tugas mendekati deadline, " + late + " terlambat.");
            }
        });
    }
}
