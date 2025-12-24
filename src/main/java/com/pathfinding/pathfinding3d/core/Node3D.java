package com.pathfinding.pathfinding3d.core;

import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import javafx.scene.shape.DrawMode;

public class Node3D extends Box {

    public int x, y, z;
    public double fCost,hCost,gCost;
    private PhongMaterial material;
    private boolean isObstacle, isStart, isGoal, isChecked, isOpen;
    private Node3D parentNode;
    private Terrain terrain;

    public Node3D(int x, int y, int z, double size) {
        super(size, size, size);
        this.x = x;
        this.y = y;
        this.z = z;
        this.isObstacle = false;
        this.isStart = false;
        this.isGoal = false;
        this.isChecked = false;
        this.isOpen = false;
        this.setDrawMode(DrawMode.LINE);
        this.gCost = Double.POSITIVE_INFINITY;
        this.fCost = Double.POSITIVE_INFINITY;
        this.hCost = 0;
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

    public void setColor(Color color, double opacity,boolean isFilled) {
        Color newColor = new Color(color.getRed(), color.getGreen(), color.getBlue(), opacity);
        this.material.setDiffuseColor(newColor);
        checkSpecular();
        this.setDrawMode(DrawMode.FILL);
    }

    private void checkSpecular() {
        if (this.getDrawMode() == DrawMode.FILL) {
            this.material.setSpecularColor(Color.WHITE);
        } else {
            this.material.setSpecularColor(null);
        }
    }

    public boolean isObstacle() {
        return isObstacle;
    }

    public void setObstacle(boolean obstacle) {
        isObstacle = obstacle;
    }

    public boolean isStart() {
        return isStart;
    }

    public void setStart(boolean start) {
        isStart = start;
    }

    public boolean isGoal() {
        return isGoal;
    }

    public void setGoal(boolean goal) {
        isGoal = goal;
    }

    public boolean isChecked() {
        return isChecked;
    }

    public void setChecked(boolean checked) {
        isChecked = checked;
    }

    public boolean isOpen() {
        return isOpen;
    }

    public void setOpen(boolean open) {
        isOpen = open;
    }

    public Node3D getParentNode() {
        return parentNode;
    }

    public void setParentNode(Node3D parent) {
        this.parentNode = parent;
    }

    public Terrain getTerrain() {
        return terrain;
    }

    public void setTerrain(Terrain terrain) {
        this.terrain = terrain;
    }
}