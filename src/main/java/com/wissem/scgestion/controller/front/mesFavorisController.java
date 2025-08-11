package com.wissem.scgestion.controllers.front;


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
import javafx.scene.control.TextField;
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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;
public class mesFavorisController implements Initializable{

int id_user=1;
    @FXML
    private HBox recenthb;

    @FXML
    private VBox touslecoure;

    @FXML
    private TextField searchField;

    @FXML
    private Label noResultsLabel;

    // INSTANCIATION OBLIGATOIRE
    private final CourService courService = new CourService();

    // Store all courses for filtering
    private List<Cour> allCourses = new ArrayList<>();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Load all courses and store them
        allCourses = courService.getFavorisCours(this.id_user);

        // Sort courses by ID descending
        List<Cour> sortedCourses = allCourses.stream()
                .sorted(Comparator.comparingInt(Cour::getId).reversed())
                .collect(Collectors.toList());

        displayCourses(sortedCourses);
    }

    /**
     * Displays courses in the UI - recent ones at the top and all others in the list below
     * @param courses List of courses to display
     */
    private void displayCourses(List<Cour> courses) {
        // Clear previous content
        recenthb.getChildren().clear();
        touslecoure.getChildren().clear();

        if (courses.isEmpty()) {
            noResultsLabel.setVisible(true);
            return;
        }

        noResultsLabel.setVisible(false);

        // Recent courses (top 3)
        int recentLimit = Math.min(3, courses.size());
        for (int i = 0; i < recentLimit; i++) {
            Cour course = courses.get(i);
            String iconPath = "/com/wissem/scgestion/imagesW/course_default.jpg";
            recenthb.getChildren().add(createCourseCard(course, iconPath));
        }

        // All courses (excluding the recent ones if searching)
        List<Cour> remainingCourses;
        if (!searchField.getText().isEmpty()) {
            // When searching, show all matching results in both sections
            remainingCourses = courses;
        } else {
            // When not searching, only show non-recent courses in the list below
            remainingCourses = courses.stream()
                    .skip(recentLimit)
                    .collect(Collectors.toList());
        }

        for (Cour course : remainingCourses) {
            touslecoure.getChildren().add(createCoursHBox(course));
        }
    }

    /**
     * Handles search functionality
     */
    @FXML
    private void handleSearch() {
        String searchText = searchField.getText().toLowerCase().trim();

        if (searchText.isEmpty()) {
            // If search is cleared, show all courses
            displayCourses(allCourses.stream()
                    .sorted(Comparator.comparingInt(Cour::getId).reversed())
                    .collect(Collectors.toList()));
            return;
        }

        // Filter courses based on search text
        List<Cour> filteredCourses = allCourses.stream()
                .filter(course ->
                        course.getNom().toLowerCase().contains(searchText) ||
                                course.getDescription().toLowerCase().contains(searchText))
                .sorted(Comparator.comparingInt(Cour::getId).reversed())
                .collect(Collectors.toList());

        displayCourses(filteredCourses);
    }

    private AnchorPane createCourseCard(Cour c, String imagePath) {
        AnchorPane card = new AnchorPane();
        card.setPrefSize(210, 150);  // Slightly larger for better readability
        card.getStyleClass().add("course-card");

        // 4) Chargement sécurisé de l'image
        InputStream is = getClass().getResourceAsStream(imagePath);
        if (is == null) {
            System.err.println("❌ Image non trouvée : " + imagePath);
            // Use a fallback image or placeholder
            is = getClass().getResourceAsStream("/com/wissem/scgestion/imagesW/placeholder.png");
            if (is == null) {
                // Create a truly empty placeholder if all else fails
                is = new java.io.ByteArrayInputStream(new byte[0]);
            }
        }

        ImageView icon = new ImageView(new Image(is));
        icon.setFitHeight(44);
        icon.setFitWidth(51);
        icon.setLayoutX(24);
        icon.setLayoutY(10);
        icon.setPreserveRatio(true);

        // 5) Titre (Nom du cours) - increased character limit
        String nom = c.getNom();
        String shortNom = nom.length() > 15 ? nom.substring(0, 15) + "..." : nom;
        Label nameLbl = new Label(shortNom);
        nameLbl.setFont(Font.font("Berlin Sans FB", 14));
        nameLbl.setTextFill(Color.web("#2262c6"));
        nameLbl.setLayoutX(10);
        nameLbl.setLayoutY(65);
        nameLbl.setAlignment(Pos.CENTER_LEFT);

        // 6) Description (increased character limit)
        String description = c.getDescription();
        String shortDesc = description.length() > 20 ? description.substring(0, 20) + "..." : description;
        Label descLbl = new Label(shortDesc);
        descLbl.setFont(Font.font("Arial", 12));
        descLbl.setTextFill(Color.web("#555555"));
        descLbl.setLayoutX(10);
        descLbl.setLayoutY(85);
        descLbl.setWrapText(true);
        descLbl.setMaxWidth(190);  // Wider to accommodate more text

        // 7) Durée
        Label durLbl = new Label("Durée: " + c.getDuree());
        durLbl.setFont(Font.font("Arial", 12));
        durLbl.setTextFill(Color.web("#777777"));
        durLbl.setLayoutX(10);
        durLbl.setLayoutY(115);

        card.getChildren().addAll(icon, nameLbl, descLbl, durLbl);

        // 8) Apply styles from CSS
        card.setOnMouseEntered(e -> card.getStyleClass().add("card-hover"));
        card.setOnMouseExited(e -> card.getStyleClass().remove("card-hover"));
        card.setOnMouseClicked(event -> openCourDetaille(c));

        return card;
    }

    private HBox createCoursHBox(Cour cour) {
        HBox hbox = new HBox();
        hbox.setAlignment(Pos.CENTER_LEFT);
        hbox.getStyleClass().add("course-list-item");
        hbox.setSpacing(10);
        hbox.setPadding(new Insets(8));

        // Course icon
        ImageView icon = new ImageView(new Image(getClass().getResource("/com/wissem/scgestion/imagesW/course_default.jpg").toExternalForm()));
        icon.setFitWidth(35);
        icon.setFitHeight(30);
        icon.setPreserveRatio(true);

        // Course name - more readable styling
        String nom = cour.getNom();
        String shortNom = nom.length() > 20 ? nom.substring(0, 20) + "..." : nom;
        Label titleLabel = new Label(shortNom);
        titleLabel.getStyleClass().add("title-label");
        titleLabel.setMinWidth(150);
        titleLabel.setPrefWidth(150);

        // Duration with icon
        HBox durationBox = new HBox(5);
        durationBox.setAlignment(Pos.CENTER_LEFT);
        ImageView clockIcon = new ImageView(new Image(getClass().getResource("/com/wissem/scgestion/imagesW/icons8_time_machine_30px.png").toExternalForm()));
        clockIcon.setFitWidth(14);
        clockIcon.setFitHeight(14);
        Label dateLabel = new Label(cour.getDuree());
        dateLabel.getStyleClass().add("info-label");
        durationBox.getChildren().addAll(clockIcon, dateLabel);
        durationBox.setMinWidth(100);

        // Description
        String description = cour.getDescription();
        String shortDesc = description.length() > 25 ? description.substring(0, 25) + "..." : description;
        Label descLabel = new Label(shortDesc);
        descLabel.getStyleClass().add("info-label");
        descLabel.setWrapText(true);

        // Container for flexible space
        HBox spacer = new HBox();
        spacer.setMinWidth(10);
        // spacer.setHgrow(javafx.scene.layout.Priority.ALWAYS);

        // Action icons
        HBox actionsBox = new HBox(15);
        actionsBox.setAlignment(Pos.CENTER_RIGHT);

        // Pin icon
        ImageView pin = new ImageView(new Image(getClass().getResource("/com/wissem/scgestion/imagesW/icons8_pin_50px.png").toExternalForm()));
        pin.setFitWidth(18);
        pin.setFitHeight(22);
        pin.getStyleClass().add("action-icon");

        // Options menu icon
        ImageView menu = new ImageView(new Image(getClass().getResource("/com/wissem/scgestion/imagesW/icons8_ellipsis_50px.png").toExternalForm()));
        menu.setFitWidth(18);
        menu.setFitHeight(22);
        menu.getStyleClass().add("action-icon");
        menu.setOnMouseClicked(event -> openCourDetaille(cour));

        actionsBox.getChildren().addAll(pin, menu);

        // Add all components to the row
        hbox.getChildren().addAll(icon, titleLabel, durationBox, descLabel, spacer, actionsBox);

        // Set hbox to grow to container width
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        // Add hover effect
        hbox.setOnMouseEntered(e -> hbox.getStyleClass().add("course-list-item-hover"));
        hbox.setOnMouseExited(e -> hbox.getStyleClass().remove("course-list-item-hover"));
        hbox.setOnMouseClicked(event -> openCourDetaille(cour));

        return hbox;
    }

    private void openCourDetaille(Cour cour) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wissem/scgestion/front/CoursDetaille.fxml"));
            Parent root = loader.load();

            // Pass the course object to the detail controller
            ListeSeanceController controller = loader.getController();
            controller.setCour(cour);

            Stage stage = new Stage();
            stage.setTitle("Détails du cours: " + cour.getNom());
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur d'ouverture de la page : " + e.getMessage());
            e.printStackTrace();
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
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wissem/scgestion/front/UI.fxml"));
            Parent root = loader.load();

            // Get current window
            Stage currentStage = (Stage) recenthb.getScene().getWindow();

            // Set new scene in same window
            currentStage.setScene(new Scene(root));
            currentStage.setTitle("Liste des Cours");
            currentStage.show();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible d'ouvrir la page des cours : " + e.getMessage());
            e.printStackTrace();
        }
    }
    /**
     * Method to add to the UICOntroller class to handle window resize events
     * This should be called from the initialize method
     */
    private void setupResizeListener() {
        // Add listener to scene width changes
        recenthb.sceneProperty().addListener((observable, oldScene, newScene) -> {
            if (newScene != null) {
                // Listen for window width changes
                newScene.windowProperty().addListener((prop, oldWindow, newWindow) -> {
                    if (newWindow != null) {
                        ((Stage) newWindow).widthProperty().addListener((obs, oldWidth, newWidth) -> {
                            adjustLayoutForWidth(newWidth.doubleValue());
                        });

                        // Initial adjustment
                        adjustLayoutForWidth(((Stage) newWindow).getWidth());
                    }
                });
            }
        });
    }

    /**
     * Adjusts the layout based on window width
     * @param width Current window width
     */
    private void adjustLayoutForWidth(double width) {
        if (width <= 500) {
            // Extra small screen adjustments
            recenthb.setSpacing(5);
            touslecoure.setSpacing(3);
        } else if (width <= 700) {
            // Small screen adjustments
            recenthb.setSpacing(8);
            touslecoure.setSpacing(4);
        } else if (width <= 900) {
            // Medium screen adjustments
            recenthb.setSpacing(10);
            touslecoure.setSpacing(5);
        } else {
            // Large screen - default spacing
            recenthb.setSpacing(15);
            touslecoure.setSpacing(5);
        }

        // Force layout refresh
        recenthb.requestLayout();
        touslecoure.requestLayout();
    }
}