package com.pathfinding.pathfinding3d.service;

import com.pathfinding.pathfinding3d.behavior.goal.GoalMovementStrategy;
import com.pathfinding.pathfinding3d.behavior.goal.StaticGoalMovement;
import com.pathfinding.pathfinding3d.core.EngineClock;
import com.pathfinding.pathfinding3d.runtime.model.PositionTracker;
import com.pathfinding.pathfinding3d.core.Node3D;
import com.pathfinding.pathfinding3d.enums.Mode;
import com.pathfinding.pathfinding3d.runtime.PathfindingRuntime;
import com.pathfinding.pathfinding3d.runtime.model.GridAgent;
import com.pathfinding.pathfinding3d.runtime.MultiAgentRuntime;
import com.pathfinding.pathfinding3d.runtime.dto.UiUpdate;
import com.pathfinding.pathfinding3d.service.planner.AStarPlanner;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class PathfindingService {

    private PathfindingAlgorithm algorithm;

    private Node3D startNode;
    private Node3D goalNode;
    private Node3D[][][] grid;
    private Mode currentMode;

    private PathfindingRuntime runtime;
    private EngineClock clock;
    private PositionTracker agent;

    public PathfindingService(Node3D startNode, Node3D goalNode,Node3D[][][] grid) {
        this.startNode = startNode;
        this.goalNode = goalNode;
        this.grid = grid;
    }

    public void setMode(Mode mode){
        stopCurrentAlgorithm();
        this.currentMode = mode;
        switch (mode) {
            case STATIC -> {
                System.out.println("Static Mode selected");
                algorithm = new StandardAStarAlgorithm();
            }

            case CHASING -> {
                //algorithm =
            }

            case MUDDY -> {
                algorithm = new TerrainAStarAlgorithm();
            }

            case MULTI_START -> {
                algorithm = null;
            }

            case MULTI_GOAL -> {
                //algorithm =
            }
            default -> System.out.println("Unknown Mode");
        }
        algorithm.init(startNode, goalNode, grid);
    }

    public void start() {
        if (algorithm == null) System.out.println("Algo not selected");
        algorithm.start();
    }

    public void updateStartAndGoal(Node3D start, Node3D goal) {

        this.startNode = start;
        this.goalNode = goal;
        if (algorithm != null) {
            algorithm.init(startNode, goalNode, grid);
        }

    }

    public void stopCurrentAlgorithm(){
        if (algorithm != null) {
            algorithm.stop();
        }
        if (clock != null) {
            clock.stop();
            clock = null;
        }
        if (runtime != null) {
            runtime.onStop();
            runtime = null;
        }
        agent = null;
    }

    public void startMultiStartTraffic(List<Node3D> starts, Node3D goal, Consumer<UiUpdate> uiConsumer) {
        stopCurrentAlgorithm();
        if (starts == null || starts.isEmpty() || goal == null) return;
        List<GridAgent> gridAgents = new ArrayList<>();
        Color[] palette = new Color[] {
                Color.web("#1abc9c"),
                Color.web("#3498db"),
                Color.web("#e74c3c"),
                Color.web("#f1c40f"),
                Color.web("#9b59b6"),
                Color.web("#2ecc71"),
                Color.web("#e67e22"),
                Color.web("#95a5a6")
        };
        for (int i = 0; i < starts.size(); i++) {
            Node3D s = starts.get(i);
            gridAgents.add(new GridAgent(i + 1, s, goal, palette[i % palette.length]));
        }
        AStarPlanner pf = new AStarPlanner(1.6, AStarPlanner::terrainStepCost, AStarPlanner::terrainAwareManhattan);
        GoalMovementStrategy gm = new StaticGoalMovement();
        runtime = new MultiAgentRuntime(this, grid, gridAgents, goal, gm, pf, uiConsumer);
        clock = new EngineClock(200);
        clock.registerListener(runtime);
        runtime.onStart();
        clock.start();
    }


}
