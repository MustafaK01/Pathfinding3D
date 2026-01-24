package com.pathfinding.pathfinding3d.behavior.goal;

import com.pathfinding.pathfinding3d.core.Node3D;

public interface GoalMovementStrategy {

    Node3D nextGoalPos(Node3D currentGoal);

}
