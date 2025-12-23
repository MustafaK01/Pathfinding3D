package com.pathfinding.pathfinding3d.service;

import com.pathfinding.pathfinding3d.core.Node3D;
import javafx.scene.paint.Color;

import javax.swing.Timer;
import java.util.*;

public class StandardAStarAlgorithm implements PathfindingAlgorithm{

    private boolean isSearchRunning = true;
    private Timer timer;
    private Node3D startNode,goalNode,currentNode;
    PriorityQueue<Node3D> openQueue = new PriorityQueue<>(
            (a, b) -> {
                int cmp = Double.compare(a.fCost, b.fCost);
                if (cmp != 0) return cmp;
                // if(a.fCost == b.fCost)
                return Double.compare(a.hCost, b.hCost);
            }
    );
    HashSet<Node3D> closedSet = new HashSet<>();
    private int gridSize;
    Node3D[][][] grid;

    @Override
    public void init(Node3D start, Node3D goal, Node3D[][][] grid) {

        this.startNode = start;
        this.goalNode = goal;
        this.grid = grid;
        this.gridSize = grid.length;
        this.isSearchRunning = true;

        this.openQueue.clear();
        this.closedSet.clear();

        this.openQueue.add(startNode);
    }

    @Override
    public boolean start() {
        findGoal();
        return true;
    }

    @Override
    public void stop() {
        isSearchRunning = false;
        if (timer != null && timer.isRunning()) timer.stop();
    }

    protected void findGoal(){
        if(startNode == null || goalNode == null) return;
        startNode.gCost = 0;
        startNode.hCost = getCostManhattan(startNode, goalNode);
        startNode.fCost = startNode.gCost + startNode.hCost;

        if (timer != null && timer.isRunning()) timer.stop();
        timer = new Timer(50, e -> findNeighbors());
        timer.start();
    }

    protected void findNeighbors(){
        if(openQueue.isEmpty() || !isSearchRunning) {
            if(timer != null) timer.stop();
            return;
        }
        currentNode = openQueue.poll();
        int currentNodeX = currentNode.x;
        int currentNodeY = currentNode.y;
        int currentNodeZ = currentNode.z;
        if(currentNodeX == goalNode.x && currentNodeY == goalNode.y  && currentNodeZ == goalNode.z){
            System.out.println("Reached\n");
            System.out.println(currentNodeX +" "+ currentNodeY + " "+ currentNodeZ);
            drawPath(currentNode);
            isSearchRunning = false;
            return;
        }
        if(!currentNode.isStart()){
            currentNode.setColor(Color.GREEN,1,true);
        }
        closedSet.add(currentNode);
        for (Node3D neighborNode : getNeighbors()){
            if(closedSet.contains(neighborNode)) continue;
            double newPathCost = this.getStepCost(currentNode,neighborNode);
            if (newPathCost < neighborNode.gCost) {
                neighborNode.gCost = newPathCost;
                neighborNode.hCost = getCostManhattan(neighborNode, goalNode);
                neighborNode.fCost = neighborNode.gCost + neighborNode.hCost;
                neighborNode.setParentNode(currentNode);
                if (!neighborNode.isOpen()) {
                    openQueue.add(neighborNode);
                    neighborNode.setOpen(true);
                } else {
                    openQueue.remove(neighborNode);
                    openQueue.add(neighborNode);
                }
            }
        }
    }

    public void drawPath(Node3D node) {
        if (node == null) return;
        Node3D current = node;
        while (current != null) {
            if(!current.isStart() && !current.isGoal()){
                current.setColor(Color.BLUE, 1, true);
            }
            current = current.getParentNode();
        }
    }


    protected double getCostManhattan(Node3D a, Node3D b) {
        double dx = Math.abs(a.x - b.x);
        double dy = Math.abs(a.y - b.y);
        double dz = Math.abs(a.z - b.z);
        return  (dx + dy + dz);
    }

    private List<Node3D> getNeighbors(){
        List<Node3D> res = new ArrayList<>();
        int currentNodeX = currentNode.x;
        int currentNodeY = currentNode.y;
        int currentNodeZ = currentNode.z;
        if(currentNodeX-1>=0 && !grid[currentNodeX-1][currentNodeY][currentNodeZ].isObstacle()) res.add(grid[currentNodeX-1][currentNodeY][currentNodeZ]);
        if(currentNodeY-1>=0 && !grid[currentNodeX][currentNodeY-1][currentNodeZ].isObstacle()) res.add(grid[currentNodeX][currentNodeY-1][currentNodeZ]);
        if(currentNodeZ-1>=0 && !grid[currentNodeX][currentNodeY][currentNodeZ-1].isObstacle()) res.add(grid[currentNodeX][currentNodeY][currentNodeZ-1]);
        if(currentNodeX+1<gridSize && !grid[currentNodeX+1][currentNodeY][currentNodeZ].isObstacle()) res.add(grid[currentNodeX+1][currentNodeY][currentNodeZ]);
        if(currentNodeY+1<gridSize && !grid[currentNodeX][currentNodeY+1][currentNodeZ].isObstacle()) res.add(grid[currentNodeX][currentNodeY+1][currentNodeZ]);
        if(currentNodeZ+1<gridSize && !grid[currentNodeX][currentNodeY][currentNodeZ+1].isObstacle()) res.add(grid[currentNodeX][currentNodeY][currentNodeZ+1]);
        return res;
    }

    protected double getStepCost(Node3D curr, Node3D neighbor){
        return 1;
    }

}
