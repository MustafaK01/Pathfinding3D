package com.pathfinding.pathfinding3d.service.planner;

import com.pathfinding.pathfinding3d.core.Node3D;

import java.util.List;

public class PathResult {
    public final List<Node3D> path;
    public final double totalCost;
    public final int expanded;

    public PathResult(List<Node3D> path, double totalCost, int expanded) {
        this.path = path;
        this.totalCost = totalCost;
        this.expanded = expanded;
    }
}