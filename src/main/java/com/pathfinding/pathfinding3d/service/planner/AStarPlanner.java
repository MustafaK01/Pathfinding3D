package com.pathfinding.pathfinding3d.service.planner;

import com.pathfinding.pathfinding3d.core.Node3D;
import com.pathfinding.pathfinding3d.core.Terrain;
import com.pathfinding.pathfinding3d.core.TerrainLib;

import java.util.*;
import java.util.function.ToDoubleBiFunction;


public class AStarPlanner {

    private final double weightW;
    private final ToDoubleBiFunction<Node3D, Node3D> stepCost;
    private final ToDoubleBiFunction<Node3D, Node3D> heuristic;

    public AStarPlanner(double weightW, ToDoubleBiFunction<Node3D, Node3D> stepCost, ToDoubleBiFunction<Node3D, Node3D> heuristic) {
        this.weightW = weightW;
        this.stepCost = stepCost;
        this.heuristic = heuristic;
    }

    public PathResult findPath(Node3D start, Node3D goal, Node3D[][][] grid) {
        if (start == null || goal == null) return new PathResult(List.of(), Double.POSITIVE_INFINITY, 0);
        if (start.isObstacle() || goal.isObstacle()) return new PathResult(List.of(), Double.POSITIVE_INFINITY, 0);

        Map<Node3D, Double> g = new HashMap<>();
        Map<Node3D, Node3D> parent = new HashMap<>();
        Set<Node3D> closed = new HashSet<>();

        Comparator<Node3D> cmp = (a, b) -> {
            double fa = fScore(a, goal, g);
            double fb = fScore(b, goal, g);
            int c = Double.compare(fa, fb);
            if (c != 0) return c;
            return Double.compare(heuristic.applyAsDouble(a, goal), heuristic.applyAsDouble(b, goal));
        };

        PriorityQueue<Node3D> open = new PriorityQueue<>(cmp);

        g.put(start, 0.0);
        open.add(start);

        int expanded = 0;

        while (!open.isEmpty()) {
            Node3D current = open.poll();
            if (closed.contains(current)) continue;
            if (current == goal) {
                List<Node3D> path = buildPath(goal, parent);
                double total = g.getOrDefault(goal, Double.POSITIVE_INFINITY);
                return new PathResult(path, total, expanded);
            }
            closed.add(current);
            expanded++;
            for (Node3D neighbor : getNeighbors(current, grid)) {
                if (neighbor.isObstacle()) continue;
                if (closed.contains(neighbor)) continue;
                double tentative = g.getOrDefault(current, Double.POSITIVE_INFINITY)
                        + stepCost.applyAsDouble(current, neighbor);

                if (tentative < g.getOrDefault(neighbor, Double.POSITIVE_INFINITY)) {
                    g.put(neighbor, tentative);
                    parent.put(neighbor, current);
                    open.add(neighbor);
                }
            }
        }
        return new PathResult(List.of(), Double.POSITIVE_INFINITY, expanded);
    }

    private double fScore(Node3D n, Node3D goal, Map<Node3D, Double> g) {
        double gg = g.getOrDefault(n, Double.POSITIVE_INFINITY);
        double hh = heuristic.applyAsDouble(n, goal);
        return gg + weightW * hh;
    }

    private List<Node3D> buildPath(Node3D goal, Map<Node3D, Node3D> parent) {
        ArrayList<Node3D> path = new ArrayList<>();
        Node3D cur = goal;
        while (cur != null) {
            path.add(cur);
            cur = parent.get(cur);
        }
        Collections.reverse(path);
        return path;
    }

    private List<Node3D> getNeighbors(Node3D n, Node3D[][][] grid) {
        int x = n.x, y = n.y, z = n.z;
        int sizeX = grid.length;
        int sizeY = grid[0].length;
        int sizeZ = grid[0][0].length;
        ArrayList<Node3D> res = new ArrayList<>(6);

        if (x - 1 >= 0) res.add(grid[x - 1][y][z]);
        if (x + 1 < sizeX) res.add(grid[x + 1][y][z]);
        if (y - 1 >= 0) res.add(grid[x][y - 1][z]);
        if (y + 1 < sizeY) res.add(grid[x][y + 1][z]);
        if (z - 1 >= 0) res.add(grid[x][y][z - 1]);
        if (z + 1 < sizeZ) res.add(grid[x][y][z + 1]);

        return res;
    }

    public static double manhattan(Node3D a, Node3D b) {
        return Math.abs(a.x - b.x) + Math.abs(a.y - b.y) + Math.abs(a.z - b.z);
    }

    public static double terrainStepCost(Node3D from, Node3D to) {
        Terrain t = to.getTerrain();
        return (t == null) ? 1.0 : t.getBaseCost();
    }

    public static double terrainAwareManhattan(Node3D a, Node3D b) {
        double m = manhattan(a, b);
        double min = TerrainLib.getMinCostTerrain();
        return m * min;
    }

}
