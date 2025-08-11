package com.wissem.scgestion.controllers.back;

import com.wissem.scgestion.model.Cour;
import com.wissem.scgestion.services.CourService;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.*;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

// Imports pour Excel
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

// Imports JavaFX
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.StageStyle;

// Autres imports
import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Optional;
// Au lieu de:

// Utiliser des imports spécifiques:
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
// Et importer la classe Font explicitement
public class UIController implements Initializable {

    // Logger pour les messages d'erreur
    private static final Logger LOGGER = Logger.getLogger(UIController.class.getName());

    // Pool de threads pour les tâches en arrière-plan
    private final ExecutorService executorService = Executors.newFixedThreadPool(2);

    // Cache pour les images
    private final Map<String, Image> imageCache = new HashMap<>();

    // Composants FXML
    @FXML private BorderPane mainBorderPane;
    @FXML private HBox recenthb;
    @FXML private VBox touslecoure;
    @FXML private TextField searchField;
    @FXML private Label noResultsLabel;
    @FXML private ScrollPane recentScrollPane;

    // Service et données
    private final CourService courService = new CourService();
    private List<Cour> allCoursList = new ArrayList<>();

    // Propriété pour le texte de recherche
    private final StringProperty searchText = new SimpleStringProperty("");

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialisation de l'interface
        setupUIComponents();

        // Chargement des données en arrière-plan
        loadCoursesInBackground();

        // Liaison de la propriété de recherche avec le champ
        searchField.textProperty().bindBidirectional(searchText);
        searchText.addListener((observable, oldValue, newValue) -> handleSearch());
    }

    /**
     * Configure les composants d'interface utilisateur
     */
    private void setupUIComponents() {
        // Message de chargement initial
        noResultsLabel.setText("Chargement des cours...");
        noResultsLabel.setVisible(true);

        // Configuration du champ de recherche
        searchField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                handleSearch();
            }
        });

        // Précharger certaines images courantes
        precacheCommonImages();
    }

    /**
     * Précharge les images couramment utilisées
     */
    private void precacheCommonImages() {
        String[] commonImages = {
                "/com/wissem/scgestion/imagesW/course_default.jpg",
                "/com/wissem/scgestion/imagesW/icons8_pin_50px.png",
                "/com/wissem/scgestion/imagesW/icons8_ellipsis_50px.png",
                "/com/wissem/scgestion/imagesW/icons8_book_64px.png"
        };

        for (String path : commonImages) {
            loadAndCacheImage(path);
        }
    }

    /**
     * Charge une image et la met en cache
     */
    private Image loadAndCacheImage(String imagePath) {
        if (imageCache.containsKey(imagePath)) {
            return imageCache.get(imagePath);
        }

        try {
            InputStream is = getClass().getResourceAsStream(imagePath);
            if (is == null) {
                LOGGER.log(Level.WARNING, "Image non trouvée : {0}", imagePath);
                // Utiliser une image par défaut
                is = getClass().getResourceAsStream("/com/wissem/scgestion/imagesW/icons8_book_64px.png");
                if (is == null) {
                    return null;
                }
            }

            Image image = new Image(is);
            imageCache.put(imagePath, image);
            return image;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erreur de chargement d'image : " + imagePath, e);
            return null;
        }
    }

    /**
     * Charge les cours en arrière-plan
     */
    private void loadCoursesInBackground() {
        Task<List<Cour>> task = new Task<>() {
            @Override
            protected List<Cour> call() {
                try {
                    return courService.getAll()
                            .stream()
                            .sorted(Comparator.comparingInt(Cour::getId).reversed())
                            .collect(Collectors.toList());
                } catch (Exception e) {
                    LOGGER.log(Level.SEVERE, "Erreur lors du chargement des cours", e);
                    throw e;
                }
            }
        };

        task.setOnSucceeded(event -> {
            allCoursList = task.getValue();
            Platform.runLater(() -> loadCoursesDisplay(allCoursList));
        });

        task.setOnFailed(event -> {
            Throwable exception = task.getException();
            LOGGER.log(Level.SEVERE, "Échec du chargement des cours", exception);
            Platform.runLater(() -> {
                noResultsLabel.setText("Erreur de chargement des cours");
                noResultsLabel.setVisible(true);
                showAlert(Alert.AlertType.ERROR, "Erreur",
                        "Impossible de charger les cours: " +
                                (exception != null ? exception.getMessage() : "Erreur inconnue"));
            });
        });

        executorService.submit(task);
    }

    /**
     * Méthode pour charger l'affichage des cours (initial ou après recherche)
     */
    private void loadCoursesDisplay(List<Cour> courses) {
        // Vider les conteneurs
        recenthb.getChildren().clear();
        touslecoure.getChildren().clear();

        // Si aucun cours n'est trouvé
        if (courses.isEmpty()) {
            noResultsLabel.setText("Aucun cours trouvé");
            noResultsLabel.setVisible(true);
            return;
        }

        noResultsLabel.setVisible(false);

        // Créer des transitions parallèles pour une animation fluide
        ParallelTransition recentCardsAnimation = new ParallelTransition();
        ParallelTransition allCoursesAnimation = new ParallelTransition();

        // Afficher les cours récents (3 premiers)
        int limit = Math.min(3, courses.size());
        for (int i = 0; i < limit; i++) {
            Cour c = courses.get(i);
            AnchorPane card = createCourseCard(c);

            // Configurer l'animation
            FadeTransition fadeIn = new FadeTransition(Duration.millis(300), card);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);
            fadeIn.setDelay(Duration.millis(i * 100));  // Animation séquentielle

            recentCardsAnimation.getChildren().add(fadeIn);
            recenthb.getChildren().add(card);
        }

        // Afficher le reste des cours
        for (int i = 0; i < courses.size(); i++) {
            // Skip les 3 premiers cours déjà affichés dans "récents" si on affiche tous les cours
            Cour c = courses.get(i);
            HBox courseRow = createCoursHBox(c);

            // Configurer l'animation
            FadeTransition fadeIn = new FadeTransition(Duration.millis(200), courseRow);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);
            fadeIn.setDelay(Duration.millis(i * 30)); // Plus rapide pour la liste complète

            allCoursesAnimation.getChildren().add(fadeIn);
            touslecoure.getChildren().add(courseRow);
        }

        // Démarrer les animations
        recentCardsAnimation.play();
        allCoursesAnimation.play();
    }

    /**
     * Méthode pour gérer la recherche
     */
    @FXML
    private void handleSearch() {
        String searchQuery = searchText.get().toLowerCase().trim();

        // Si le champ est vide, afficher tous les cours
        if (searchQuery.isEmpty()) {
            loadCoursesDisplay(allCoursList);
            return;
        }

        // Filtrer les cours selon le texte de recherche
        List<Cour> filteredCourses = allCoursList.stream()
                .filter(cour ->
                        cour.getNom().toLowerCase().contains(searchQuery) ||
                                cour.getDescription().toLowerCase().contains(searchQuery) ||
                                cour.getDuree().toLowerCase().contains(searchQuery))
                .collect(Collectors.toList());

        // Mettre à jour l'affichage
        loadCoursesDisplay(filteredCourses);
    }

    /**
     * Crée une carte de cours pour l'affichage "Récents"
     */
    private AnchorPane createCourseCard(Cour c) {
        AnchorPane card = new AnchorPane();
        card.setPrefSize(191, 140);
        card.getStyleClass().add("course-card");

        // Effet d'ombre
        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.rgb(0, 0, 0, 0.1));
        shadow.setRadius(5);
        card.setEffect(shadow);

        // Chargement sécurisé de l'image
        String imagePath = "/com/wissem/scgestion/imagesW/course_default.jpg";
        ImageView icon = new ImageView(loadAndCacheImage(imagePath));
        icon.setFitHeight(44);
        icon.setFitWidth(51);
        icon.setLayoutX(24);
        icon.setLayoutY(10);
        icon.setPreserveRatio(true);

        // Titre (Nom du cours)
        String Nom = c.getNom();
        String shortNOM = Nom.length() > 15 ? Nom.substring(0, 15) + "..." : Nom;
        Label nameLbl = new Label(shortNOM);
        nameLbl.getStyleClass().add("title-label");
        nameLbl.setLayoutX(10);
        nameLbl.setLayoutY(65);
        nameLbl.setFont(Font.font("Berlin Sans FB", 14));
        nameLbl.setTextFill(Color.web("#2262c6"));

        // Description (sur deux lignes maxi)
        String description = c.getDescription();
        String shortDesc = description.length() > 20 ? description.substring(0, 20) + "..." : description;
        Label descLbl = new Label(shortDesc);
        descLbl.getStyleClass().add("description-label");
        descLbl.setLayoutX(10);
        descLbl.setLayoutY(85);
        descLbl.setWrapText(true);
        descLbl.setMaxWidth(170);

        // Durée
        Label durLbl = new Label("Durée: " + c.getDuree());
        durLbl.getStyleClass().add("duration-label");
        durLbl.setLayoutX(10);
        durLbl.setLayoutY(110);

        card.getChildren().addAll(icon, nameLbl, descLbl, durLbl);

        // Amélioration de l'interaction utilisateur
        card.setOnMouseEntered(e -> {
            DropShadow enhancedShadow = new DropShadow();
            enhancedShadow.setColor(Color.rgb(34, 98, 198, 0.3));
            enhancedShadow.setRadius(10);
            card.setEffect(enhancedShadow);
        });

        card.setOnMouseExited(e -> card.setEffect(shadow));
        card.setOnMouseClicked(event -> openCourDetaille(c));

        return card;
    }

    /**
     * Crée une ligne dans la liste pour "Tous les cours"
     */
    private HBox createCoursHBox(Cour cour) {
        HBox hbox = new HBox();
        hbox.setAlignment(Pos.CENTER_LEFT);
        hbox.setSpacing(10);
        hbox.setPadding(new Insets(8));
        hbox.getStyleClass().add("course-list-item");

        // Première icône
        ImageView icon = new ImageView(loadAndCacheImage("/com/wissem/scgestion/imagesW/course_default.jpg"));
        icon.setFitWidth(35);
        icon.setFitHeight(30);

        // Affichage du nom avec troncature
        String Nom = cour.getNom();
        String shortNOM = Nom.length() > 20 ? Nom.substring(0, 20) + "..." : Nom;
        Label titleLabel = new Label(shortNOM);
        titleLabel.getStyleClass().add("title-label");

        // Affichage de la durée
        Label dateLabel = new Label(cour.getDuree());
        dateLabel.getStyleClass().add("info-label");

        // Affichage de la description avec troncature
        String description = cour.getDescription();
        String shortDesc = description.length() > 20 ? description.substring(0, 20) + "..." : description;
        Label descLabel = new Label(shortDesc);
        descLabel.getStyleClass().add("info-label");

        // Icône pin (favoris)
        ImageView pin = new ImageView(loadAndCacheImage("/com/wissem/scgestion/imagesW/icons8_pin_50px.png"));
        pin.setFitWidth(18);
        pin.setFitHeight(22);
        pin.setOnMouseClicked(event -> {
            event.consume(); // Empêcher la propagation à l'événement de la HBox
            marquerCommeFavori(cour);
        });

        // Icône menu (options)
        ImageView menu = new ImageView(loadAndCacheImage("/com/wissem/scgestion/imagesW/icons8_ellipsis_50px.png"));
        menu.setFitWidth(18);
        menu.setFitHeight(22);
        menu.setOnMouseClicked(event -> {
            event.consume(); // Empêcher la propagation à l'événement de la HBox
            ouvrirMenuOptions(cour, menu);
        });

        // Ajout des marges pour l'espacement
        HBox.setMargin(icon, new Insets(0, 25, 0, 0));
        HBox.setMargin(titleLabel, new Insets(0, 30, 0, 0));
        HBox.setMargin(dateLabel, new Insets(0, 30, 0, 0));
        HBox.setMargin(descLabel, new Insets(0, 30, 0, 0));
        HBox.setMargin(pin, new Insets(0, 40, 0, 0));

        hbox.getChildren().addAll(icon, titleLabel, dateLabel, descLabel, pin, menu);

        // Effet de survol amélioré
        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.rgb(0, 0, 0, 0.15));
        shadow.setRadius(3);

        hbox.setOnMouseEntered(e -> hbox.setEffect(shadow));
        hbox.setOnMouseExited(e -> hbox.setEffect(null));
        hbox.setOnMouseClicked(event -> openCourDetaille(cour));

        return hbox;
    }

    /**
     * Marque un cours comme favori (à implémenter)
     */
    private void marquerCommeFavori(Cour cour) {
        // TODO: Implémenter la logique de marquage comme favori
        showAlert(Alert.AlertType.INFORMATION, "Favori",
                "Le cours \"" + cour.getNom() + "\" a été ajouté aux favoris");
    }

    /**
     * Ouvre un menu d'options contextuel pour un cours
     */
    private void ouvrirMenuOptions(Cour cour, ImageView anchorNode) {
        // TODO: Implémenter le menu contextuel
        // Cette méthode pourrait afficher un ContextMenu avec plus d'options
        openCourDetaille(cour);
    }

    /**
     * Ouvre la page de détails d'un cours
     */
    private void openCourDetaille(Cour cour) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wissem/scgestion/back/CoursDetaille.fxml"));
            Parent root = loader.load();

            // Passer l'objet cour au contrôleur
            CoursdetailleController controller = loader.getController();
            controller.setCour(cour);

            // Créer et configurer la nouvelle fenêtre
            Stage stage = new Stage();
            stage.setTitle("Détails du cours - " + cour.getNom());
            Scene scene = new Scene(root);

            // Ajouter les styles
            scene.getStylesheets().add(getClass().getResource("/com/wissem/scgestion/back/stylesheet.css").toExternalForm());

            stage.setScene(scene);

            // Fermer la fenêtre actuelle et ouvrir la nouvelle
            Stage currentStage = (Stage) recenthb.getScene().getWindow();
            stage.setOnHidden(e -> {
                refreshCoursList(); // Rafraîchir la liste après fermeture de la page détail
            });

            currentStage.close();
            stage.show();

        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de l'ouverture des détails du cours", e);
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Erreur d'ouverture de la page : " + e.getMessage());
        }
    }

    /**
     * Ouvre la page d'ajout de cours
     */
    @FXML
    private void openAjouterCoursPage() {
        try {
            // Charger la page d'ajout de cours
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wissem/scgestion/back/AjouterCour.fxml"));
            Parent root = loader.load();

            // Créer et configurer la nouvelle fenêtre
            Stage stage = new Stage();
            stage.setTitle("Ajouter un nouveau cours");
            Scene scene = new Scene(root);
            stage.setScene(scene);

            // Ajouter un événement pour rafraîchir la liste après fermeture
            stage.setOnHidden(e -> refreshCoursList());

            // Fermer la fenêtre actuelle
            Stage currentStage = (Stage) recenthb.getScene().getWindow();
            currentStage.close();

            stage.show();

        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de l'ouverture de la page d'ajout de cours", e);
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Impossible d'ouvrir la page d'ajout : " + e.getMessage());
        }
    }

    /**
     * Rafraîchit la liste des cours (utilisée après ajout/modification)
     */
    private void refreshCoursList() {
        loadCoursesInBackground();
    }

    /**
     * Méthode pour afficher une alerte
     */
    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();
    }

    /**
     * Rafraîchit l'interface (utilisé par le bouton "Mes Cours")
     */
    @FXML
    private void openUix() {
        refreshCoursList();
    }

    /**
     * Méthode pour naviguer vers la page Clubs (à implémenter)
     */
    @FXML
    private void openClubsPage() {
        showAlert(Alert.AlertType.INFORMATION, "Navigation",
                "La page Clubs n'est pas encore implémentée");
    }

    /**
     * Méthode pour naviguer vers la page Blogs (à implémenter)
     */
    @FXML
    private void openBlogsPage() {
        showAlert(Alert.AlertType.INFORMATION, "Navigation",
                "La page Blogs n'est pas encore implémentée");
    }

    /**
     * Méthode pour naviguer vers la page Users (à implémenter)
     */
    @FXML
    private void openUsersPage() {
        showAlert(Alert.AlertType.INFORMATION, "Navigation",
                "La page Users n'est pas encore implémentée");
    }

    /**
     * Méthode pour naviguer vers la page Favoris (à implémenter)
     */
    @FXML
    private void openFavorisPage() {
        showAlert(Alert.AlertType.INFORMATION, "Navigation",
                "La page Favoris n'est pas encore implémentée");
    }

    /**
     * Méthode pour naviguer vers la page Corbeille (à implémenter)
     */
    @FXML
    private void openCorbeillePage() {
        showAlert(Alert.AlertType.INFORMATION, "Navigation",
                "La page Corbeille n'est pas encore implémentée");
    }

    /**
     * Méthode pour naviguer vers la page Sauvegardes (à implémenter)
     */
    @FXML
    private void openSauvegardePage() {
        showAlert(Alert.AlertType.INFORMATION, "Navigation",
                "La page Sauvegardes n'est pas encore implémentée");
    }

    /**
     * Méthode appelée à la fermeture de l'application pour libérer les ressources
     */
    public void shutdown() {
        executorService.shutdown();
        imageCache.clear();
    }

    public boolean genererExcelCours(List<Cour> courses, String filePath) {
        try {
            // Créer un nouveau classeur
            Workbook workbook = new XSSFWorkbook();

            // Créer une feuille
            Sheet sheet = workbook.createSheet("Liste des Cours");

            // Créer des styles pour le titre et les en-têtes
            CellStyle titleStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font titleFont = workbook.createFont(); // Utiliser le nom complet
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 16);
            titleFont.setColor(IndexedColors.BLUE.getIndex());
            titleStyle.setFont(titleFont);
            titleStyle.setAlignment(HorizontalAlignment.CENTER);

            // Style pour les en-têtes de colonnes
            CellStyle headerStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont(); // Utiliser le nom complet
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);

            // Style pour les cellules de données
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);

            // Style alterné pour les lignes
            CellStyle alternateStyle = workbook.createCellStyle();
            alternateStyle.setBorderBottom(BorderStyle.THIN);
            alternateStyle.setBorderTop(BorderStyle.THIN);
            alternateStyle.setBorderLeft(BorderStyle.THIN);
            alternateStyle.setBorderRight(BorderStyle.THIN);
            alternateStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex()); // Utiliser GREY_25_PERCENT au lieu de GREY_5_PERCENT
            alternateStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Ajouter le titre
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("Liste des Cours");
            titleCell.setCellStyle(titleStyle);

            // Fusionner les cellules pour le titre
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 4));

            // Créer la ligne d'en-tête
            Row headerRow = sheet.createRow(2);
            String[] headers = {"ID", "Nom", "Description", "Durée", "Utilisateur ID"};

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Remplir les données
            int rowNum = 3;
            boolean alternate = false;

            for (Cour cour : courses) {
                Row row = sheet.createRow(rowNum++);

                Cell idCell = row.createCell(0);
                idCell.setCellValue(cour.getId());

                Cell nomCell = row.createCell(1);
                nomCell.setCellValue(cour.getNom());

                Cell descCell = row.createCell(2);
                descCell.setCellValue(cour.getDescription());

                Cell dureeCell = row.createCell(3);
                dureeCell.setCellValue(cour.getDuree());

                Cell userIdCell = row.createCell(4);
                userIdCell.setCellValue(cour.getUser_id());

                // Appliquer le style alterné
                CellStyle currentStyle = alternate ? alternateStyle : dataStyle;
                idCell.setCellStyle(currentStyle);
                nomCell.setCellStyle(currentStyle);
                descCell.setCellStyle(currentStyle);
                dureeCell.setCellStyle(currentStyle);
                userIdCell.setCellStyle(currentStyle);

                alternate = !alternate;
            }

            // Ajouter une note en bas
            Row noteRow = sheet.createRow(rowNum + 1);
            Cell noteCell = noteRow.createCell(0);
            noteCell.setCellValue("Document généré le " + new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date()));

            // Ajuster la largeur des colonnes automatiquement
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Écrire le fichier Excel
            try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
                workbook.write(fileOut);
            }

            // Fermer le classeur
            workbook.close();

            System.out.println("Fichier Excel généré avec succès : " + filePath);
            return true;

        } catch (Exception e) {
            System.err.println("Erreur lors de la génération du fichier Excel : " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    /**
     * Exporte la liste des cours en Excel
     */
    @FXML
    private void exporterExcel() {
        // Déterminer quels cours inclure dans l'export (ceux actuellement affichés ou tous)
        List<Cour> coursesAInclure;

        String searchQuery = searchText.get().toLowerCase().trim();
        if (searchQuery.isEmpty()) {
            coursesAInclure = allCoursList;
        } else {
            // Filtrer selon la recherche actuelle
            coursesAInclure = allCoursList.stream()
                    .filter(cour ->
                            cour.getNom().toLowerCase().contains(searchQuery) ||
                                    cour.getDescription().toLowerCase().contains(searchQuery) ||
                                    cour.getDuree().toLowerCase().contains(searchQuery))
                    .collect(Collectors.toList());
        }

        if (coursesAInclure.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Exportation Excel",
                    "Aucun cours à inclure dans l'exportation.");
            return;
        }

        // Configurer le sélecteur de fichier
        FileChooser fileChooser = new FileChooser();
        String dateStr = new SimpleDateFormat("yyyyMMdd").format(new Date());

        fileChooser.setTitle("Enregistrer le fichier Excel");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Excel Files", "*.xlsx"));
        fileChooser.setInitialFileName("liste_cours_" + dateStr + ".xlsx");

        Stage stage = (Stage) recenthb.getScene().getWindow();
        File file = fileChooser.showSaveDialog(stage);

        if (file != null) {
            // Afficher un indicateur de progression
            ProgressIndicator progress = new ProgressIndicator();
            Label messageLabel = new Label("Génération du fichier Excel en cours...");
            VBox progressBox = new VBox(10, messageLabel, progress);
            progressBox.setAlignment(Pos.CENTER);
            progressBox.setPadding(new Insets(20));

            // Créer une fenêtre temporaire pour l'indicateur
            Stage progressStage = new Stage();
            progressStage.initModality(Modality.APPLICATION_MODAL);
            progressStage.initStyle(StageStyle.UNDECORATED);
            progressStage.setScene(new Scene(progressBox, 300, 100));
            progressStage.show();

            // Exécuter la génération dans un thread séparé
            Task<Boolean> task = new Task<>() {
                @Override
                protected Boolean call() {
                    return genererExcelCours(coursesAInclure, file.getAbsolutePath());
                }
            };

            task.setOnSucceeded(event -> {
                progressStage.close();
                boolean success = task.getValue();
                if (success) {
                    Platform.runLater(() -> {
                        Alert alert = new Alert(Alert.AlertType.INFORMATION);
                        alert.setTitle("Exportation Excel");
                        alert.setHeaderText(null);
                        alert.setContentText("Le fichier Excel a été généré avec succès.");

                        // Ajouter un bouton pour ouvrir le fichier
                        ButtonType openFileButton = new ButtonType("Ouvrir le fichier");
                        ButtonType okButton = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);
                        alert.getButtonTypes().setAll(openFileButton, okButton);

                        Optional<ButtonType> result = alert.showAndWait();
                        if (result.isPresent() && result.get() == openFileButton) {
                            try {
                                Desktop.getDesktop().open(file);
                            } catch (IOException e) {
                                showAlert(Alert.AlertType.ERROR, "Erreur",
                                        "Impossible d'ouvrir le fichier : " + e.getMessage());
                            }
                        }
                    });
                }
            });

            task.setOnFailed(event -> {
                progressStage.close();
                Platform.runLater(() -> {
                    showAlert(Alert.AlertType.ERROR, "Erreur",
                            "Échec de l'exportation Excel : " + task.getException().getMessage());
                });
            });

            // Exécuter la tâche
            executorService.submit(task);
        }
    }

    @FXML
    private void ouvrirStatistiques() {
        try {
            // Charger la page de statistiques
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wissem/scgestion/back/Statistiques.fxml"));
            Parent root = loader.load();

            // Créer et configurer la nouvelle fenêtre
            Stage stage = new Stage();
            stage.setTitle("Statistiques des cours");
            Scene scene = new Scene(root);

            // Ajouter les styles
            scene.getStylesheets().add(getClass().getResource("/com/wissem/scgestion/back/stylesheet.css").toExternalForm());

            stage.setScene(scene);

            // Fermer la fenêtre actuelle
            Stage currentStage = (Stage) recenthb.getScene().getWindow();
            currentStage.close();

            stage.show();

        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de l'ouverture de la page de statistiques", e);
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Impossible d'ouvrir la page de statistiques : " + e.getMessage());
        }
    }
}