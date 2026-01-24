package com.pathfinding.pathfinding3d.behavior.goal;

import com.pathfinding.pathfinding3d.core.Node3D;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RandomGoalMovement implements GoalMovementStrategy{


    private final Node3D[][][] grid;
    private final int gridSize;
    private final Random rnd = new Random();

    public RandomGoalMovement(Node3D[][][] grid) {
        this.grid = grid;
        this.gridSize = grid.length;
    }

    @Override
    public Node3D nextGoalPos(Node3D currentGoal) {
        if (currentGoal == null) return null;
        List<Node3D> neighbors = getValidNeighbors(currentGoal);
        if (neighbors.isEmpty()) {
            return currentGoal;
        }
        return neighbors.get(rnd.nextInt(neighbors.size()));
    }

    private List<Node3D> getValidNeighbors(Node3D node) {
        List<Node3D> res = new ArrayList<>();
        int x = node.x;
        int y = node.y;
        int z = node.z;
        if (x - 1 >= 0 && !grid[x - 1][y][z].isObstacle()) res.add(grid[x - 1][y][z]);
        if (x + 1 < gridSize && !grid[x + 1][y][z].isObstacle()) res.add(grid[x + 1][y][z]);
        if (y - 1 >= 0 && !grid[x][y - 1][z].isObstacle()) res.add(grid[x][y - 1][z]);
        if (y + 1 < gridSize && !grid[x][y + 1][z].isObstacle()) res.add(grid[x][y + 1][z]);
        if (z - 1 >= 0 && !grid[x][y][z - 1].isObstacle()) res.add(grid[x][y][z - 1]);
        if (z + 1 < gridSize && !grid[x][y][z + 1].isObstacle()) res.add(grid[x][y][z + 1]);
        return res;
    }

}
