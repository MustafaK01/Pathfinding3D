package com.pathfinding.pathfinding3d.runtime.model;
import com.pathfinding.pathfinding3d.core.Node3D;
import javafx.scene.paint.Color;

import java.util.*;

public class GridAgent {

    public final int id;
    public final Color baseColor;

    public final Node3D start;
    public Node3D pos;
    public Node3D goal;

    public Deque<Node3D> path = new ArrayDeque<>();
    public boolean arrived = false;

    private final Set<Node3D> visited = new HashSet<>();
    public final List<String> stepLog = new ArrayList<>();

    public int steps = 0;
    public int replans = 0;
    public int lastReplanTick = Integer.MIN_VALUE;
    public boolean noPath = false;

    public GridAgent(int id, Node3D start, Node3D goal, Color baseColor) {
        this.id = id;
        this.start = start;
        this.pos = start;
        this.goal = goal;
        this.baseColor = baseColor;

        this.visited.add(start);
    }

    public boolean visit(Node3D node) {
        return visited.add(node);
    }
    public void setNewPath(List<Node3D> newPath) {
        this.path.clear();
        if (newPath != null) this.path.addAll(newPath);
        if (!this.path.isEmpty() && this.path.peekFirst() == pos) {
            this.path.removeFirst();
        }
    }
    public void resetForRun(Node3D newGoal) {
        this.pos = this.start;
        this.goal = newGoal;
        this.arrived = false;
        this.noPath = false;
        this.steps = 0;
        this.replans = 0;
        this.lastReplanTick = Integer.MIN_VALUE;
        this.stepLog.clear();

        this.path.clear();
        this.visited.clear();
        this.visited.add(this.start);
    }

}

