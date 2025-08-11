package com.wissem.scgestion.controllers.back;

import com.wissem.scgestion.model.Cour;
import com.wissem.scgestion.model.Seance;
import com.wissem.scgestion.services.SeanceService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.sql.Date;
import java.time.LocalDate;

public class AjouterSeanceController {

    @FXML
    private DatePicker datePicker;

    @FXML
    private TextField professeurField;
private Cour cour;


    private final SeanceService seanceService = new SeanceService();

    public void setCour(Cour cour) {
        this.cour = cour;

    }

    @FXML
    public void ajouterSeance() {
        try {
            LocalDate localDate = datePicker.getValue();
            String professeur = professeurField.getText();

            if (localDate == null || professeur.isEmpty()) {
                showAlert("Erreur", "Tous les champs doivent être remplis !");
                return;
            }

            Seance seance = new Seance();
            seance.setDate(Date.valueOf(localDate));
            seance.setCour_id(this.cour.getId());
            seance.setProfesseur(professeur);
            seanceService.add(seance);

            showAlert("Succès", "Séance ajoutée avec succès !");
            datePicker.getScene().getWindow().hide();

        } catch (NumberFormatException e) {
            showAlert("Erreur", "L'ID du cours doit être un entier.");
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
        }
    }
    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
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
