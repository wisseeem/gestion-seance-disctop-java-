package com.wissem.scgestion.controller.front;

import com.wissem.scgestion.controller.back.AjouterSeanceController;
import com.wissem.scgestion.controller.back.ModifierCourController;
import com.wissem.scgestion.controller.back.ModifierSeanceController;
import com.wissem.scgestion.model.Cour;
import com.wissem.scgestion.model.Seance;
import com.wissem.scgestion.services.CourService;
import com.wissem.scgestion.services.SeanceService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
public class ListeSeanceController { @FXML
private Label nomcr;

    @FXML
    private Label dureecr;

    @FXML
    private Label descreptioncr;

    @FXML
    private VBox tousleseance;

    private CourService courService = new CourService();
    private SeanceService seanceService = new SeanceService();

    private Cour cour;

    @FXML
    private void initialize() {
        if (cour != null) {
            chargerSeances();
        }
    }

    private void chargerSeances() {
        tousleseance.getChildren().clear();
        List<Seance> sorted = seanceService.getAllByid(this.cour.getId())
                .stream()
                .sorted(Comparator.comparingInt(Seance::getId).reversed())
                .collect(Collectors.toList());

        for (Seance s : sorted) {
            tousleseance.getChildren().add(creatSeanceHBox(s));
        }
    }

    public void setCour(Cour cour) {
        this.cour = cour;
        nomcr.setText(cour.getNom());
        dureecr.setText(cour.getDuree());
        descreptioncr.setText(cour.getDescription());
        chargerSeances();
    }

    private HBox creatSeanceHBox(Seance seance) {
        HBox hbox = new HBox();
        hbox.setAlignment(Pos.CENTER_LEFT);
        hbox.setSpacing(10);
        hbox.setPadding(new Insets(5));

        ImageView icon = new ImageView(new Image(getClass().getResource("/com/wissem/scgestion/images/course_default.jpg").toExternalForm()));
        icon.setFitWidth(35);
        icon.setFitHeight(30);

        Label titleLabel = new Label(seance.getDate().toString());
        titleLabel.setTextFill(Color.web("#aeb2c3"));
        titleLabel.setFont(Font.font("Berlin Sans FB", 14));

        Label dateLabel = new Label(seance.getProfesseur());
        dateLabel.setTextFill(Color.web("#aeb2c3"));
        dateLabel.setFont(Font.font("Berlin Sans FB", 14));


        HBox.setMargin(icon, new Insets(0, 25, 0, 0));
        HBox.setMargin(titleLabel, new Insets(0, 30, 0, 0));
        HBox.setMargin(dateLabel, new Insets(0, 30, 0, 0));

        hbox.getChildren().addAll(icon, titleLabel, dateLabel);
        hbox.setOnMouseEntered(e -> hbox.setStyle("-fx-background-color: #f0f8ff;"));
        hbox.setOnMouseExited(e -> hbox.setStyle("-fx-background-color: transparent;"));

        return hbox;
    }



    @FXML
    private void openUix() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wissem/scgestion/front/UI.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Liste Cour ");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible d’ouvrir la page des cours : " + e.getMessage());
        }


    }


    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();
    }
}
