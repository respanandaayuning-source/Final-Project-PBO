package todo.ui;

import javafx.scene.Node;

/** Satu halaman aplikasi: punya tampilan dan bisa digambar ulang setelah data berubah. */
public interface Refreshable {
    Node view();

    void refresh();
}
