module com.wissem.scgestion {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.wissem.scgestion to javafx.fxml;
    exports com.wissem.scgestion;

    opens com.wissem.scgestion.model to javafx.base;
    exports com.wissem.scgestion.model;

    opens com.wissem.scgestion.controller.back to javafx.fxml;
    opens com.wissem.scgestion.controller.front to javafx.fxml;

}
