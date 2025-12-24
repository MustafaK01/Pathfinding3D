package com.pathfinding.pathfinding3d.ui;

import com.pathfinding.pathfinding3d.core.Node3D;
import com.pathfinding.pathfinding3d.core.StartGoalInitializer;
import com.pathfinding.pathfinding3d.enums.Mode;
import com.pathfinding.pathfinding3d.service.PathfindingService;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.*;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.DrawMode;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Translate;
import javafx.stage.Stage;
import javafx.geometry.Insets;
import java.awt.*;
import javafx.scene.control.Button;
import java.util.List;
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

        startButton.setOnAction(e -> pathfindingService.start());

        resetButton.setOnAction(e -> resetGridAndStartGoal(placer));

        BorderPane root = new BorderPane();
        root.setTop(controlPanel);
        root.setCenter(subScene);
        Scene scene = new Scene(root, 1200, 900);
        primaryStage.setTitle("3D Pathfinding");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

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

        //update
        pathfindingService.updateStartAndGoal(starts.get(0), goals.get(0));
    }


    public static void main(String[] args) {
        launch();
    }
}