package com.pathfinding.pathfinding3d.ui;

import com.pathfinding.pathfinding3d.core.Node3D;
import com.pathfinding.pathfinding3d.service.PathfindingService;
import javafx.application.Application;
import javafx.scene.*;
import javafx.scene.paint.Color;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Translate;
import javafx.stage.Stage;

public class Visualizer extends Application {

    private static final int GRID_SIZE = 25;
    private static final double CUBE_SIZE = 0.5;
    private static final double SPACING = 0.5;

    private Node3D[][][] grid;

    private final Rotate rotateX = new Rotate(20, Rotate.X_AXIS);
    private final Rotate rotateY = new Rotate(-45, Rotate.Y_AXIS);
    private final Translate translateZ = new Translate(0, 0, -90);

    @Override
    public void start(Stage primaryStage) {
        Group voxelGroup = new Group();
        GridInitializer initializer = new GridInitializer(GRID_SIZE, CUBE_SIZE, SPACING);

        // create grid
        grid = initializer.createAndInitializeGrid();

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

        Scene scene = new Scene(world, 1200, 900, true, SceneAntialiasing.BALANCED);
        scene.setFill(Color.rgb(15, 15, 15));

        PerspectiveCamera camera = new PerspectiveCamera(true);
        camera.setNearClip(0.1);
        camera.setFarClip(10000.0);
        camera.getTransforms().add(translateZ);
        scene.setCamera(camera);

        new CameraControls(scene, rotateX, rotateY, translateZ);

        primaryStage.setTitle("3D Pathfinding");
        primaryStage.setScene(scene);
        primaryStage.show();

        PathfindingService pathfindingService = new PathfindingService(initializer.getStartAndGoal()[0] ,initializer.getStartAndGoal()[1], grid);
        pathfindingService.findGoal();

    }

    public static void main(String[] args) {
        launch();
    }
}