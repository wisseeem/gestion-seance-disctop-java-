package com.wissem.scgestion.controllers.back;

import com.wissem.scgestion.model.Cour;
import com.wissem.scgestion.services.CourService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class AjouterCourController {

    @FXML
    private TextField nomField;

    @FXML
    private TextArea descriptionArea;

    @FXML
    private TextField dureeField;

    @FXML
    private Button ajouterButton;

    private final CourService courService = new CourService();

    @FXML
    public void initialize() {
        ajouterButton.setOnAction(event -> ajouterCour());
    }

    private void ajouterCour() {
        String nom = nomField.getText().trim();
        String description = descriptionArea.getText().trim();
        String duree = dureeField.getText().trim();

        // Contrôle de saisie
        if (nom.isEmpty() || description.isEmpty() || duree.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Erreur de saisie", "Tous les champs sont obligatoires.");
            return;
        }

        // Validation de la durée (exemple : "1h30", ou juste un entier en minutes)
        Cour cour = new Cour();
        cour.setNom(nom);
        cour.setDescription(description);
        cour.setDuree(duree);
        cour.setUser_id(1);



        try {
            courService.add(cour);
            showAlert(Alert.AlertType.INFORMATION, "Succès", "Cours ajouté avec succès !");
            clearFields();
            ajouterButton.getScene().getWindow().hide();
            openUix();

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors de l'ajout du cours : " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void clearFields() {
        nomField.clear();
        descriptionArea.clear();
        dureeField.clear();
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();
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
