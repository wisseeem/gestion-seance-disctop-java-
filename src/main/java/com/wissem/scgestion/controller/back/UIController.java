package com.wissem.scgestion.controller.back;

import com.wissem.scgestion.model.Cour;
import com.wissem.scgestion.services.CourService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.InputStream;
import java.net.URL;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class UIController implements Initializable {

    @FXML
    private HBox recenthb;
    @FXML
    private VBox touslecoure;
    // 1) INSTANCIATION OBLIGATOIRE
    private final CourService courService = new CourService();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // 2) Récupérer et trier les cours par ID décroissant
        List<Cour> sorted = courService.getAll()
                .stream()
                .sorted(Comparator.comparingInt(Cour::getId).reversed())
                .collect(Collectors.toList());

        // 3) On ne veut que les 3 premiers ; si moins, on s'adapte
        int limit = Math.min(3, sorted.size());
        for (int i = 0; i < limit; i++) {
            Cour c = sorted.get(i);
            String iconPath = "/com/wissem/scgestion/images/course_default.jpg"; // Image statique
            recenthb.getChildren().add(createCourseCard(c, iconPath));
        }

        for (int i=3;i<sorted.size();i++){

            Cour c = sorted.get(i);
            touslecoure.getChildren().add(createCoursHBox(c));

        }

    }

    private AnchorPane createCourseCard(Cour c, String imagePath) {
        AnchorPane card = new AnchorPane();
        card.setPrefSize(191, 140);
        card.getStyleClass().add("course-card");
        card.setEffect(new DropShadow());

        // 4) Chargement sécurisé de l'image
        InputStream is = getClass().getResourceAsStream(imagePath);
        if (is == null) {
            System.err.println("❌ Image non trouvée : " + imagePath);
        }
        ImageView icon = new ImageView(new Image(is));
        icon.setFitHeight(44);
        icon.setFitWidth(51);
        icon.setLayoutX(24);
        icon.setLayoutY(10);
        icon.setPreserveRatio(true);

        // 5) Titre (Nom du cours)
        String Nom = c.getNom();
        String shortNOM = Nom.length() > 10 ? Nom.substring(0, 10) + "..." : Nom;
        Label nameLbl = new Label(shortNOM);
        nameLbl.setFont(Font.font("Berlin Sans FB", 14));
        nameLbl.setTextFill(Color.web("#2262c6"));
        nameLbl.setLayoutX(10);
        nameLbl.setLayoutY(65);
        nameLbl.setAlignment(Pos.CENTER_LEFT);

        // 6) Description (sur deux lignes maxi)
        String description = c.getDescription();
        String shortDesc = description.length() > 10 ? description.substring(0, 10) + "..." : description;
        Label descLbl = new Label(shortDesc);
        descLbl.setFont(Font.font("Arial", 12));
        descLbl.setTextFill(Color.web("#555555"));
        descLbl.setLayoutX(10);
        descLbl.setLayoutY(85);
        descLbl.setWrapText(true);
        descLbl.setMaxWidth(170);

        // 7) Durée
        Label durLbl = new Label("Durée: " + c.getDuree());
        durLbl.setFont(Font.font("Arial", 12));
        durLbl.setTextFill(Color.web("#777777"));
        durLbl.setLayoutX(10);
        durLbl.setLayoutY(110);

        card.getChildren().addAll(icon, nameLbl, descLbl, durLbl);

        // 8) Effet visuel au survol
        card.setOnMouseEntered(e ->
                card.setStyle("-fx-background-color: #f0f8ff;")
        );
        card.setOnMouseExited(e ->
                card.setStyle("-fx-background-color: transparent;")
        );
        card.setOnMouseClicked(event -> openCourDetaille(c));

        return card;
    }
    private HBox createCoursHBox(Cour cour) {
        HBox hbox = new HBox();
        hbox.setAlignment(Pos.CENTER_LEFT);
        hbox.setSpacing(10); // petit espacement entre les enfants
        hbox.setPadding(new Insets(5));        // Première icône
        ImageView icon = new ImageView(new Image(getClass().getResource("/com/wissem/scgestion/images/course_default.jpg").toExternalForm()));
        icon.setFitWidth(35);
        icon.setFitHeight(30);

        String Nom = cour.getNom();
        String shortNOM = Nom.length() > 10 ? Nom.substring(0, 10) + "..." : Nom;
        Label titleLabel = new Label(shortNOM);
        titleLabel.setTextFill(Color.web("#aeb2c3"));
        titleLabel.setFont(Font.font("Berlin Sans FB", 14));

        Label dateLabel = new Label(cour.getDuree());
        dateLabel.setTextFill(Color.web("#aeb2c3"));
        dateLabel.setFont(Font.font("Berlin Sans FB", 14));

        String description = cour.getDescription();
        String shortDesc = description.length() > 10 ? description.substring(0, 10) + "..." : description;
        Label sizeLabel = new Label(shortDesc);
        sizeLabel.setTextFill(Color.web("#aeb2c3"));
        sizeLabel.setFont(Font.font("Berlin Sans FB", 14));

        // Icône pin
        ImageView pin = new ImageView(new Image(getClass().getResource("/com/wissem/scgestion/images/icons8_pin_50px.png").toExternalForm()));
        pin.setFitWidth(18);
        pin.setFitHeight(22);

        // Icône menu
        ImageView menu = new ImageView(new Image(getClass().getResource("/com/wissem/scgestion/images/icons8_ellipsis_50px.png").toExternalForm()));
        menu.setFitWidth(18);
        menu.setFitHeight(22);
        menu.setOnMouseClicked(event -> openCourDetaille(cour));

        // Ajout des marges si nécessaire (optionnel)
        HBox.setMargin(icon, new Insets(0, 25, 0, 0));
        HBox.setMargin(titleLabel, new Insets(0, 30, 0, 0));
        HBox.setMargin(dateLabel, new Insets(0, 30, 0, 0));
        HBox.setMargin(sizeLabel, new Insets(0, 30, 0, 0));
        HBox.setMargin(pin, new Insets(0, 40, 0, 0));

        hbox.getChildren().addAll(icon, titleLabel, dateLabel, sizeLabel, pin, menu);
        hbox.setOnMouseEntered(e ->
                hbox.setStyle("-fx-background-color: #f0f8ff;")
        );
        hbox.setOnMouseExited(e ->
                hbox.setStyle("-fx-background-color: transparent;")
        );
        return hbox;
    }
    private void openCourDetaille(Cour cour ){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wissem/scgestion/back/CoursDetaille.fxml"));
            Parent root = loader.load();

            // Tu peux ici passer l'objet cour à ModifierCourController via un setter
             CoursdetailleController controller = loader.getController();
             controller.setCour(cour);

            Stage stage = new Stage();
            stage.setTitle("Cour detaille ");
            stage.setScene(new Scene(root));
            stage.show();
            recenthb.getScene().getWindow().hide();

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur d'ouverture de la page : " + e.getMessage());
        }
    }
    @FXML
    private void openAjouterCoursPage() {
        try {
            recenthb.getScene().getWindow().hide();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wissem/scgestion/back/AjouterCour.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Ajouter Cour ");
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
