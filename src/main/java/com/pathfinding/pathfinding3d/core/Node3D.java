package com.pathfinding.pathfinding3d.core;

import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import javafx.scene.shape.DrawMode;

public class Node3D extends Box {

    public int x, y, z;
    private PhongMaterial material;

    public Node3D(int x, int y, int z, double size) {
        super(size, size, size);
        this.x = x;
        this.y = y;
        this.z = z;

        this.setDrawMode(DrawMode.LINE);

        this.material = new PhongMaterial();
        this.setMaterial(this.material);
    }

    public void setColor(Color color) {
        this.material.setDiffuseColor(color);
        checkSpecular();
    }

    public void setColor(Color color, double opacity) {
        Color newColor = new Color(color.getRed(), color.getGreen(), color.getBlue(), opacity);
        this.material.setDiffuseColor(newColor);
        checkSpecular();
    }

    private void checkSpecular() {
        if (this.getDrawMode() == DrawMode.FILL) {
            this.material.setSpecularColor(Color.WHITE);
        } else {
            this.material.setSpecularColor(null);
        }
    }
}