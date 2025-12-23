package com.pathfinding.pathfinding3d.service;

import com.pathfinding.pathfinding3d.core.Node3D;
import com.pathfinding.pathfinding3d.core.Terrain;
import com.pathfinding.pathfinding3d.core.TerrainLib;

public class TerrainAStarAlgorithm extends StandardAStarAlgorithm{

    @Override
    protected double getStepCost(Node3D from, Node3D neighbor) {
        Terrain terrain = neighbor.getTerrain();
        if (terrain == null) return 1;
        return terrain.getBaseCost();
    }


    @Override
    protected double getCostManhattan(Node3D a, Node3D b) {
        double dx = Math.abs(a.x - b.x);
        double dy = Math.abs(a.y - b.y);
        double dz = Math.abs(a.z - b.z);
        double manhattan = dx + dy + dz;

        double minTerrainCost = TerrainLib.getMinCostTerrain();
        return manhattan * minTerrainCost;
    }

}
