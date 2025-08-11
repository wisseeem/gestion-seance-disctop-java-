package com.wissem.scgestion.controllers.back;

import com.wissem.scgestion.model.Cour;
import com.wissem.scgestion.model.Seance;
import com.wissem.scgestion.services.CourService;
import com.wissem.scgestion.services.NotificationSystem;
import com.wissem.scgestion.services.SeanceGenerator;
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
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.awt.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfGState;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfPageEventHelper;

import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import javafx.stage.FileChooser;
import java.io.File;
import java.io.IOException;

public class CoursdetailleController {
    @FXML
    private Label nomcr;

    @FXML
    private Label dureecr;

    @FXML
    private Label descreptioncr;

    @FXML
    private VBox tousleseance;

    @FXML
    private VBox emptySeancesPlaceholder;

    @FXML
    private TextField searchField;

    @FXML
    private Label totalSeancesLabel;

    @FXML
    private Label weeklySeancesLabel;

    @FXML
    private Pane filterAllBtn;

    @FXML
    private Pane filterRecentBtn;

    private CourService courService = new CourService();
    private SeanceService seanceService = new SeanceService();
    private SeanceGenerator seanceGenerator=new SeanceGenerator();
    private Cour cour;
    private List<Seance> seances;

    @FXML
    private void initialize() {
        if (cour != null) {
            chargerSeances();
        }

        // Style initial pour le filtre "Tous" sélectionné
        filterAllBtn.setStyle("-fx-background-color: #e6f0ff;");
        filterRecentBtn.setStyle("-fx-background-color: white;");
    }

    private void chargerSeances() {
        tousleseance.getChildren().clear();
        seances = seanceService.getAllByid(this.cour.getId())
                .stream()
                .sorted(Comparator.comparingInt(Seance::getId).reversed())
                .collect(Collectors.toList());

        // Mettre à jour les statistiques
        updateStatistics();

        // Vérifier si la liste est vide
        if (seances.isEmpty()) {
            tousleseance.setVisible(false);
            emptySeancesPlaceholder.setVisible(true);
        } else {
            tousleseance.setVisible(true);
            emptySeancesPlaceholder.setVisible(false);

            // Afficher toutes les séances
            for (Seance s : seances) {
                tousleseance.getChildren().add(creatSeanceHBox(s));
            }
        }

        // Notification système
        NotificationSystem.showInfo("Séances chargées: " + seances.size());
    }

    private void updateStatistics() {
        // Nombre total de séances
        totalSeancesLabel.setText(String.valueOf(seances.size()));

        // Nombre de séances de cette semaine
        LocalDate currentDate = LocalDate.now();

        long weeklyCount = seances.stream()
                .filter(s -> {
                    // Convertir java.util.Date en LocalDate
                    LocalDate seanceDate = ((java.sql.Date) s.getDate()).toLocalDate();
                    // Calculer la différence en jours
                    return ChronoUnit.DAYS.between(seanceDate, currentDate) <= 1;
                })
                .count();

        weeklySeancesLabel.setText(String.valueOf(weeklyCount));
    }

    public void setCour(Cour cour) {
        this.cour = cour;
        nomcr.setText(cour.getNom());
        dureecr.setText(cour.getDuree());
        descreptioncr.setText(cour.getDescription());
        chargerSeances();

        // Notification système
        NotificationSystem.showInfo("Cours chargé: " + cour.getNom());
    }

    private HBox creatSeanceHBox(Seance seance) {
        HBox hbox = new HBox();
        hbox.setAlignment(Pos.CENTER_LEFT);
        hbox.setSpacing(10);
        hbox.setPadding(new Insets(5));
        hbox.getStyleClass().add("course-list-item");

        ImageView icon = new ImageView(new Image(getClass().getResource("/com/wissem/scgestion/imagesW/course_default.jpg").toExternalForm()));
        icon.setFitWidth(35);
        icon.setFitHeight(30);

        Label titleLabel = new Label(seance.getDate().toString());
        titleLabel.setTextFill(Color.web("#444444"));
        titleLabel.setFont(Font.font("Berlin Sans FB", 14));
        titleLabel.getStyleClass().add("title-label");

        Label dateLabel = new Label(seance.getProfesseur());
        dateLabel.setTextFill(Color.web("#777777"));
        dateLabel.setFont(Font.font("Berlin Sans FB", 14));
        dateLabel.getStyleClass().add("info-label");

        ImageView pin = new ImageView(new Image(getClass().getResource("/com/wissem/scgestion/imagesW/update.png").toExternalForm()));
        pin.setFitWidth(18);
        pin.setFitHeight(22);
        pin.setOnMouseClicked(event -> openModifierseance(seance));

        ImageView menu = new ImageView(new Image(getClass().getResource("/com/wissem/scgestion/imagesW/supp.jpg").toExternalForm()));
        menu.setFitWidth(18);
        menu.setFitHeight(22);
        menu.setOnMouseClicked(event -> supprimerSeance(seance));

        // Ajouter des tooltips
        javafx.scene.control.Tooltip.install(pin, new javafx.scene.control.Tooltip("Modifier"));
        javafx.scene.control.Tooltip.install(menu, new javafx.scene.control.Tooltip("Supprimer"));

        HBox.setMargin(icon, new Insets(0, 25, 0, 0));
        HBox.setMargin(titleLabel, new Insets(0, 30, 0, 0));
        HBox.setMargin(dateLabel, new Insets(0, 30, 0, 0));
        HBox.setMargin(pin, new Insets(0, 40, 0, 0));

        hbox.getChildren().addAll(icon, titleLabel, dateLabel, pin, menu);

        return hbox;
    }

    @FXML
    private void handleSearch() {
        String searchTerm = searchField.getText().toLowerCase().trim();

        tousleseance.getChildren().clear();

        if (searchTerm.isEmpty()) {
            // Si la recherche est vide, afficher toutes les séances
            for (Seance s : seances) {
                tousleseance.getChildren().add(creatSeanceHBox(s));
            }

            // Notification système
            NotificationSystem.showInfo("Affichage de toutes les séances");
        } else {
            // Filtrer les séances selon le terme de recherche
            List<Seance> filteredSeances = seances.stream()
                    .filter(s -> s.getProfesseur().toLowerCase().contains(searchTerm) ||
                            s.getDate().toString().toLowerCase().contains(searchTerm))
                    .collect(Collectors.toList());

            if (filteredSeances.isEmpty()) {
                // Afficher un message si aucun résultat
                Label noResults = new Label("Aucune séance ne correspond à votre recherche");
                noResults.getStyleClass().add("no-results");
                tousleseance.getChildren().add(noResults);

                // Notification système
                NotificationSystem.showWarning("Aucun résultat pour: " + searchTerm);
            } else {
                // Afficher les résultats filtrés
                for (Seance s : filteredSeances) {
                    tousleseance.getChildren().add(creatSeanceHBox(s));
                }

                // Notification système
                NotificationSystem.showInfo(filteredSeances.size() + " résultat(s) trouvé(s) pour: " + searchTerm);
            }
        }
    }

    @FXML
    private void filterAllSeances() {
        // Mettre à jour les styles des boutons
        filterAllBtn.setStyle("-fx-background-color: #e6f0ff;");
        filterRecentBtn.setStyle("-fx-background-color: white;");

        // Afficher toutes les séances
        tousleseance.getChildren().clear();
        for (Seance s : seances) {
            tousleseance.getChildren().add(creatSeanceHBox(s));
        }

        // Notification système
        NotificationSystem.showInfo("Affichage de toutes les séances (" + seances.size() + ")");
    }

    @FXML
    private void filterRecentSeances() {
        // Mettre à jour les styles des boutons
        filterAllBtn.setStyle("-fx-background-color: white;");
        filterRecentBtn.setStyle("-fx-background-color: #e6f0ff;");

        // Afficher uniquement les séances récentes (7 derniers jours)
        tousleseance.getChildren().clear();

        List<Seance> recentSeances = seances.stream()
                .filter(s -> ChronoUnit.DAYS.between(
                        ((java.sql.Date) s.getDate()).toLocalDate(),
                        LocalDate.now()) <= 7).collect(Collectors.toList());

        if (recentSeances.isEmpty()) {
            // Afficher un message si aucune séance récente
            Label noResults = new Label("Aucune séance récente à afficher");
            noResults.getStyleClass().add("no-results");
            tousleseance.getChildren().add(noResults);

            // Notification système
            NotificationSystem.showWarning("Aucune séance récente trouvée");
        } else {
            // Afficher les séances récentes
            for (Seance s : recentSeances) {
                tousleseance.getChildren().add(creatSeanceHBox(s));
            }

            // Notification système
            NotificationSystem.showInfo("Affichage de " + recentSeances.size() + " séance(s) récente(s)");
        }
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

            // Notification système
            NotificationSystem.showInfo("Modification de la séance du " + seance.getDate().toString());

            stage.showAndWait();
            chargerSeances(); // Rafraîchir la liste après modification
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors de la modification : " + e.getMessage());

            // Notification système
            NotificationSystem.showError("Erreur lors de la modification : " + e.getMessage());
        }
    }

    private void supprimerSeance(Seance seance) {
        try {
            seanceService.delete(seance);

            // Notification système
            NotificationSystem.showSuccess("Séance du " + seance.getDate().toString() + " supprimée avec succès");

            showAlert(Alert.AlertType.INFORMATION, "Succès", "Séance supprimée avec succès !");
            chargerSeances();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors de la suppression de la séance : " + e.getMessage());

            // Notification système
            NotificationSystem.showError("Erreur lors de la suppression : " + e.getMessage());
        }
    }

    @FXML
    private void supprimerCour() {
        try {
            courService.delete(this.cour);

            // Notification système
            NotificationSystem.showSuccess("Cours \"" + cour.getNom() + "\" supprimé avec succès");

            descreptioncr.getScene().getWindow().hide();
            openUix();
            showAlert(Alert.AlertType.INFORMATION, "Succès", "Cours supprimé avec succès !");

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors de la suppression du cours : " + e.getMessage());

            // Notification système
            NotificationSystem.showError("Erreur lors de la suppression du cours : " + e.getMessage());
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

            // Notification système
            NotificationSystem.showInfo("Ouverture de la page de modification pour: " + cour.getNom());

            stage.showAndWait();

            // Actualiser les infos après modif
            setCour(this.cour);

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur d'ouverture de la page : " + e.getMessage());

            // Notification système
            NotificationSystem.showError("Erreur d'ouverture de la page : " + e.getMessage());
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

            // Notification système
            NotificationSystem.showInfo("Ouverture de la page d'ajout de séance");

            stage.showAndWait();
            setCour(this.cour);
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur d'ouverture de la page : " + e.getMessage());

            // Notification système
            NotificationSystem.showError("Erreur d'ouverture de la page : " + e.getMessage());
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

            // Notification système
            NotificationSystem.showInfo("Ouverture de la page d'ajout de cours");

            stage.show();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible d'ouvrir la page d'ajout : " + e.getMessage());

            // Notification système
            NotificationSystem.showError("Impossible d'ouvrir la page d'ajout : " + e.getMessage());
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
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible d'ouvrir la page des cours : " + e.getMessage());

            // Notification système
            NotificationSystem.showError("Impossible d'ouvrir la page des cours : " + e.getMessage());
        }
    }

    @FXML
    private void exporterPDF() {
        // Configurer le sélecteur de fichier
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Enregistrer le PDF");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        fileChooser.setInitialFileName(cour.getNom().replaceAll("[^a-zA-Z0-9]", "_") + "_" +
                new SimpleDateFormat("yyyyMMdd").format(new Date()) + ".pdf");

        Stage stage = (Stage) nomcr.getScene().getWindow();
        File file = fileChooser.showSaveDialog(stage);

        if (file == null) {
            return; // L'utilisateur a annulé
        }

        try {
            // Notification système
            NotificationSystem.showInfo("Export PDF en cours...");

            // Créer un document avec des marges réduites
            Document document = new Document(PageSize.A4, 50, 50, 50, 50);
            PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(file));
            document.open();

            // Ajouter le logo en arrière-plan
            addLogoBackground(writer);

            // Ajouter un en-tête avec le titre et les informations générales
            addHeader(document);

            // Ajouter les détails du cours
            addCoursDetails(document);

            // Ajouter les statistiques
            addStatistics(document);

            // Ajouter le tableau des séances
            addSeancesTable(document);

            // Ajouter un pied de page
            addFooter(document);

            document.close();

            // Notification système
            NotificationSystem.showSuccess("PDF généré avec succès à: " + file.getName());

            showAlert(Alert.AlertType.INFORMATION, "PDF généré",
                    "Le PDF a été généré avec succès à l'emplacement : " + file.getAbsolutePath());

            // Proposer d'ouvrir le fichier
            Alert confirmOpen = new Alert(Alert.AlertType.CONFIRMATION);
            confirmOpen.setTitle("Ouvrir le PDF");
            confirmOpen.setHeaderText(null);
            confirmOpen.setContentText("Voulez-vous ouvrir le PDF maintenant?");

            if (confirmOpen.showAndWait().get() == javafx.scene.control.ButtonType.OK) {
                try {
                    Desktop.getDesktop().open(file);
                    // Notification système
                    NotificationSystem.showInfo("Ouverture du fichier PDF...");
                } catch (IOException e) {
                    showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible d'ouvrir le fichier : " + e.getMessage());
                    // Notification système
                    NotificationSystem.showError("Impossible d'ouvrir le fichier : " + e.getMessage());
                }
            }

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Échec de la génération du PDF : " + e.getMessage());

            // Notification système
            NotificationSystem.showError("Échec de la génération du PDF : " + e.getMessage());

            e.printStackTrace();
        }
    }

    /**
     * Ajoute le logo de l'application en arrière-plan
     */
    private void addLogoBackground(PdfWriter writer) throws DocumentException, IOException {
        try {
            // Charger le logo depuis les ressources
            InputStream is = getClass().getResourceAsStream("/com/wissem/scgestion/imagesW/logo.jpeg");
            com.itextpdf.text.Image logo = com.itextpdf.text.Image.getInstance(is.toString(), true);

            // Ajuster la taille et la position
            float width = PageSize.A4.getWidth() * 0.5f; // 50% de la largeur de la page
            float height = width * logo.getHeight() / logo.getWidth(); // Garder les proportions

            logo.scaleToFit(width, height);
            logo.setAbsolutePosition(
                    (PageSize.A4.getWidth() - width) / 2, // Centrer horizontalement
                    (PageSize.A4.getHeight() - height) / 2); // Centrer verticalement

            // Réduire l'opacité
            PdfGState state = new PdfGState();
            state.setFillOpacity(0.1f); // 10% d'opacité

            // Créer un event pour dessiner le logo sur chaque page
            writer.setPageEvent(new PdfPageEventHelper() {
                @Override
                public void onEndPage(PdfWriter writer, Document document) {
                    PdfContentByte canvas = writer.getDirectContentUnder();
                    canvas.saveState();
                    canvas.setGState(state);
                    try {
                        canvas.addImage(logo);
                    } catch (DocumentException e) {
                        e.printStackTrace();
                    }
                    canvas.restoreState();
                }
            });

        } catch (Exception e) {
            System.err.println("Erreur lors du chargement du logo : " + e.getMessage());
            // Notification système
            NotificationSystem.showWarning("Impossible de charger le logo pour le PDF");
            // Continuer sans logo si erreur
        }
    }

    /**
     * Ajoute l'en-tête du document
     */
    private void addHeader(Document document) throws DocumentException {
        // Titre
        com.itextpdf.text.Font titleFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 20, com.itextpdf.text.Font.BOLD, BaseColor.BLUE);
        Paragraph title = new Paragraph("Détails du Cours", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);

        // Date de génération
        com.itextpdf.text.Font dateFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 10, com.itextpdf.text.Font.ITALIC, BaseColor.GRAY);
        Paragraph date = new Paragraph("Document généré le " +
                new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date()), dateFont);
        date.setAlignment(Element.ALIGN_RIGHT);
        document.add(date);

        document.add(Chunk.NEWLINE);
    }

    /**
     * Ajoute les détails du cours
     */
    private void addCoursDetails(Document document) throws DocumentException {
        // Créer un tableau pour aligner les détails
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(100);
        table.getDefaultCell().setBorder(Rectangle.NO_BORDER);
        table.getDefaultCell().setPadding(10);
        table.getDefaultCell().setBackgroundColor(new BaseColor(240, 240, 255));

        // Nom du cours
        com.itextpdf.text.Font headerFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 16, com.itextpdf.text.Font.BOLD);
        PdfPCell cellNom = new PdfPCell(new Phrase("Cours: " + cour.getNom(), headerFont));
        cellNom.setBorder(Rectangle.NO_BORDER);
        cellNom.setBackgroundColor(new BaseColor(220, 230, 255));
        cellNom.setPadding(10);
        table.addCell(cellNom);

        // Durée
        com.itextpdf.text.Font contentFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 12);
        com.itextpdf.text.Font labelFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 12, com.itextpdf.text.Font.BOLD);

        Paragraph duree = new Paragraph();
        duree.add(new Chunk("Durée: ", labelFont));
        duree.add(new Chunk(cour.getDuree(), contentFont));

        PdfPCell cellDuree = new PdfPCell(duree);
        cellDuree.setBorder(Rectangle.NO_BORDER);
        cellDuree.setPadding(10);
        table.addCell(cellDuree);

        // Description
        Paragraph description = new Paragraph();
        description.add(new Chunk("Description: ", labelFont));
        description.add(new Chunk(cour.getDescription(), contentFont));

        PdfPCell cellDesc = new PdfPCell(description);
        cellDesc.setBorder(Rectangle.NO_BORDER);
        cellDesc.setPadding(10);
        table.addCell(cellDesc);

        document.add(table);
        document.add(Chunk.NEWLINE);
    }

    /**
     * Ajoute les statistiques du cours
     */
    private void addStatistics(Document document) throws DocumentException {
        // Titre de la section
        com.itextpdf.text.Font sectionFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 14, com.itextpdf.text.Font.BOLD, BaseColor.BLUE);
        Paragraph statsTitle = new Paragraph("Statistiques", sectionFont);
        statsTitle.setSpacingBefore(10);
        document.add(statsTitle);

        // Tableau des statistiques
        PdfPTable statsTable = new PdfPTable(2);
        statsTable.setWidthPercentage(50);
        statsTable.setHorizontalAlignment(Element.ALIGN_LEFT);
        statsTable.setSpacingBefore(10);

        // Style des cellules
        com.itextpdf.text.Font statLabelFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 12);
        com.itextpdf.text.Font statValueFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 12, com.itextpdf.text.Font.BOLD, BaseColor.BLUE);

        // Nombre total de séances
        PdfPCell cell1 = new PdfPCell(new Phrase("Nombre total de séances:", statLabelFont));
        cell1.setBorder(Rectangle.NO_BORDER);
        cell1.setPadding(5);

        PdfPCell cell2 = new PdfPCell(new Phrase(totalSeancesLabel.getText(), statValueFont));
        cell2.setBorder(Rectangle.NO_BORDER);
        cell2.setPadding(5);
        cell2.setHorizontalAlignment(Element.ALIGN_CENTER);

        statsTable.addCell(cell1);
        statsTable.addCell(cell2);

        // Séances cette semaine
        PdfPCell cell3 = new PdfPCell(new Phrase("Séances cette semaine:", statLabelFont));
        cell3.setBorder(Rectangle.NO_BORDER);
        cell3.setPadding(5);

        PdfPCell cell4 = new PdfPCell(new Phrase(weeklySeancesLabel.getText(), statValueFont));
        cell4.setBorder(Rectangle.NO_BORDER);
        cell4.setPadding(5);
        cell4.setHorizontalAlignment(Element.ALIGN_CENTER);

        statsTable.addCell(cell3);
        statsTable.addCell(cell4);

        document.add(statsTable);
        document.add(Chunk.NEWLINE);
    }

    /**
     * Ajoute un tableau des séances
     */
    private void addSeancesTable(Document document) throws DocumentException {
        // Titre de la section
        com.itextpdf.text.Font sectionFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 14, com.itextpdf.text.Font.BOLD, BaseColor.BLUE);
        Paragraph seancesTitle = new Paragraph("Liste des Séances", sectionFont);
        seancesTitle.setSpacingBefore(10);
        document.add(seancesTitle);

        if (seances.isEmpty()) {
            com.itextpdf.text.Font italicFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 12, com.itextpdf.text.Font.ITALIC);
            Paragraph noSeances = new Paragraph("Aucune séance n'est programmée pour ce cours.", italicFont);
            noSeances.setSpacingBefore(10);
            document.add(noSeances);
            return;
        }

        // Tableau des séances
        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);

        // Définir la largeur des colonnes
        float[] columnWidths = {1f, 2f, 3f};
        try {
            table.setWidths(columnWidths);
        } catch (DocumentException e) {
            e.printStackTrace();
        }

        // En-têtes
        com.itextpdf.text.Font headerFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 12, com.itextpdf.text.Font.BOLD, BaseColor.WHITE);

        PdfPCell header1 = new PdfPCell(new Phrase("Date", headerFont));
        PdfPCell header2 = new PdfPCell(new Phrase("Professeur", headerFont));
        PdfPCell header3 = new PdfPCell(new Phrase("Description", headerFont));

        BaseColor headerBg = new BaseColor(66, 133, 244);

        header1.setBackgroundColor(headerBg);
        header2.setBackgroundColor(headerBg);
        header3.setBackgroundColor(headerBg);

        header1.setPadding(8);
        header2.setPadding(8);
        header3.setPadding(8);

        header1.setHorizontalAlignment(Element.ALIGN_CENTER);
        header2.setHorizontalAlignment(Element.ALIGN_CENTER);
        header3.setHorizontalAlignment(Element.ALIGN_CENTER);

        table.addCell(header1);
        table.addCell(header2);
        table.addCell(header3);

        // Contenu du tableau
        com.itextpdf.text.Font contentFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 11);
        boolean alternate = false;
        BaseColor lightBlue = new BaseColor(240, 248, 255);

        for (Seance seance : seances) {
            PdfPCell cell1 = new PdfPCell(new Phrase(seance.getDate().toString(), contentFont));
            PdfPCell cell2 = new PdfPCell(new Phrase(seance.getProfesseur(), contentFont));

            // Si la séance a une description, l'utiliser, sinon mettre "Non spécifié"
            String description = "Non spécifié";
            if (seance.getProfesseur() != null && !seance.getProfesseur().isEmpty()) {
                description = seance.getProfesseur();
            }
            PdfPCell cell3 = new PdfPCell(new Phrase(description, contentFont));

            // Style alterné
            if (alternate) {
                cell1.setBackgroundColor(lightBlue);
                cell2.setBackgroundColor(lightBlue);
                cell3.setBackgroundColor(lightBlue);
            }
            alternate = !alternate;

            cell1.setPadding(6);
            cell2.setPadding(6);
            cell3.setPadding(6);

            table.addCell(cell1);
            table.addCell(cell2);
            table.addCell(cell3);
        }

        document.add(table);
    }

    /**
     * Ajoute un pied de page au document
     */
    private void addFooter(Document document) throws DocumentException {
        document.add(Chunk.NEWLINE);

        com.itextpdf.text.Font footerFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 8, com.itextpdf.text.Font.ITALIC, BaseColor.GRAY);
        Paragraph footer = new Paragraph("Copyright © " + LocalDate.now().getYear() +
                " - EduNova - Tous droits réservés", footerFont);
        footer.setAlignment(Element.ALIGN_CENTER);

        document.add(footer);
    }
    @FXML
    public void gnerateauto(){
        List<Seance> seancesList = seanceGenerator.generateSeancesForCours(this.cour, 5, new Date(), "pas encore choisit");
        for (Seance seance : seancesList) {
            System.out.println("Séance ID: " + seance.getId() + ", Cours ID: " + seance.getCour_id() +
                    ", Date: " + seance.getDate() + ", Professeur: " + seance.getProfesseur());
            seanceService.add(seance);
            chargerSeances();
        }

    }
}