package com.pathfinding.pathfinding3d.service;

import com.pathfinding.pathfinding3d.core.Node3D;

public interface PathfindingAlgorithm {

    void init(Node3D start,Node3D goal,Node3D[][][] grid);
    boolean start();
    void stop();
}
