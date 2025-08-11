module com.wissem.scgestion {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;
    requires javafx.media;
    // Ajouter les modules Apache POI pour Excel
    requires org.apache.poi.poi;
    requires org.apache.poi.ooxml;
    requires org.apache.commons.io;
    requires org.apache.commons.collections4;
    requires itextpdf;
    requires com.sun.jna.platform;

    opens com.wissem.scgestion to javafx.fxml;
    exports com.wissem.scgestion;
    opens com.wissem.scgestion.model to javafx.base;
    exports com.wissem.scgestion.model;
    opens com.wissem.scgestion.controllers.back to javafx.fxml;
    opens com.wissem.scgestion.controllers.front to javafx.fxml;

    // Ouvrir le package d'accessibilité pour JavaFX
    opens com.wissem.scgestion.accessibility to javafx.base, javafx.media;
}