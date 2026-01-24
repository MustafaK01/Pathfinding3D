package com.pathfinding.pathfinding3d.runtime.model;

import com.pathfinding.pathfinding3d.core.Node3D;

public class PositionTracker {

    private int x;
    private int y;
    private int z;

    public PositionTracker(Node3D startNode) {
        this.x = startNode.x;
        this.y = startNode.y;
        this.z = startNode.z;
    }

    public int x() { return x; }
    public int y() { return y; }
    public int z() { return z; }

    public void setPos(Node3D node) {
        this.x = node.x;
        this.y = node.y;
        this.z = node.z;
    }

}
