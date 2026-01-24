package com.pathfinding.pathfinding3d.runtime;

import com.pathfinding.pathfinding3d.core.EngineTickListener;
import com.pathfinding.pathfinding3d.service.PathfindingService;

public abstract class PathfindingRuntime implements EngineTickListener {

    protected final PathfindingService service;

    protected PathfindingRuntime(PathfindingService service) {
        this.service = service;
    }

    public void onStart() {}

    public void onStop() {}

    @Override
    public abstract void onTick();
}