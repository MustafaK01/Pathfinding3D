package com.pathfinding.pathfinding3d.ui;

import com.pathfinding.pathfinding3d.core.Node3D;
import com.pathfinding.pathfinding3d.core.StartGoalInitializer;
import com.pathfinding.pathfinding3d.core.Terrain;
import com.pathfinding.pathfinding3d.enums.Mode;
import com.pathfinding.pathfinding3d.runtime.dto.UiUpdate;
import com.pathfinding.pathfinding3d.service.PathfindingService;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.*;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.DrawMode;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Translate;
import javafx.stage.Stage;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import java.util.ArrayList;
import java.util.List;
import com.pathfinding.pathfinding3d.runtime.model.GridAgent;

import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;

import java.util.Map;
public class Visualizer extends Application {

    private static final int GRID_SIZE = 25;
    private static final double CUBE_SIZE = 0.5;
    private static final double SPACING = 0.5;

    private Node3D[][][] grid;

    private final Rotate rotateX = new Rotate(20, Rotate.X_AXIS);
    private final Rotate rotateY = new Rotate(-45, Rotate.Y_AXIS);
    private final Translate translateZ = new Translate(0, 0, -90);

    private HBox controlPanel;
    private Button startButton;
    private Button resetButton;
    private ComboBox<Mode> modeSelector;
    private Mode currentMode = Mode.STATIC;
    private PathfindingService pathfindingService;
    private GridInitializer initializer;

    private VBox rightBottomPanel;
    private Text scoreboardText;
    private VBox legendIntersection;
    private VBox legendOverlap;
    private List<Node3D> currentStarts = new ArrayList<>();
    private List<Node3D> currentGoals  = new ArrayList<>();

    @Override
    public void start(Stage primaryStage) {
        Group voxelGroup = new Group();
        initializer = new GridInitializer(GRID_SIZE, CUBE_SIZE, SPACING);

        // create grid
        grid = initializer.createGrid();

        StartGoalInitializer placer = new StartGoalInitializer();
        List<Node3D> starts = placer.placeStarts(grid, 1);
        List<Node3D> goals  = placer.placeGoals(grid, 1);
        Node3D startNode = starts.get(0);
        Node3D goalNode  = goals.get(0);
        // add cubes
        for (int x = 0; x < GRID_SIZE; x++) {
            for (int y = 0; y < GRID_SIZE; y++) {
                for (int z = 0; z < GRID_SIZE; z++) {
                    voxelGroup.getChildren().add(grid[x][y][z]);
                }
            }
        }

        Group world = new Group(voxelGroup);
        world.getTransforms().addAll(rotateY, rotateX);

        SubScene subScene = new SubScene(world, 1200, 900, true, SceneAntialiasing.BALANCED);
        subScene.setFill(Color.rgb(15, 15, 15));

        PerspectiveCamera camera = new PerspectiveCamera(true);
        camera.setNearClip(0.1);
        camera.setFarClip(10000.0);
        camera.getTransforms().add(translateZ);
        subScene.setCamera(camera);

        new CameraControls(subScene, rotateX, rotateY, translateZ);

        pathfindingService = new PathfindingService(startNode, goalNode, grid);
        pathfindingService.setMode(currentMode);
        modeSelector = new ComboBox<>();
        modeSelector.getItems().addAll(Mode.values());
        modeSelector.setValue(currentMode);

        startButton = new Button("Start");
        resetButton = new Button("Reset");

        HBox controlPanel = new HBox(10, modeSelector, startButton, resetButton);
        controlPanel.setPadding(new Insets(10));
        controlPanel.setAlignment(Pos.CENTER_LEFT);


        modeSelector.valueProperty().addListener((obs, oldMode, newMode) -> {
            currentMode = newMode;
            pathfindingService.stopCurrentAlgorithm();
            resetGridAndStartGoal(placer);
            pathfindingService.setMode(newMode);
        });

        //pathfinding service mode selection ?
        startButton.setOnAction(e -> {
            if (currentMode == Mode.MULTI_START) {
                if (currentStarts == null || currentStarts.isEmpty() || currentGoals == null || currentGoals.isEmpty()) return;
                Node3D goal = currentGoals.get(0);
                pathfindingService.startMultiStartTraffic(currentStarts, goal, upd -> {
                    repaintTraffic(upd);
                    updateScoreboard(upd);
                });
                return;
            }
            pathfindingService.start();
        });

        resetButton.setOnAction(e -> resetGridAndStartGoal(placer));

        BorderPane root = new BorderPane();
        root.setTop(controlPanel);
        root.setCenter(subScene);

        rightBottomPanel = new VBox(10);
        rightBottomPanel.setPadding(new Insets(10));
        rightBottomPanel.setAlignment(Pos.BOTTOM_RIGHT);
        rightBottomPanel.setMaxWidth(320);
        rightBottomPanel.setStyle("-fx-background-color: rgba(0,0,0,0.45); -fx-background-radius: 10;");

        scoreboardText = new Text("Scoreboard:\n(press Start in MULTI_START)");
        scoreboardText.setFill(Color.WHITE);
        legendIntersection = new VBox(4);
        legendOverlap = new VBox(4);
        Text t1 = new Text("Intersection heat (visited)");
        t1.setFill(Color.WHITE);
        legendIntersection.getChildren().addAll(
                t1,
                legendRow("1", ColorRules.INTERSECTION[0]),
                legendRow("2", ColorRules.INTERSECTION[1]),
                legendRow("3", ColorRules.INTERSECTION[2]),
                legendRow("4", ColorRules.INTERSECTION[3]),
                legendRow("5+", ColorRules.INTERSECTION[4])
        );
        Text t2 = new Text("Overlap (common planned)");
        t2.setFill(Color.WHITE);
        legendOverlap.getChildren().addAll(
                t2,
                legendRow("2", ColorRules.OVERLAP[0]),
                legendRow("3", ColorRules.OVERLAP[1]),
                legendRow("4", ColorRules.OVERLAP[2]),
                legendRow("5+", ColorRules.OVERLAP[3])
        );
        rightBottomPanel.getChildren().addAll(scoreboardText, legendIntersection, legendOverlap);
        BorderPane.setAlignment(rightBottomPanel, Pos.BOTTOM_RIGHT);
        root.setRight(rightBottomPanel);
        Scene scene = new Scene(root, 1920, 1080);
        primaryStage.setTitle("3D Pathfinding");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    //move this method
    private void resetGridAndStartGoal(StartGoalInitializer placer) {
        pathfindingService.stopCurrentAlgorithm();
        for (int x = 0; x < GRID_SIZE; x++) {
            for (int y = 0; y < GRID_SIZE; y++) {
                for (int z = 0; z < GRID_SIZE; z++) {
                    Node3D node = grid[x][y][z];
                    node.setParentNode(null);
                    node.gCost = Double.POSITIVE_INFINITY;
                    node.hCost = 0;
                    node.fCost = Double.POSITIVE_INFINITY;
                    node.setOpen(false);
                    node.setStart(false);
                    node.setGoal(false);
                    if (node.isObstacle()) {
                        node.setDrawMode(DrawMode.FILL);
                        node.setColor(Color.BLACK);
                    } else {
                        node.setTerrain(null);
                        node.setDrawMode(DrawMode.LINE);
                        node.setColor(Color.rgb(180, 220, 255));
                    }
                }
            }
        }

        initializer.resetTerrain(grid,currentMode);
        if (currentMode == Mode.MUDDY) {
            initializer.createTerrain(grid);
        }

        List<Node3D> starts;
        List<Node3D> goals;
        switch (currentMode) {

            case MULTI_START -> {
                starts = placer.placeStarts(grid, 5);
                goals  = placer.placeGoals(grid, 1);
            }
            case MULTI_GOAL -> {
                starts = placer.placeStarts(grid, 1);
                goals  = placer.placeGoals(grid, 5);
            }
            case CHASING -> {
                starts = placer.placeStarts(grid, 1);
                goals  = placer.placeGoals(grid, 1);
            }
            case MUDDY, STATIC -> {
                starts = placer.placeStarts(grid, 1);
                goals  = placer.placeGoals(grid, 1);
            }

            default -> throw new IllegalStateException("Unhandled mode: " + currentMode);
        }

        currentStarts = starts;
        currentGoals  = goals;
        //update
        pathfindingService.updateStartAndGoal(starts.get(0), goals.get(0));
    }

    //move these methods
    private HBox legendRow(String label, Color color) {
        Rectangle rect = new Rectangle(14, 14, color);
        Text t = new Text(label);
        t.setFill(Color.WHITE);
        HBox row = new HBox(8, rect, t);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private void repaintTraffic(UiUpdate uiUpdate) {
        for (Node3D n : uiUpdate.dirtyNodes) {
            if (n == null || n.isObstacle()) continue;
            if (n.isStart()) {
                n.setColor(Color.RED, 1, true);
                continue;
            }
            if (n.isGoal()) {
                n.setColor(Color.YELLOW, 1, true);
                continue;
            }
            Terrain t = n.getTerrain();
            if (t != null) {
                n.setColor(t.getColor());
                n.setDrawMode(t.getDrawMode());
            } else {
                n.setColor(Color.rgb(180, 220, 255));
                n.setDrawMode(DrawMode.LINE);
            }
            int overlapCountOrDef = uiUpdate.overlapCount.getOrDefault(n, 0);
            Color overlapColor = ColorRules.overlapColor(overlapCountOrDef);
            if (overlapColor != null) {
                n.setColor(overlapColor, 0.90, true);
            }

            int intersectionCountOrDef = uiUpdate.intersectionCount.getOrDefault(n, 0);
            Color intersectionColor = ColorRules.intersectionColor(intersectionCountOrDef);
            if (intersectionColor != null) {
                n.setColor(intersectionColor, 0.95, true);
            }
        }
        for (GridAgent gridAgent : uiUpdate.gridAgents) {
            if (gridAgent == null || gridAgent.pos == null) continue;
            Node3D p = gridAgent.pos;
            if (p.isObstacle() || p.isGoal() || p.isStart()) continue;
            p.setColor(gridAgent.baseColor, 1.0, true);
        }
    }

    private void updateScoreboard(UiUpdate uiUpdate) {
        StringBuilder sb = new StringBuilder();
        sb.append("Scoreboard (arrival rank)\n");
        if (uiUpdate.arrivalRank.isEmpty()) {
            sb.append("(no arrivals yet)\n");
        } else {
            for (Map.Entry<Integer, Integer> e : uiUpdate.arrivalRank.entrySet()) {
                int agentId = e.getKey();
                int rank = e.getValue();
                GridAgent a = uiUpdate.gridAgents.stream().filter(x -> x.id == agentId).findFirst().orElse(null);

                sb.append("#").append(rank).append("  Agent ").append(agentId);
                if (a != null) sb.append(" | steps=").append(a.steps).append(" replans=").append(a.replans);
                sb.append("\n");
            }
        }
        scoreboardText.setText(sb.toString());
    }

    public static void main(String[] args) {
        launch();
    }
}