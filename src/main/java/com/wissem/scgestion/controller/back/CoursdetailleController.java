package com.wissem.scgestion.controller.back;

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

public class CoursdetailleController {
    @FXML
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

        ImageView pin = new ImageView(new Image(getClass().getResource("/com/wissem/scgestion/images/update.png").toExternalForm()));
        pin.setFitWidth(18);
        pin.setFitHeight(22);
        pin.setOnMouseClicked(event -> openModifierseance(seance));

        ImageView menu = new ImageView(new Image(getClass().getResource("/com/wissem/scgestion/images/supp.jpg").toExternalForm()));
        menu.setFitWidth(18);
        menu.setFitHeight(22);
        menu.setOnMouseClicked(event -> supprimerSeance(seance));

        HBox.setMargin(icon, new Insets(0, 25, 0, 0));
        HBox.setMargin(titleLabel, new Insets(0, 30, 0, 0));
        HBox.setMargin(dateLabel, new Insets(0, 30, 0, 0));
        HBox.setMargin(pin, new Insets(0, 40, 0, 0));

        hbox.getChildren().addAll(icon, titleLabel, dateLabel, pin, menu);
        hbox.setOnMouseEntered(e -> hbox.setStyle("-fx-background-color: #f0f8ff;"));
        hbox.setOnMouseExited(e -> hbox.setStyle("-fx-background-color: transparent;"));

        return hbox;
    }

    private void openModifierseance(Seance seance) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wissem/scgestion/back/ModifierSeance.fxml"));
            Parent root = loader.load();

            ModifierSeanceController controller = loader.getController();
            controller.setSeance(seance);

            Stage stage = new Stage();
            stage.setTitle("Modifier une séance");
            stage.setScene(new Scene(root));
            stage.showAndWait();

            chargerSeances(); // Rafraîchir la liste après modification
        } catch (Exception e) {
            e.printStackTrace(); // <-- Ajoute ceci
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors de la modification : " + e.getMessage());
        }
    }

    private void supprimerSeance(Seance seance) {
        try {
            seanceService.delete(seance);
            showAlert(Alert.AlertType.INFORMATION, "Succès", "Séance supprimée avec succès !");
            chargerSeances();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors de la suppression de la séance : " + e.getMessage());
        }
    }

    @FXML
    private void supprimerCour() {
        try {
            courService.delete(this.cour);
            descreptioncr.getScene().getWindow().hide();
            openUix();
            showAlert(Alert.AlertType.INFORMATION, "Succès", "Cours supprimé avec succès !");

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors de la suppression du cours : " + e.getMessage());
        }
    }

    @FXML
    private void openModifierPage() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wissem/scgestion/back/ModifierCour.fxml"));
            Parent root = loader.load();

            ModifierCourController controller = loader.getController();
            controller.setCour(this.cour);

            Stage stage = new Stage();
            stage.setTitle("Modifier un cours");
            stage.setScene(new Scene(root));
            stage.showAndWait();

            // Actualiser les infos après modif
            setCour(this.cour);

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur d'ouverture de la page : " + e.getMessage());
        }
    }
    @FXML
    private void ajouterSeance(){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wissem/scgestion/back/ajouterSeance.fxml"));
            Parent root = loader.load();

            AjouterSeanceController controller = loader.getController();
            controller.setCour(this.cour);

            Stage stage = new Stage();
            stage.setTitle("Ajouter Seance");
            stage.setScene(new Scene(root));
            stage.showAndWait();
            setCour(this.cour);
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur d'ouverture de la page : " + e.getMessage());
        }
    }
    @FXML
    private void openAjouterCoursPage() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wissem/scgestion/back/AjouterCour.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Ajouter un cours");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible d’ouvrir la page d’ajout : " + e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();
    }
    @FXML
    private void openUix() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wissem/scgestion/back/UI.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Liste Cour ");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible d’ouvrir la page des cours : " + e.getMessage());
        }
    }
}
