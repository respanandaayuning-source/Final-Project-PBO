package todo.ui;

import java.util.List;
import java.util.Set;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** Kartu popup notifikasi (pengingat deadline + info sesi fokus). */
public final class NotificationPanel {
    private NotificationPanel() {}

    public record Item(String key, String title, String subtitle, String when) {}

    public static Node build(List<Item> items, Set<String> read, Runnable onClose, Runnable onMarkAllRead) {
        long unread = items.stream().filter(i -> !read.contains(i.key())).count();

        Label title = Ui.serif("Notifikasi", "section-title");
        Label badge = Ui.label(String.valueOf(unread), "s11", "dm-medium", "count-badge");
        Button close = Ui.iconButton(Icons.of("close", 18, Ui.INK));
        close.setOnAction(e -> onClose.run());
        HBox head = Ui.row(10, title, badge, Ui.grow(), close);

        Button markAll = new Button("Tandai semua dibaca");
        markAll.getStyleClass().add("link-btn");
        markAll.setFocusTraversable(false);
        markAll.setOnAction(e -> onMarkAllRead.run());

        VBox list = new VBox();
        if (items.isEmpty()) {
            Label empty = Ui.label("Belum ada notifikasi. Semuanya tenang.", "s13", "muted");
            empty.setPadding(new Insets(20, 0, 20, 0));
            list.getChildren().add(empty);
        }
        for (Item it : items) {
            Label t = Ui.label(it.title(), "s14", "dm-medium");
            t.setWrapText(true);
            Label s = Ui.label(it.subtitle(), "s12", "muted");
            s.setWrapText(true);
            Label w = Ui.label(it.when(), "s11", "muted");
            VBox texts = new VBox(5, t, s, w);
            HBox.setHgrow(texts, javafx.scene.layout.Priority.ALWAYS);
            HBox row = new HBox(12, texts);
            row.setAlignment(Pos.TOP_LEFT);
            if (!read.contains(it.key())) {
                Region dot = new Region();
                dot.getStyleClass().add("unread-dot");
                dot.setMinSize(7, 7);
                dot.setMaxSize(7, 7);
                VBox dotBox = new VBox(dot);
                dotBox.setPadding(new Insets(6, 0, 0, 0));
                row.getChildren().add(dotBox);
            }
            row.getStyleClass().add("notif-row");
            list.getChildren().add(row);
        }
        ScrollPane scroll = new ScrollPane(list);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("clear-scroll");
        scroll.setMaxHeight(420);

        VBox card = new VBox(8, head, markAll, scroll);
        card.getStyleClass().add("popover-card");
        card.setPadding(new Insets(20, 20, 16, 20));
        card.setPrefWidth(400);
        card.setMaxWidth(400);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        return card;
    }
}
