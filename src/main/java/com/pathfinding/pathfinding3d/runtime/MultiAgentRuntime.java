package com.pathfinding.pathfinding3d.runtime;

import com.pathfinding.pathfinding3d.behavior.goal.GoalMovementStrategy;
import com.pathfinding.pathfinding3d.core.Direction3D;
import com.pathfinding.pathfinding3d.core.Node3D;
import com.pathfinding.pathfinding3d.runtime.dto.UiUpdate;
import com.pathfinding.pathfinding3d.runtime.model.GridAgent;
import com.pathfinding.pathfinding3d.service.planner.AStarPlanner;
import com.pathfinding.pathfinding3d.service.PathfindingService;

import com.pathfinding.pathfinding3d.service.planner.PathResult;
import javafx.application.Platform;

import java.util.*;
import java.util.function.Consumer;

public class MultiAgentRuntime extends PathfindingRuntime{

    private final Node3D[][][] grid;
    private final List<GridAgent> gridAgents;
    private final GoalMovementStrategy goalMovement;

    private Node3D goal;
    private boolean goalFrozen = false;

    private final AStarPlanner aStarPlanner;
    private final Map<Node3D, Integer> intersectionCount = new HashMap<>();
    private final Map<Node3D, Integer> overlapCount = new HashMap<>();

    private final Map<Integer, Integer> arrivalRank = new LinkedHashMap<>();
    private int rankCounter = 0;

    private final Set<Node3D> dirty = new HashSet<>();
    private final Consumer<UiUpdate> uiConsumer;

    private final int replanCooldownTicks = 3;
    private int tick = 0;
    private boolean goalChanged = false;

    private final Map<Node3D, Set<Integer>> intersectionByAgent = new HashMap<>();
    private final Map<Node3D, Set<Integer>> overlapByAgent = new HashMap<>();

    public MultiAgentRuntime(PathfindingService service, Node3D[][][] grid, List<GridAgent> gridAgents, Node3D initialGoal, GoalMovementStrategy goalMovement,
                             AStarPlanner aStarPlanner,
                             Consumer<UiUpdate> uiConsumer) {
        super(service);
        this.grid = grid;
        this.gridAgents = gridAgents;
        this.goal = initialGoal;
        this.goalMovement = goalMovement;
        this.aStarPlanner = aStarPlanner;
        this.uiConsumer = uiConsumer;
    }

    @Override
    public void onStart() {
        tick = 0;
        goalFrozen = false;
        arrivalRank.clear();
        rankCounter = 0;
        intersectionCount.clear();
        overlapCount.clear();
        dirty.clear();
        for (GridAgent gridAgent : gridAgents) {
            gridAgent.resetForRun(goal);
            planFor(gridAgent);
        }
        recomputeOverlap();
        goalChanged = false;
        pushUi();
    }

    @Override
    public void onTick() {
        tick++;
        goalChanged = false;
        if (!goalFrozen && goalMovement != null) {
            Node3D newGoal = goalMovement.nextGoalPos(goal);
            if (newGoal != null && newGoal != goal) {
                goal = newGoal;
                goalChanged = true;
                for (GridAgent a : gridAgents) a.goal = goal;
            }
        }
        boolean anyMoved = false;
        boolean anyPlanned = false;
        for (GridAgent gridAgent : gridAgents) {
            if (!gridAgent.arrived) {
                if (gridAgent.path.isEmpty()) {
                    if (!gridAgent.noPath || goalChanged || shouldReplanNow(gridAgent)) {
                        System.out.println("PATH EMPTY -> replanning agent=" + gridAgent.id + " tick=" + tick);
                        planFor(gridAgent);
                        anyPlanned = true;
                    }
                } else if (goalChanged && shouldReplanNow(gridAgent)) {
                    planFor(gridAgent);
                    anyPlanned = true;
                }
            }
            if (gridAgent.path.isEmpty()) continue;
            Node3D next = gridAgent.path.removeFirst();
            if (next == null) continue;

            int dx = next.x - gridAgent.pos.x;
            int dy = next.y - gridAgent.pos.y;
            int dz = next.z - gridAgent.pos.z;

            Direction3D dir = Direction3D.fromDelta(dx, dy, dz);
            gridAgent.stepLog.add("Step " + (gridAgent.steps + 1) + ": ("
                    + gridAgent.pos.x + "," + gridAgent.pos.y + "," + gridAgent.pos.z + ") -> "
                    + dir + " -> (" + next.x + "," + next.y + "," + next.z + ")");
            gridAgent.pos = next;
            gridAgent.steps++;
            anyMoved = true;
            if (gridAgent.visit(next)) {
                intersectionCount.merge(next, 1, Integer::sum);
                intersectionByAgent.computeIfAbsent(next, k -> new HashSet<>()).add(gridAgent.id);
                dirty.add(next);
            }
            if (gridAgent.pos == goal) {
                gridAgent.arrived = true;
                arrivalRank.putIfAbsent(gridAgent.id, ++rankCounter);
                goalFrozen = true;
            }
        }
        if ((anyMoved || anyPlanned || goalChanged) && tick % 2 == 0) {
            recomputeOverlap();
        }
        if (tick % 20 == 0) {
            int interMismatches = 0;
            int maxInter = 0;
            for (var e : intersectionCount.entrySet()) {
                Node3D n = e.getKey();
                int counted = e.getValue();
                int actual = intersectionByAgent.getOrDefault(n, Set.of()).size();
                if (counted != actual) interMismatches++;
                maxInter = Math.max(maxInter, counted);
            }
            int overlapMismatches = 0;
            int maxOverlap = 0;
            for (var e : overlapCount.entrySet()) {
                Node3D n = e.getKey();
                int counted = e.getValue();
                int actual = overlapByAgent.getOrDefault(n, Set.of()).size();
                if (counted != actual) overlapMismatches++;
                maxOverlap = Math.max(maxOverlap, counted);
            }
            long arrivedCnt = gridAgents.stream().filter(a -> a.arrived).count();
            long noPathCnt  = gridAgents.stream().filter(a -> a.noPath).count();
            long movingCnt  = gridAgents.stream().filter(a -> !a.arrived && !a.path.isEmpty()).count();

            //------------------
            System.out.println(
                    "[DBG tick=" + tick + "] "
                            + "INTER: nodes=" + intersectionCount.size()
                            + " max=" + maxInter
                            + " mismatches=" + interMismatches
                            + " | OVERLAP: nodes=" + overlapCount.size()
                            + " max=" + maxOverlap
                            + " mismatches=" + overlapMismatches
                            + " | AGENTS: moving=" + movingCnt
                            + " arrived=" + arrivedCnt
                            + " noPath=" + noPathCnt
                            + " | dirty=" + dirty.size()
            );

        }

        pushUi();
    }


    private boolean shouldReplanNow(GridAgent gridAgent) {
        return tick - gridAgent.lastReplanTick >= replanCooldownTicks;
    }

    private void planFor(GridAgent gridAgent) {
        System.out.println("PLAN start agent=" + gridAgent.id + " from=(" + gridAgent.pos.x + "," + gridAgent.pos.y + "," + gridAgent.pos.z + ")"
                + " to=(" + goal.x + "," + goal.y + "," + goal.z + ")"
                + " tick=" + tick);
        PathResult res = aStarPlanner.findPath(gridAgent.pos, goal, grid);
        int pathLen = (res == null || res.path == null) ? -1 : res.path.size();
        System.out.println("PLAN done agent=" + gridAgent.id + " pathLen=" + pathLen + " cost=" + (res == null ? Double.NaN : res.totalCost)
                + " expanded=" + (res == null ? -1 : res.expanded));

        gridAgent.replans++;
        gridAgent.lastReplanTick = tick;
        if (res == null || res.path == null || res.path.size() <= 1) {
            gridAgent.setNewPath(List.of());
            gridAgent.noPath = true;
            return;
        }
        gridAgent.noPath = false;
        gridAgent.setNewPath(res.path);
        for (Node3D node : res.path) dirty.add(node);
    }

    private void recomputeOverlap() {
        overlapCount.clear();
        overlapByAgent.clear();
        for (GridAgent gridAgent : gridAgents) {
            for (Node3D n : gridAgent.path) overlapByAgent.computeIfAbsent(n, k -> new HashSet<>()).add(gridAgent.id);
        }
        for (var e : overlapByAgent.entrySet()) {
            int k = e.getValue().size();
            if (k >= 2) {
                overlapCount.put(e.getKey(), k);
                dirty.add(e.getKey());
            }
        }
    }

    private void pushUi() {
        if (uiConsumer == null) return;
        UiUpdate upd = new UiUpdate(new HashSet<>(dirty),gridAgents,new LinkedHashMap<>(arrivalRank),new HashMap<>(intersectionCount),new HashMap<>(overlapCount));
        dirty.clear();
        Platform.runLater(() -> uiConsumer.accept(upd));
    }

    public Node3D getGoal() { return goal; }
    public boolean isGoalFrozen() { return goalFrozen; }

}
