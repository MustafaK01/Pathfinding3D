module com.pathfinding.pathfinding3d {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.desktop;


    opens com.pathfinding.pathfinding3d to javafx.fxml;
    exports com.pathfinding.pathfinding3d;
    exports com.pathfinding.pathfinding3d.ui;
    opens com.pathfinding.pathfinding3d.ui to javafx.fxml;
}