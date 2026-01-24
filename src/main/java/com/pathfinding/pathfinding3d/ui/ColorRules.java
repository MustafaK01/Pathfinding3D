package com.pathfinding.pathfinding3d.ui;

import javafx.scene.paint.Color;

public class ColorRules {
    public static final Color[] INTERSECTION = new Color[] {
            Color.web("#2ecc71"),
            Color.web("#f1c40f"),
            Color.web("#e67e22"),
            Color.web("#e74c3c"),
            Color.web("#9b59b6")
    };

    public static final Color[] OVERLAP = new Color[] {
            Color.web("#8e44ad"),
            Color.web("#16a085"),
            Color.web("#2980b9"),
            Color.web("#c0392b")
    };

    public static Color intersectionColor(int count) {
        if (count <= 0) return null;
        if (count == 1) return INTERSECTION[0];
        if (count == 2) return INTERSECTION[1];
        if (count == 3) return INTERSECTION[2];
        if (count == 4) return INTERSECTION[3];
        return INTERSECTION[4];
    }

    public static Color overlapColor(int count) {
        if (count < 2) return null;
        if (count == 2) return OVERLAP[0];
        if (count == 3) return OVERLAP[1];
        if (count == 4) return OVERLAP[2];
        return OVERLAP[3];
    }
}
