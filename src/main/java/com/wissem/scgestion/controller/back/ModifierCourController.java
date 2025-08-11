package com.wissem.scgestion.controllers.back;

import com.wissem.scgestion.model.Cour;
import com.wissem.scgestion.services.CourService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class ModifierCourController {

    @FXML
    private TextField nomField;

    @FXML
    private TextArea descriptionArea;

    @FXML
    private TextField dureeField;

    @FXML
    private Button modifierButton;

    private final CourService courService = new CourService();
    private Cour courToModify;

    @FXML
    private void initialize() {

    }

    public void setCour(Cour cour) {
        this.courToModify = cour;
        nomField.setText(cour.getNom());
        descriptionArea.setText(cour.getDescription());
        dureeField.setText(cour.getDuree());

        modifierButton.setOnAction(event -> modifierCour());
    }

    private void modifierCour() {
        String nom = nomField.getText().trim();
        String description = descriptionArea.getText().trim();
        String duree = dureeField.getText().trim();

        if (nom.isEmpty() || description.isEmpty() || duree.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Erreur de saisie", "Tous les champs sont obligatoires.");
            return;
        }

        courToModify.setNom(nom);
        courToModify.setDescription(description);
        courToModify.setDuree(duree);
        courToModify.setUser_id(1);

        try {
            courService.update(courToModify);
            showAlert(Alert.AlertType.INFORMATION, "Succès", "Cours modifié avec succès !");
            modifierButton.getScene().getWindow().hide(); // Fermer la fenêtre
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors de la modification du cours : " + e.getMessage());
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
