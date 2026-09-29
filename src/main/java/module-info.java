module it.unicam.cs.mpgc.rpg {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.xml;

    opens it.unicam.cs.mpgc.rpg129547.main to javafx.graphics, javafx.fxml;
    opens it.unicam.cs.mpgc.rpg129547.config to javafx.base;
    opens it.unicam.cs.mpgc.rpg129547.gui to javafx.fxml;
    opens it.unicam.cs.mpgc.rpg129547.gui.controllers to javafx.fxml;
}