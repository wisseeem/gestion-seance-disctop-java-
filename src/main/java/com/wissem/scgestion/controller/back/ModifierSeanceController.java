package com.wissem.scgestion.controller.back;

import com.wissem.scgestion.model.Seance;
import com.wissem.scgestion.services.SeanceService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.Date;
import java.time.LocalDate;
import java.time.ZoneId;

public class ModifierSeanceController {

    @FXML
    private DatePicker datePicker;

    @FXML
    private TextField professeurField;

    private Seance seanceToModify; // L'instance à modifier

    private final SeanceService seanceService = new SeanceService();

    public void setSeance(Seance seance) {
        this.seanceToModify = seance;

        LocalDate localDate = ((java.sql.Date) seance.getDate()).toLocalDate();
        datePicker.setValue(localDate);
        professeurField.setText(seance.getProfesseur());
    }

    @FXML
    private void handleModifier() {
        LocalDate selectedDate = datePicker.getValue();
        String professeur = professeurField.getText();

        if (selectedDate == null || professeur.isEmpty()) {
            showAlert("Veuillez remplir tous les champs.");
            return;
        }

        seanceToModify.setDate(Date.valueOf(selectedDate));
        seanceToModify.setProfesseur(professeur);

        seanceService.update(seanceToModify);
        showAlert("Séance modifiée avec succès.");

        // Fermer la fenêtre après modification
        Stage stage = (Stage) datePicker.getScene().getWindow();
        stage.close();
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Modification Séance");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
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
        }
    }
}
