package com.pathfinding.pathfinding3d.core;

public enum Direction3D {

    POS_X, NEG_X, POS_Y, NEG_Y, POS_Z, NEG_Z;

    public static Direction3D fromDelta(int dx, int dy, int dz) {
        if (dx == 1 && dy == 0 && dz == 0) return POS_X;
        if (dx == -1 && dy == 0 && dz == 0) return NEG_X;
        if (dx == 0 && dy == 1 && dz == 0) return POS_Y;
        if (dx == 0 && dy == -1 && dz == 0) return NEG_Y;
        if (dx == 0 && dy == 0 && dz == 1) return POS_Z;
        if (dx == 0 && dy == 0 && dz == -1) return NEG_Z;
        throw new IllegalArgumentException("Invalid delta: " + dx + "," + dy + "," + dz);
    }


}
