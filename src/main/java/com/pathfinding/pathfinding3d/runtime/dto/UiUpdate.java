package com.pathfinding.pathfinding3d.runtime.dto;

import com.pathfinding.pathfinding3d.core.Node3D;
import com.pathfinding.pathfinding3d.runtime.model.GridAgent;

import java.util.List;
import java.util.Map;
import java.util.Set;
public class UiUpdate {
    public final Set<Node3D> dirtyNodes;
    public final List<GridAgent> gridAgents;
    public final Map<Integer, Integer> arrivalRank;
    public final Map<Node3D, Integer> intersectionCount;
    public final Map<Node3D, Integer> overlapCount;

    public UiUpdate(Set<Node3D> dirtyNodes,
                    List<GridAgent> gridAgents,
                    Map<Integer, Integer> arrivalRank,
                    Map<Node3D, Integer> intersectionCount,
                    Map<Node3D, Integer> overlapCount) {
        this.dirtyNodes = dirtyNodes;
        this.gridAgents = gridAgents;
        this.arrivalRank = arrivalRank;
        this.intersectionCount = intersectionCount;
        this.overlapCount = overlapCount;
    }
}