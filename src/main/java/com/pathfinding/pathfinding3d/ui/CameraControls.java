package com.pathfinding.pathfinding3d.ui;

import javafx.scene.Scene;
import javafx.scene.SubScene;
import javafx.scene.input.ScrollEvent;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Translate;

public class CameraControls {

    private double anchorX, anchorY;
    private double anchorAngleX = 0;
    private double anchorAngleY = 0;
    private final Rotate rotateX;
    private final Rotate rotateY;
    private final Translate translateZ;

    public CameraControls(SubScene scene, Rotate rotateX, Rotate rotateY, Translate translateZ) {
        this.rotateX = rotateX;
        this.rotateY = rotateY;
        this.translateZ = translateZ;
        initMouseControl(scene);
    }

    private void initMouseControl(SubScene scene) {
        scene.setOnMousePressed(event -> {
            anchorX = event.getSceneX();
            anchorY = event.getSceneY();
            anchorAngleX = rotateX.getAngle();
            anchorAngleY = rotateY.getAngle();
        });

        scene.setOnMouseDragged(event -> {
            rotateX.setAngle(anchorAngleX - (anchorY - event.getSceneY()));
            rotateY.setAngle(anchorAngleY + (anchorX - event.getSceneX()));
        });

        scene.addEventHandler(ScrollEvent.SCROLL, event -> {
            translateZ.setZ(translateZ.getZ() + event.getDeltaY() * 0.1);
        });
    }
}