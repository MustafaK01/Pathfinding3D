package com.pathfinding.pathfinding3d.service;

import com.pathfinding.pathfinding3d.core.Node3D;
import com.pathfinding.pathfinding3d.enums.Mode;
import java.util.*;

public class PathfindingService {

    private PathfindingAlgorithm algorithm;

    private Node3D startNode;
    private Node3D goalNode;
    private Node3D[][][] grid;

    public PathfindingService(Node3D startNode, Node3D goalNode,Node3D[][][] grid) {
        this.startNode = startNode;
        this.goalNode = goalNode;
        this.grid = grid;
    }

    public void setMode(Mode mode){
        stopCurrentAlgorithm();
        switch (mode) {
            case STATIC -> {
                System.out.println("Mode selected");
                algorithm = new StandardAStarAlgorithm();
            }

            case CHASING -> {
                //algorithm =
            }

            case MUDDY -> {
                algorithm = new TerrainAStarAlgorithm();
            }

            case MULTI_START -> {
                //algorithm =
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
    }


}
