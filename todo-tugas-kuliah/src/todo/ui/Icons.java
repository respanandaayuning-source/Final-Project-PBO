package todo.ui;

import java.util.HashMap;
import java.util.Map;

import javafx.scene.Group;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

/** Ikon garis sederhana (gaya Lucide, kotak 24x24) digambar dengan SVGPath. */
public final class Icons {
    private Icons() {}

    private static final Map<String, String> PATHS = new HashMap<>();
    private static final Map<String, Boolean> FILLED = new HashMap<>();

    static {
        PATHS.put("menu", "M4 6h16M4 12h16M4 18h16");
        PATHS.put("search", "M3 11a8 8 0 1 0 16 0a8 8 0 1 0 -16 0 M21 21l-4.35-4.35");
        PATHS.put("bell", "M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9 M13.73 21a2 2 0 0 1-3.46 0");
        PATHS.put("plus", "M12 5v14M5 12h14");
        PATHS.put("play", "M7 4.5l13 7.5-13 7.5z");
        FILLED.put("play", true);
        PATHS.put("pause", "M7 4h3.5v16H7z M13.5 4H17v16h-3.5z");
        FILLED.put("pause", true);
        PATHS.put("right", "M9 6l6 6-6 6");
        PATHS.put("left", "M15 6l-6 6 6 6");
        PATHS.put("down", "M6 9l6 6 6-6");
        PATHS.put("calendar", "M5 4h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z M16 2v4 M8 2v4 M3 10h18");
        PATHS.put("clock", "M3 12a9 9 0 1 0 18 0a9 9 0 1 0 -18 0 M12 7v5l3 2");
        PATHS.put("check-circle", "M3 12a9 9 0 1 0 18 0a9 9 0 1 0 -18 0 M8 12l3 3 5-6");
        PATHS.put("edit", "M17 3a2.83 2.83 0 0 1 4 4L7.5 20.5 2 22l1.5-5.5z");
        PATHS.put("trash", "M3 6h18 M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6 M10 11v6 M14 11v6 M9 6V4a1 1 0 0 1 1-1h4a1 1 0 0 1 1 1v2");
        PATHS.put("filter", "M4 6h16 M7 12h10 M10 18h4");
        PATHS.put("sort", "M3 6h10 M3 12h7 M3 18h4 M17 4v16 M14 17l3 3 3-3");
        PATHS.put("board", "M5 3h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2z M9 7v7 M15 7v4");
        PATHS.put("list", "M8 6h13 M8 12h13 M8 18h13 M3 6h.01 M3 12h.01 M3 18h.01");
        PATHS.put("close", "M6 6l12 12M18 6L6 18");
        PATHS.put("dots", "M5 12h.01 M12 12h.01 M19 12h.01");
        PATHS.put("check-square", "M5 3h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2z M8 12l3 3 5-6");
    }

    public static StackPane of(String name, double size, String color) {
        return of(name, size, Color.web(color));
    }

    public static StackPane of(String name, double size, Color color) {
        SVGPath p = new SVGPath();
        p.setContent(PATHS.getOrDefault(name, ""));
        boolean filled = FILLED.getOrDefault(name, false);
        if (filled) {
            p.setFill(color);
            p.setStroke(color);
            p.setStrokeLineJoin(StrokeLineJoin.ROUND);
        } else {
            p.setFill(Color.TRANSPARENT);
            p.setStroke(color);
        }
        p.setStrokeWidth(name.equals("dots") ? 3 : 2);
        p.setStrokeLineCap(StrokeLineCap.ROUND);
        p.setStrokeLineJoin(StrokeLineJoin.ROUND);
        Group g = new Group(p);
        g.setScaleX(size / 24.0);
        g.setScaleY(size / 24.0);
        StackPane box = new StackPane(g);
        box.setMinSize(size, size);
        box.setPrefSize(size, size);
        box.setMaxSize(size, size);
        box.setMouseTransparent(true);
        return box;
    }
}
