package com.pathfinding.pathfinding3d.service;

import com.pathfinding.pathfinding3d.core.Node3D;
import javafx.scene.Node;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;

public class PathfindingService {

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


    public PathfindingService(Node3D startNode, Node3D goalNode,Node3D[][][] grid) {
        this.startNode = startNode;
        this.goalNode = goalNode;
        this.openQueue.add(startNode);
        this.gridSize = grid.length;
        this.grid = grid;
    }

    private Node3D getCostEuclidean(Node3D node){
        if(node==null) return null;
        int xDistance = Math.abs(node.x - startNode.x);
        int yDistance = Math.abs(node.y - startNode.y);
        int zDistance = Math.abs(node.z - startNode.z);
        node.gCost = xDistance + yDistance + zDistance;

        xDistance = Math.abs(node.x - goalNode.x);
        yDistance = Math.abs(node.y - goalNode.y);
        zDistance = Math.abs(node.z - goalNode.z);
        node.hCost = Math.sqrt(xDistance * xDistance + yDistance * yDistance + zDistance * zDistance);
        node.fCost  = node.gCost + node.hCost;
        return node;
    }

    private List<Node3D> getNeighbors(){
        List<Node3D> res = new ArrayList<>();
        int currentNodeX = currentNode.x;
        int currentNodeY = currentNode.y;
        int currentNodeZ = currentNode.z;
        if(currentNodeX-1>=0) res.add(grid[currentNodeX-1][currentNodeY][currentNodeZ]);
        if(currentNodeY-1>=0) res.add(grid[currentNodeX][currentNodeY-1][currentNodeZ]);
        if(currentNodeZ-1>=0) res.add(grid[currentNodeX][currentNodeY][currentNodeZ-1]);
        if(currentNodeX+1<gridSize) res.add(grid[currentNodeX+1][currentNodeY][currentNodeZ]);
        if(currentNodeY+1<gridSize) res.add(grid[currentNodeX][currentNodeY+1][currentNodeZ]);
        if(currentNodeZ+1<gridSize) res.add(grid[currentNodeX][currentNodeY][currentNodeZ+1]);
        return res;
    }

    public void findGoal(){
        if(startNode == null) return;
        while(!openQueue.isEmpty()){
            currentNode = openQueue.poll();
            int currentNodeX = currentNode.x;
            int currentNodeY = currentNode.y;
            int currentNodeZ = currentNode.z;
            if(currentNodeX == goalNode.x && currentNodeY == goalNode.y  && currentNodeZ == goalNode.z){
                System.out.println("Reached\n");
                System.out.println(currentNodeX +" "+ currentNodeY + " "+ currentNodeZ);
                break;
            }
            if(!currentNode.isGoal() && !currentNode.isObstacle() && !currentNode.isStart()){
                currentNode.setColor(Color.GREEN,1,true);
            }
            closedSet.add(currentNode);
            for (Node3D node : getNeighbors()){
                node = getCostEuclidean(node);
                if(!closedSet.contains(node)) openQueue.add(node);
            }
        }
    }

}
