package com.wissem.scgestion.controllers.front;

import com.wissem.scgestion.accessibility.TalkBackService;
import com.wissem.scgestion.accessibility.TalkBackSettingsDialog;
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
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
// Supprimer l'import de AccessibleRole qui cause des problèmes
// import javafx.scene.AccessibleRole;
import javafx.stage.Stage;

import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class UICOntroller implements Initializable {
    private int user_id=1;
    @FXML
    private HBox recenthb;

    @FXML
    private VBox touslecoure;

    @FXML
    private TextField searchField;

    @FXML
    private Label noResultsLabel;

    @FXML
    private MenuButton settingsMenu; // Bouton de paramètres dans la barre de navigation, ajoutez-le à votre UI.fxml

    // INSTANCIATION OBLIGATOIRE
    private final CourService courService = new CourService();

    // Store all courses for filtering
    private List<Cour> allCourses = new ArrayList<>();

    // Service TalkBack
    private TalkBackService talkBackService;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialiser le service TalkBack
        talkBackService = TalkBackService.getInstance();

        // Load all courses and store them
        allCourses = courService.getAll();

        // Sort courses by ID descending
        List<Cour> sortedCourses = allCourses.stream()
                .sorted(Comparator.comparingInt(Cour::getId).reversed())
                .collect(Collectors.toList());

        displayCourses(sortedCourses);

        // Setup accessibility features
        setupAccessibility();

        // Setup resize listener for responsive design
        setupResizeListener();

        // Configuration de TalkBack
        setupTalkBack();

        // Initialiser le menu d'accessibilité dans la barre de navigation
        setupAccessibilityMenu();
    }

    /**
     * Configure le service TalkBack pour cette interface
     */
    private void setupTalkBack() {
        // Activer TalkBack par défaut pour cette page
        if (searchField.getScene() != null) {
            talkBackService.setEnabled(true, searchField.getScene());
        } else {
            // La scène n'est pas encore disponible
            searchField.sceneProperty().addListener((obs, oldScene, newScene) -> {
                if (newScene != null) {
                    talkBackService.setEnabled(true, newScene);
                }
            });
        }

        // Ajouter des écouteurs pour les événements spécifiques à TalkBack
        searchField.addEventHandler(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ENTER) {
                handleSearch();
                talkBackService.announceScreen(String.format("%d cours trouvés",
                        (noResultsLabel.isVisible() ? 0 : touslecoure.getChildren().size() + recenthb.getChildren().size())));
            }
        });
    }

    /**
     * Configure le menu d'accessibilité dans la barre de navigation
     */
    private void setupAccessibilityMenu() {
        // Si nous avons un bouton de paramètres dans la barre de navigation
        if (settingsMenu != null) {
            // Ajouter un séparateur
            javafx.scene.control.SeparatorMenuItem separator = new javafx.scene.control.SeparatorMenuItem();

            // Créer l'élément de menu pour l'accessibilité
            MenuItem accessibilityItem = new MenuItem("Accessibilité TalkBack");

            // Configurer l'accessibilité - MenuItem ne supporte pas setAccessibleRole, setAccessibleText, etc.
            // Utiliser uniquement setId pour identifier l'élément
            accessibilityItem.setId("accessibilityMenuItem");

            // Configurer l'action d'ouverture des paramètres
            accessibilityItem.setOnAction(event -> {
                openTalkBackSettings();
            });

            // Ajouter au menu existant
            settingsMenu.getItems().addAll(separator, accessibilityItem);
        }
    }

    /**
     * Ouvre la fenêtre de configuration TalkBack
     */
    private void openTalkBackSettings() {
        if (searchField.getScene() != null) {
            TalkBackSettingsDialog dialog = new TalkBackSettingsDialog(
                    talkBackService,
                    (Stage) searchField.getScene().getWindow()
            );
            dialog.show();
        }
    }

    /**
     * Configure l'accessibilité pour les utilisateurs de lecteurs d'écran
     */
    private void setupAccessibility() {
        // Configurer les attributs d'accessibilité pour les conteneurs
        // Ne pas utiliser setAccessibleRole qui peut causer des erreurs
        recenthb.setId("recentCoursesList");
        try {
            recenthb.setAccessibleText("Cours récents");
            recenthb.setAccessibleHelp("Liste des cours récemment consultés");
        } catch (Exception e) {
            System.err.println("Erreur de configuration d'accessibilité: " + e.getMessage());
        }

        touslecoure.setId("allCoursesList");
        try {
            touslecoure.setAccessibleText("Tous les cours");
            touslecoure.setAccessibleHelp("Liste complète des cours disponibles");
        } catch (Exception e) {
            System.err.println("Erreur de configuration d'accessibilité: " + e.getMessage());
        }

        searchField.setId("searchField");
        try {
            searchField.setAccessibleText("Champ de recherche");
            searchField.setAccessibleHelp("Tapez votre texte puis appuyez sur Entrée pour rechercher un cours");
        } catch (Exception e) {
            System.err.println("Erreur de configuration d'accessibilité: " + e.getMessage());
        }

        // Aucun résultat
        noResultsLabel.setId("noResultsLabel");
        try {
            noResultsLabel.setAccessibleText("Aucun cours trouvé");
        } catch (Exception e) {
            System.err.println("Erreur de configuration d'accessibilité: " + e.getMessage());
        }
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
            talkBackService.announceScreen("Aucun cours trouvé");
            return;
        }

        noResultsLabel.setVisible(false);

        // Recent courses (top 3)
        int recentLimit = Math.min(3, courses.size());
        for (int i = 0; i < recentLimit; i++) {
            Cour course = courses.get(i);
            String iconPath = "/com/wissem/scgestion/imagesW/course_default.jpg";
            AnchorPane courseCard = createCourseCard(course, iconPath);

            // Configurer les gestes TalkBack pour les cartes de cours récents
            talkBackService.setupTalkBackGestures(courseCard,
                    "Double-tapez pour ouvrir les détails du cours " + course.getNom(),
                    () -> openCourDetaille(course));

            recenthb.getChildren().add(courseCard);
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
            HBox courseHBox = createCoursHBox(course);

            // Configurer les gestes TalkBack pour les lignes de cours
            talkBackService.setupTalkBackGestures(courseHBox,
                    "Double-tapez pour ouvrir les détails du cours " + course.getNom(),
                    () -> openCourDetaille(course));

            touslecoure.getChildren().add(courseHBox);
        }

        // Mettre à jour la liste des éléments focusables après avoir ajouté des cours
        if (searchField.getScene() != null) {
            talkBackService.refreshFocusableElements(searchField.getScene());
        }

        // Annoncer le nombre de cours trouvés
        if (!searchField.getText().isEmpty()) {
            talkBackService.announceScreen(String.format("%d cours trouvés correspondant à votre recherche", courses.size()));
        } else {
            talkBackService.announceScreen(String.format("Affichage de %d cours au total", courses.size()));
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
            talkBackService.announceScreen("Affichage de tous les cours");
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

        // Annoncer le début de la recherche
        talkBackService.announceScreen("Recherche en cours pour : " + searchText);

        displayCourses(filteredCourses);
    }

    private AnchorPane createCourseCard(Cour c, String imagePath) {
        AnchorPane card = new AnchorPane();
        card.setPrefSize(210, 150);  // Slightly larger for better readability
        card.getStyleClass().add("course-card");

        // Accessibilité améliorée pour la carte de cours
        card.setFocusTraversable(true);
        card.setId("course-card-" + c.getId());

        try {
            // Ces méthodes peuvent causer des erreurs dans certaines versions de JavaFX
            // Les envelopper dans un bloc try-catch
            card.setAccessibleText("Cours: " + c.getNom());
            card.setAccessibleHelp("Durée: " + c.getDuree() + ". Description: " + c.getDescription() + ". Appuyez sur ENTRÉE pour voir les détails.");
        } catch (Exception e) {
            System.err.println("Erreur de configuration d'accessibilité: " + e.getMessage());
        }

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

        // Accessibilité pour l'image
        icon.setId("course-icon-" + c.getId());
        try {
            icon.setAccessibleText("Icône du cours");
        } catch (Exception e) {
            System.err.println("Erreur de configuration d'accessibilité: " + e.getMessage());
        }

        // 5) Titre (Nom du cours) - increased character limit
        String nom = c.getNom();
        String shortNom = nom.length() > 15 ? nom.substring(0, 15) + "..." : nom;
        Label nameLbl = new Label(shortNom);
        nameLbl.setFont(Font.font("Berlin Sans FB", 14));
        nameLbl.setTextFill(Color.web("#2262c6"));
        nameLbl.setLayoutX(10);
        nameLbl.setLayoutY(65);
        nameLbl.setAlignment(Pos.CENTER_LEFT);

        // Accessibilité pour le titre
        nameLbl.setId("course-title-" + c.getId());
        try {
            nameLbl.setAccessibleText("Titre: " + c.getNom());
        } catch (Exception e) {
            System.err.println("Erreur de configuration d'accessibilité: " + e.getMessage());
        }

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

        // Accessibilité pour la description
        descLbl.setId("course-desc-" + c.getId());
        try {
            descLbl.setAccessibleText("Description: " + c.getDescription());
        } catch (Exception e) {
            System.err.println("Erreur de configuration d'accessibilité: " + e.getMessage());
        }

        // 7) Durée
        Label durLbl = new Label("Durée: " + c.getDuree());
        durLbl.setFont(Font.font("Arial", 12));
        durLbl.setTextFill(Color.web("#777777"));
        durLbl.setLayoutX(10);
        durLbl.setLayoutY(115);

        // Accessibilité pour la durée
        durLbl.setId("course-duration-" + c.getId());
        try {
            durLbl.setAccessibleText("Durée: " + c.getDuree());
        } catch (Exception e) {
            System.err.println("Erreur de configuration d'accessibilité: " + e.getMessage());
        }

        card.getChildren().addAll(icon, nameLbl, descLbl, durLbl);

        // 8) Apply styles from CSS
        card.setOnMouseEntered(e -> card.getStyleClass().add("card-hover"));
        card.setOnMouseExited(e -> card.getStyleClass().remove("card-hover"));
        card.setOnMouseClicked(event -> {
            talkBackService.announceScreen("Ouverture des détails du cours " + c.getNom());
            openCourDetaille(c);
        });

        return card;
    }

    private HBox createCoursHBox(Cour cour) {
        HBox hbox = new HBox();
        hbox.setAlignment(Pos.CENTER_LEFT);
        hbox.getStyleClass().add("course-list-item");
        hbox.setSpacing(10);
        hbox.setPadding(new Insets(8));

        // Accessibilité améliorée pour la ligne de cours
        hbox.setFocusTraversable(true);
        hbox.setId("course-row-" + cour.getId());
        try {
            hbox.setAccessibleText("Cours: " + cour.getNom());
            hbox.setAccessibleHelp("Durée: " + cour.getDuree() + ". Description: " + cour.getDescription() +
                    ". Utilisez ENTRÉE pour voir les détails ou double-tapez sur mobile.");
        } catch (Exception e) {
            System.err.println("Erreur de configuration d'accessibilité: " + e.getMessage());
        }

        // Course icon
        ImageView icon = new ImageView(new Image(getClass().getResource("/com/wissem/scgestion/imagesW/course_default.jpg").toExternalForm()));
        icon.setFitWidth(35);
        icon.setFitHeight(30);
        icon.setPreserveRatio(true);

        // Accessibilité pour l'icône
        icon.setId("row-icon-" + cour.getId());
        try {
            icon.setAccessibleText("Icône du cours " + cour.getNom());
        } catch (Exception e) {
            System.err.println("Erreur de configuration d'accessibilité: " + e.getMessage());
        }

        // Course name - more readable styling
        String nom = cour.getNom();
        String shortNom = nom.length() > 20 ? nom.substring(0, 20) + "..." : nom;
        Label titleLabel = new Label(shortNom);
        titleLabel.getStyleClass().add("title-label");
        titleLabel.setMinWidth(150);
        titleLabel.setPrefWidth(150);

        // Accessibilité pour le titre
        titleLabel.setId("row-title-" + cour.getId());
        try {
            titleLabel.setAccessibleText("Titre: " + cour.getNom());
        } catch (Exception e) {
            System.err.println("Erreur de configuration d'accessibilité: " + e.getMessage());
        }

        // Duration with icon
        HBox durationBox = new HBox(5);
        durationBox.setAlignment(Pos.CENTER_LEFT);
        ImageView clockIcon = new ImageView(new Image(getClass().getResource("/com/wissem/scgestion/imagesW/icons8_time_machine_30px.png").toExternalForm()));
        clockIcon.setFitWidth(14);
        clockIcon.setFitHeight(14);

        // Accessibilité pour l'icône d'horloge
        clockIcon.setId("clock-icon-" + cour.getId());
        try {
            clockIcon.setAccessibleText("Icône durée");
        } catch (Exception e) {
            System.err.println("Erreur de configuration d'accessibilité: " + e.getMessage());
        }

        Label dateLabel = new Label(cour.getDuree());
        dateLabel.getStyleClass().add("info-label");

        // Accessibilité pour la durée
        dateLabel.setId("duration-label-" + cour.getId());
        try {
            dateLabel.setAccessibleText("Durée: " + cour.getDuree());
        } catch (Exception e) {
            System.err.println("Erreur de configuration d'accessibilité: " + e.getMessage());
        }

        durationBox.getChildren().addAll(clockIcon, dateLabel);
        durationBox.setMinWidth(100);

        // Accessibilité pour le conteneur de durée
        durationBox.setId("duration-box-" + cour.getId());
        try {
            durationBox.setAccessibleText("Information sur la durée");
        } catch (Exception e) {
            System.err.println("Erreur de configuration d'accessibilité: " + e.getMessage());
        }

        // Description
        String description = cour.getDescription();
        String shortDesc = description.length() > 25 ? description.substring(0, 25) + "..." : description;
        Label descLabel = new Label(shortDesc);
        descLabel.getStyleClass().add("info-label");
        descLabel.setWrapText(true);

        // Accessibilité pour la description
        descLabel.setId("row-desc-" + cour.getId());
        try {
            descLabel.setAccessibleText("Description: " + cour.getDescription());
        } catch (Exception e) {
            System.err.println("Erreur de configuration d'accessibilité: " + e.getMessage());
        }

        // Container for flexible space
        HBox spacer = new HBox();
        spacer.setMinWidth(10);

        // Action icons
        HBox actionsBox = new HBox(15);
        actionsBox.setAlignment(Pos.CENTER_RIGHT);

        // Accessibilité pour le conteneur d'actions
        actionsBox.setId("actions-box-" + cour.getId());
        try {
            actionsBox.setAccessibleText("Actions pour ce cours");
        } catch (Exception e) {
            System.err.println("Erreur de configuration d'accessibilité: " + e.getMessage());
        }

        Label space = new Label();

        // Pin icon with accessibility
        ImageView pin = new ImageView(new Image(getClass().getResource("/com/wissem/scgestion/imagesW/icons8_pin_50px.png").toExternalForm()));
        pin.setFitWidth(18);
        pin.setFitHeight(22);
        pin.getStyleClass().add("action-icon");
        pin.setFocusTraversable(true);
        pin.setId("pin-icon-" + cour.getId());
        try {
            pin.setAccessibleText("Ajouter aux favoris");
            pin.setAccessibleHelp("Ajouter ce cours à vos favoris. Appuyez sur ENTRÉE pour ajouter ou double-tapez sur mobile.");
        } catch (Exception e) {
            System.err.println("Erreur de configuration d'accessibilité: " + e.getMessage());
        }

        pin.setOnMouseClicked(event -> {
            talkBackService.announceScreen("Ajout du cours " + cour.getNom() + " aux favoris");
            ajouteraufavoris(cour);
        });

        // Configurer les gestes TalkBack pour l'icône d'épinglage
        talkBackService.setupTalkBackGestures(pin,
                "Double-tapez pour ajouter le cours " + cour.getNom() + " aux favoris",
                () -> ajouteraufavoris(cour));

        // Options menu icon with accessibility
        ImageView menu = new ImageView(new Image(getClass().getResource("/com/wissem/scgestion/imagesW/icons8_ellipsis_50px.png").toExternalForm()));
        menu.setFitWidth(18);
        menu.setFitHeight(22);
        menu.getStyleClass().add("action-icon");
        menu.setFocusTraversable(true);
        menu.setId("menu-icon-" + cour.getId());
        try {
            menu.setAccessibleText("Options du cours");
            menu.setAccessibleHelp("Afficher les options pour ce cours. Appuyez sur ENTRÉE pour ouvrir ou double-tapez sur mobile.");
        } catch (Exception e) {
            System.err.println("Erreur de configuration d'accessibilité: " + e.getMessage());
        }

        menu.setOnMouseClicked(event -> {
            talkBackService.announceScreen("Ouverture des détails du cours " + cour.getNom());
            openCourDetaille(cour);
        });

        // Configurer les gestes TalkBack pour l'icône de menu
        talkBackService.setupTalkBackGestures(menu,
                "Double-tapez pour ouvrir les options du cours " + cour.getNom(),
                () -> openCourDetaille(cour));

        actionsBox.getChildren().addAll(pin, space, menu);

        // Add all components to the row
        hbox.getChildren().addAll(icon, titleLabel, durationBox, descLabel, spacer, actionsBox);

        // Set hbox to grow to container width
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        // Add hover effect and keyboard navigation
        hbox.setOnMouseEntered(e -> hbox.getStyleClass().add("course-list-item-hover"));
        hbox.setOnMouseExited(e -> hbox.getStyleClass().remove("course-list-item-hover"));
        hbox.setOnMouseClicked(event -> {
            talkBackService.announceScreen("Ouverture des détails du cours " + cour.getNom());
            openCourDetaille(cour);
        });

        // Add keyboard handler for this specific row
        hbox.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                talkBackService.announceScreen("Ouverture des détails du cours " + cour.getNom());
                openCourDetaille(cour);
            }
        });

        return hbox;
    }

    private void openCourDetaille(Cour cour) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wissem/scgestion/front/CoursDetaille.fxml"));
            Parent root = loader.load();

            // Pass the course object to the detail controller
            ListeSeanceController controller = loader.getController();
            controller.setCour(cour);

            // Annoncer la transition pour les lecteurs d'écran
            talkBackService.announceScreen("Page des détails du cours " + cour.getNom() + " ouverte");

            Stage stage = new Stage();
            stage.setTitle("Détails du cours: " + cour.getNom());

            // Configure l'accessibilité pour la nouvelle scène
            Scene scene = new Scene(root);

            // Configurer TalkBack pour la nouvelle scène
            talkBackService.setupKeyboardNavigation(scene);

            // Ajouter un écouteur pour la touche Escape
            scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                if (event.getCode() == KeyCode.ESCAPE) {
                    talkBackService.announceScreen("Fermeture de la page des détails");
                    stage.close();
                }
            });

            stage.setScene(scene);

            // Configuration pour activer TalkBack dans la nouvelle fenêtre
            stage.setOnShown(e -> {
                talkBackService.refreshFocusableElements(scene);
                talkBackService.announceScreen("Détails du cours " + cour.getNom() + ". Utilisez TAB pour naviguer.");
            });

            stage.show();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur d'ouverture de la page : " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        // Utiliser le service TalkBack pour afficher une alerte accessible
        talkBackService.showAccessibleAlert(alertType, title, message);
    }

    private void ajouteraufavoris(Cour cour){
        System.out.println(cour.getId());

        // Annoncer le début de l'action
        talkBackService.announceScreen("Ajout du cours " + cour.getNom() + " aux favoris en cours...");

        boolean test = courService.ajouteraufavoris(this.user_id, cour.getId());
        if (test) {
            showAlert(Alert.AlertType.INFORMATION, "Succès", "Cours ajouté aux favoris avec succès !");
        }
        else {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors de l'ajout aux favoris");
        }
    }

    @FXML
    private void openUix() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wissem/scgestion/front/UI.fxml"));
            Parent root = loader.load();

            // Get current window
            Stage currentStage = (Stage) recenthb.getScene().getWindow();

            // Annoncer la transition
            talkBackService.announceScreen("Retour à la page principale des cours");

            // Set new scene in same window
            Scene newScene = new Scene(root);
            currentStage.setScene(newScene);
            currentStage.setTitle("Liste des Cours");

            // Configurer TalkBack pour la nouvelle scène
            newScene.addEventHandler(KeyEvent.KEY_PRESSED, event -> {
                if (event.getCode() == KeyCode.F1) {
                    talkBackService.announceHelp();
                    event.consume();
                }
            });

            // Activer TalkBack après le chargement de la scène
            currentStage.setOnShown(e -> {
                talkBackService.setEnabled(true, newScene);
                talkBackService.announceScreen("Page principale des cours. Utilisez TAB pour naviguer.");
            });

            currentStage.show();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible d'ouvrir la page des cours : " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void openFav() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wissem/scgestion/front/cour_favoris.fxml"));
            Parent root = loader.load();

            // Get current window
            Stage currentStage = (Stage) recenthb.getScene().getWindow();

            // Annoncer la transition
            talkBackService.announceScreen("Navigation vers la page des cours favoris");

            // Set new scene in same window
            Scene newScene = new Scene(root);
            currentStage.setScene(newScene);
            currentStage.setTitle("Liste des Cours Favoris");

            // Configurer TalkBack pour la nouvelle scène
            newScene.addEventHandler(KeyEvent.KEY_PRESSED, event -> {
                if (event.getCode() == KeyCode.F1) {
                    talkBackService.announceHelp();
                    event.consume();
                }
            });

            // Activer TalkBack après le chargement de la scène
            currentStage.setOnShown(e -> {
                talkBackService.setEnabled(true, newScene);
                talkBackService.announceScreen("Page des cours favoris. Utilisez TAB pour naviguer.");
            });

            currentStage.show();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible d'ouvrir la page des cours Favoris : " + e.getMessage());
            e.printStackTrace();
        }
    }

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

                // Configure les raccourcis clavier d'accessibilité pour la scène
                newScene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                    if (event.isControlDown() && event.getCode() == KeyCode.F) {
                        // Ctrl+F: activer la recherche
                        searchField.requestFocus();
                        talkBackService.announceScreen("Recherche activée. Saisissez votre texte et appuyez sur Entrée pour rechercher.");
                        event.consume();
                    } else if (event.isControlDown() && event.getCode() == KeyCode.H) {
                        // Ctrl+H: aide d'accessibilité
                        talkBackService.announceHelp();
                        event.consume();
                    } else if (event.isControlDown() && event.getCode() == KeyCode.HOME) {
                        // Ctrl+Home: aller au début
                        talkBackService.refreshFocusableElements(newScene);
                        if (newScene.getFocusOwner() != null) {
                            talkBackService.announceScreen("Navigation au début de la page");
                        }
                        event.consume();
                    } else if (event.isControlDown() && event.getCode() == KeyCode.END) {
                        // Ctrl+End: aller à la fin
                        talkBackService.refreshFocusableElements(newScene);
                        if (newScene.getFocusOwner() != null) {
                            talkBackService.announceScreen("Navigation à la fin de la page");
                        }
                        event.consume();
                    } else if (event.getCode() == KeyCode.F11) {
                        // F11: Activer/désactiver TalkBack
                        boolean enabled = !talkBackService.isEnabled();
                        talkBackService.setEnabled(enabled, newScene);
                        event.consume();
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

        // Mettre à jour l'information pour les lecteurs d'écran
        String screenSizeInfo = width <= 500 ? "petit écran" :
                width <= 700 ? "écran moyen" :
                        width <= 900 ? "grand écran" : "très grand écran";

        // Annoncer le changement de disposition
        talkBackService.announceScreen("Disposition ajustée pour " + screenSizeInfo);
    }

    /**
     * Active ou désactive le mode TalkBack
     * Cette méthode peut être liée à un bouton dans l'interface
     */
    @FXML
    private void toggleTalkBack() {
        if (searchField.getScene() != null) {
            boolean currentState = talkBackService.isEnabled();
            talkBackService.setEnabled(!currentState, searchField.getScene());
        }
    }
}