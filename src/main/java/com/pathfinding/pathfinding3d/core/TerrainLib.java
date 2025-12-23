package com.pathfinding.pathfinding3d.core;

import com.pathfinding.pathfinding3d.enums.TerrainType;
import javafx.scene.paint.Color;
import javafx.scene.shape.DrawMode;

import java.util.List;
import java.util.Random;

public class TerrainLib {

    public static final Terrain NORMAL =
            new Terrain(TerrainType.NORMAL, 1.0,Color.rgb(180, 220, 255), DrawMode.LINE);

    public static final Terrain MUD =
            new Terrain(TerrainType.MUD, 5.0, Color.SADDLEBROWN, DrawMode.LINE);

    public static final Terrain WATER =
            new Terrain(TerrainType.WATER, 10.0, Color.DARKBLUE, DrawMode.LINE);

    public static final Terrain ICE =
            new Terrain(TerrainType.ICE, 0.5, Color.ALICEBLUE, DrawMode.LINE);

    public static final Terrain SAND =
            new Terrain(TerrainType.SAND, 2.0, Color.KHAKI, DrawMode.LINE);

    private static final List<Terrain> ALL = List.of(
            NORMAL, MUD, WATER, ICE, SAND
    );

    public static Terrain random(Random rnd) {
        return ALL.get(rnd.nextInt(ALL.size()));
    }

    public static double getMinCostTerrain() {
        double min = Double.POSITIVE_INFINITY;
        for (Terrain t : ALL) {
            min = Math.min(min, t.getBaseCost());
        }
        return min;
    }


}
