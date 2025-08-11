package com.wissem.scgestion.controllers.front;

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
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class ListeSeanceController {
    @FXML
    private Label nomcr;

    @FXML
    private Label dureecr;

    @FXML
    private Label descreptioncr;

    @FXML
    private VBox tousleseance;

    @FXML
    private TextField searchField;

    private CourService courService = new CourService();
    private SeanceService seanceService = new SeanceService();

    private Cour cour;
    private List<Seance> allSeances;

    @FXML
    private void initialize() {
        if (cour != null) {
            chargerSeances();
        }
    }

    private void chargerSeances() {
        tousleseance.getChildren().clear();
        allSeances = seanceService.getAllByid(this.cour.getId())
                .stream()
                .sorted(Comparator.comparingInt(Seance::getId).reversed())
                .collect(Collectors.toList());

        afficherSeances(allSeances);
    }

    private void afficherSeances(List<Seance> seances) {
        tousleseance.getChildren().clear();

        if (seances.isEmpty()) {
            Label emptyLabel = new Label("Aucune séance trouvée");
            emptyLabel.getStyleClass().add("no-results");
            tousleseance.getChildren().add(emptyLabel);
            return;
        }

        for (Seance s : seances) {
            tousleseance.getChildren().add(creatSeanceHBox(s));
        }
    }

    public void setCour(Cour cour) {
        this.cour = cour;
        nomcr.setText(cour.getNom());
        dureecr.setText("Durée: " + cour.getDuree());
        descreptioncr.setText(cour.getDescription());
        chargerSeances();
    }

    private HBox creatSeanceHBox(Seance seance) {
        HBox hbox = new HBox();
        hbox.setAlignment(Pos.CENTER_LEFT);
        hbox.setSpacing(15);
        hbox.setPadding(new Insets(10));
        hbox.getStyleClass().add("course-list-item");

        // Icon de la séance
        ImageView icon = new ImageView(new Image(getClass().getResource("/com/wissem/scgestion/imagesW/course_default.jpg").toExternalForm()));
        icon.setFitWidth(40);
        icon.setFitHeight(40);

        // VBox pour les informations textuelles
        VBox infoBox = new VBox(5);
        infoBox.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(infoBox, Priority.ALWAYS);

        // Information de date
        Label dateLabel = new Label("Date: " + seance.getDate().toString());
        dateLabel.getStyleClass().add("title-label");

        // Information du professeur
        Label profLabel = new Label("Professeur: " + seance.getProfesseur());
        profLabel.getStyleClass().add("info-label");

        infoBox.getChildren().addAll(dateLabel, profLabel);

        // Actions (optionnelles)
        HBox actionsBox = new HBox(10);
        actionsBox.setAlignment(Pos.CENTER);

        // Ajouter les composants à la ligne
        hbox.getChildren().addAll(icon, infoBox, actionsBox);

        return hbox;
    }

    @FXML
    private void rechercher() {
        if (allSeances == null) return;

        String searchText = searchField.getText().toLowerCase().trim();

        if (searchText.isEmpty()) {
            afficherSeances(allSeances);
            return;
        }

        List<Seance> filteredSeances = allSeances.stream()
                .filter(seance ->
                        seance.getProfesseur().toLowerCase().contains(searchText) ||
                                seance.getDate().toString().toLowerCase().contains(searchText))
                .collect(Collectors.toList());

        afficherSeances(filteredSeances);
    }

    @FXML
    private void openUix() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wissem/scgestion/front/UI.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Liste des Cours");
            stage.setScene(new Scene(root));
            stage.show();

            // Fermer la fenêtre actuelle (optionnel)
            Stage currentStage = (Stage) nomcr.getScene().getWindow();
            currentStage.close();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible d'ouvrir la page des cours : " + e.getMessage());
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