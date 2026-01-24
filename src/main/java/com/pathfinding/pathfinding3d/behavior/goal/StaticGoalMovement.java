package com.pathfinding.pathfinding3d.behavior.goal;

import com.pathfinding.pathfinding3d.core.Node3D;

public class StaticGoalMovement implements GoalMovementStrategy{

    @Override
    public Node3D nextGoalPos(Node3D currentGoal) {
        return currentGoal;
    }
}
