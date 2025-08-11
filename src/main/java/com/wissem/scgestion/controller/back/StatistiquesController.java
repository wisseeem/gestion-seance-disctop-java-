package com.wissem.scgestion.controllers.back;

import com.wissem.scgestion.model.Cour;
import com.wissem.scgestion.services.CourService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

// Imports pour Excel
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class StatistiquesController implements Initializable {

    // Logger pour les messages d'erreur
    private static final Logger LOGGER = Logger.getLogger(StatistiquesController.class.getName());

    // Pool de threads pour les tâches en arrière-plan
    private final ExecutorService executorService = Executors.newFixedThreadPool(2);

    // Service et données
    private final CourService courService = new CourService();
    private List<Cour> allCoursList = new ArrayList<>();

    // Composants FXML
    @FXML
    private Label totalCoursLabel;
    @FXML
    private PieChart coursParDureePieChart;
    @FXML
    private BarChart<String, Number> coursDerniersBarChart;
    @FXML
    private BarChart<String, Number> coursParUserBarChart;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Charger les données en arrière-plan
        loadStatisticsInBackground();
    }

    /**
     * Charge les statistiques en arrière-plan
     */
    private void loadStatisticsInBackground() {
        Task<List<Cour>> task = new Task<>() {
            @Override
            protected List<Cour> call() {
                try {
                    return courService.getAll();
                } catch (Exception e) {
                    LOGGER.log(Level.SEVERE, "Erreur lors du chargement des cours pour les statistiques", e);
                    throw e;
                }
            }
        };

        task.setOnSucceeded(event -> {
            allCoursList = task.getValue();
            Platform.runLater(() -> {
                updateTotalCoursLabel();
                createCoursParDureePieChart();
                createDerniersCoursBarChart();
                createCoursParUserBarChart();
            });
        });

        task.setOnFailed(event -> {
            Throwable exception = task.getException();
            LOGGER.log(Level.SEVERE, "Échec du chargement des statistiques", exception);
            Platform.runLater(() -> {
                showAlert(Alert.AlertType.ERROR, "Erreur",
                        "Impossible de charger les statistiques: " +
                                (exception != null ? exception.getMessage() : "Erreur inconnue"));
            });
        });

        executorService.submit(task);
    }

    /**
     * Met à jour le label avec le nombre total de cours
     */
    private void updateTotalCoursLabel() {
        totalCoursLabel.setText("Nombre total de cours: " + allCoursList.size());
    }

    /**
     * Crée le graphique de répartition des cours par durée
     */
    private void createCoursParDureePieChart() {
        // Grouper les cours par durée et compter
        Map<String, Long> dureeCounts = allCoursList.stream()
                .collect(Collectors.groupingBy(Cour::getDuree, Collectors.counting()));

        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();

        // Limiter à 5 durées les plus fréquentes si nécessaire
        dureeCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(6) // Prendre les 6 plus fréquentes
                .forEach(entry ->
                        pieChartData.add(new PieChart.Data(entry.getKey() + " (" + entry.getValue() + ")", entry.getValue()))
                );

        coursParDureePieChart.setData(pieChartData);
        coursParDureePieChart.setTitle("Répartition par durée");
    }

    /**
     * Crée le graphique des 5 derniers cours ajoutés
     */
    private void createDerniersCoursBarChart() {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("ID des cours");

        // Prendre les 5 derniers cours (supposons que l'ID est incrémental)
        allCoursList.stream()
                .sorted(Comparator.comparingInt(Cour::getId).reversed())
                .limit(5)
                .forEach(cour -> {
                    String shortName = cour.getNom().length() > 10 ?
                            cour.getNom().substring(0, 10) + "..." : cour.getNom();
                    series.getData().add(new XYChart.Data<>(shortName, cour.getId()));
                });

        coursDerniersBarChart.getData().add(series);
        coursDerniersBarChart.setTitle("Les 5 cours les plus récents (par ID)");
    }

    /**
     * Crée le graphique du nombre de cours par utilisateur
     */
    private void createCoursParUserBarChart() {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Nombre de cours");

        // Grouper les cours par ID utilisateur et compter
        Map<Integer, Long> userCounts = allCoursList.stream()
                .collect(Collectors.groupingBy(Cour::getUser_id, Collectors.counting()));

        // Ajouter les données au graphique
        userCounts.entrySet().stream()
                .sorted(Map.Entry.<Integer, Long>comparingByValue().reversed())
                .forEach(entry ->
                        series.getData().add(new XYChart.Data<>("User " + entry.getKey(), entry.getValue()))
                );

        coursParUserBarChart.getData().add(series);
        coursParUserBarChart.setTitle("Répartition par utilisateur");
    }

    /**
     * Exporte les statistiques vers un fichier Excel
     */
    @FXML
    private void exporterStatistiques() {
        // Configurer le sélecteur de fichier
        FileChooser fileChooser = new FileChooser();
        String dateStr = new SimpleDateFormat("yyyyMMdd").format(new Date());

        fileChooser.setTitle("Enregistrer les statistiques en Excel");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Excel Files", "*.xlsx"));
        fileChooser.setInitialFileName("statistiques_cours_" + dateStr + ".xlsx");

        Stage stage = (Stage) totalCoursLabel.getScene().getWindow();
        File file = fileChooser.showSaveDialog(stage);

        if (file != null) {
            Task<Boolean> task = new Task<>() {
                @Override
                protected Boolean call() {
                    return genererExcelStatistiques(file.getAbsolutePath());
                }
            };

            task.setOnSucceeded(event -> {
                boolean success = task.getValue();
                if (success) {
                    Platform.runLater(() -> {
                        Alert alert = new Alert(Alert.AlertType.INFORMATION);
                        alert.setTitle("Exportation Excel");
                        alert.setHeaderText(null);
                        alert.setContentText("Les statistiques ont été exportées avec succès.");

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
                Platform.runLater(() -> {
                    showAlert(Alert.AlertType.ERROR, "Erreur",
                            "Échec de l'exportation Excel : " + task.getException().getMessage());
                });
            });

            executorService.submit(task);
        }
    }

    /**
     * Génère un fichier Excel avec les statistiques
     */
    private boolean genererExcelStatistiques(String filePath) {
        try {
            // Créer un nouveau classeur
            Workbook workbook = new XSSFWorkbook();

            // Créer les styles
            CellStyle titleStyle = createTitleStyle(workbook);
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle dataStyle = createDataStyle(workbook);

            // Feuille 1: Vue d'ensemble
            Sheet overviewSheet = workbook.createSheet("Vue d'ensemble");
            createOverviewSheet(overviewSheet, titleStyle, headerStyle, dataStyle);

            // Feuille 2: Répartition par durée
            Sheet dureeSheet = workbook.createSheet("Répartition par durée");
            createDureeSheet(dureeSheet, titleStyle, headerStyle, dataStyle);

            // Feuille 3: Répartition par utilisateur
            Sheet userSheet = workbook.createSheet("Répartition par utilisateur");
            createUserSheet(userSheet, titleStyle, headerStyle, dataStyle);

            // Ajuster toutes les colonnes automatiquement
            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                Sheet sheet = workbook.getSheetAt(i);
                for (int j = 0; j < 10; j++) { // Ajuster les 10 premières colonnes
                    sheet.autoSizeColumn(j);
                }
            }

            // Écrire le fichier Excel
            try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
                workbook.write(fileOut);
            }

            // Fermer le classeur
            workbook.close();

            LOGGER.log(Level.INFO, "Statistiques exportées avec succès : " + filePath);
            return true;

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de la génération des statistiques Excel : " + e.getMessage(), e);
            return false;
        }
    }

    /**
     * Crée le style pour les titres
     */
    private CellStyle createTitleStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 16);
        font.setColor(IndexedColors.BLUE.getIndex());
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    /**
     * Crée le style pour les en-têtes
     */
    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    /**
     * Crée le style pour les données
     */
    private CellStyle createDataStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    /**
     * Crée la feuille de vue d'ensemble
     */
    private void createOverviewSheet(Sheet sheet, CellStyle titleStyle, CellStyle headerStyle, CellStyle dataStyle) {
        // Titre
        Row titleRow = sheet.createRow(0);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("Statistiques des cours - Vue d'ensemble");
        titleCell.setCellStyle(titleStyle);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 4));

        // Informations générales
        Row totalRow = sheet.createRow(2);
        Cell totalLabelCell = totalRow.createCell(0);
        totalLabelCell.setCellValue("Nombre total de cours:");
        totalLabelCell.setCellStyle(headerStyle);

        Cell totalValueCell = totalRow.createCell(1);
        totalValueCell.setCellValue(allCoursList.size());
        totalValueCell.setCellStyle(dataStyle);

        // Derniers cours ajoutés
        Row lastCoursHeaderRow = sheet.createRow(4);
        Cell lastCoursHeaderCell = lastCoursHeaderRow.createCell(0);
        lastCoursHeaderCell.setCellValue("Derniers cours ajoutés:");
        lastCoursHeaderCell.setCellStyle(headerStyle);
        sheet.addMergedRegion(new CellRangeAddress(4, 4, 0, 4));

        // En-têtes pour la liste
        Row headerRow = sheet.createRow(5);
        String[] headers = {"ID", "Nom", "Description", "Durée", "Utilisateur ID"};

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Données des 5 derniers cours
        List<Cour> lastFiveCourses = allCoursList.stream()
                .sorted(Comparator.comparingInt(Cour::getId).reversed())
                .limit(5)
                .collect(Collectors.toList());

        int rowNum = 6;
        for (Cour cour : lastFiveCourses) {
            Row row = sheet.createRow(rowNum++);

            Cell idCell = row.createCell(0);
            idCell.setCellValue(cour.getId());
            idCell.setCellStyle(dataStyle);

            Cell nomCell = row.createCell(1);
            nomCell.setCellValue(cour.getNom());
            nomCell.setCellStyle(dataStyle);

            Cell descCell = row.createCell(2);
            descCell.setCellValue(cour.getDescription());
            descCell.setCellStyle(dataStyle);

            Cell dureeCell = row.createCell(3);
            dureeCell.setCellValue(cour.getDuree());
            dureeCell.setCellStyle(dataStyle);

            Cell userIdCell = row.createCell(4);
            userIdCell.setCellValue(cour.getUser_id());
            userIdCell.setCellStyle(dataStyle);
        }

        // Date de génération
        Row dateRow = sheet.createRow(rowNum + 2);
        Cell dateCell = dateRow.createCell(0);
        dateCell.setCellValue("Généré le " + new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date()));
    }

    /**
     * Crée la feuille de répartition par durée
     */
    private void createDureeSheet(Sheet sheet, CellStyle titleStyle, CellStyle headerStyle, CellStyle dataStyle) {
        // Titre
        Row titleRow = sheet.createRow(0);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("Répartition des cours par durée");
        titleCell.setCellStyle(titleStyle);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 2));

        // En-têtes
        Row headerRow = sheet.createRow(2);

        Cell durationHeaderCell = headerRow.createCell(0);
        durationHeaderCell.setCellValue("Durée");
        durationHeaderCell.setCellStyle(headerStyle);

        Cell countHeaderCell = headerRow.createCell(1);
        countHeaderCell.setCellValue("Nombre de cours");
        countHeaderCell.setCellStyle(headerStyle);

        Cell percentageHeaderCell = headerRow.createCell(2);
        percentageHeaderCell.setCellValue("Pourcentage");
        percentageHeaderCell.setCellStyle(headerStyle);

        // Grouper les cours par durée et compter
        Map<String, Long> dureeCounts = allCoursList.stream()
                .collect(Collectors.groupingBy(Cour::getDuree, Collectors.counting()));

        // Trier par nombre de cours (décroissant)
        List<Map.Entry<String, Long>> sortedEntries = dureeCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .collect(Collectors.toList());

        // Données
        int rowNum = 3;
        double total = allCoursList.size();

        for (Map.Entry<String, Long> entry : sortedEntries) {
            Row row = sheet.createRow(rowNum++);

            Cell dureeCell = row.createCell(0);
            dureeCell.setCellValue(entry.getKey());
            dureeCell.setCellStyle(dataStyle);

            Cell countCell = row.createCell(1);
            countCell.setCellValue(entry.getValue());
            countCell.setCellStyle(dataStyle);

            Cell percentageCell = row.createCell(2);
            double percentage = (entry.getValue() / total) * 100;
            percentageCell.setCellValue(String.format("%.2f%%", percentage));
            percentageCell.setCellStyle(dataStyle);
        }
    }

    /**
     * Crée la feuille de répartition par utilisateur
     */
    private void createUserSheet(Sheet sheet, CellStyle titleStyle, CellStyle headerStyle, CellStyle dataStyle) {
        // Titre
        Row titleRow = sheet.createRow(0);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("Répartition des cours par utilisateur");
        titleCell.setCellStyle(titleStyle);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 2));

        // En-têtes
        Row headerRow = sheet.createRow(2);

        Cell userHeaderCell = headerRow.createCell(0);
        userHeaderCell.setCellValue("ID Utilisateur");
        userHeaderCell.setCellStyle(headerStyle);

        Cell countHeaderCell = headerRow.createCell(1);
        countHeaderCell.setCellValue("Nombre de cours");
        countHeaderCell.setCellStyle(headerStyle);

        Cell percentageHeaderCell = headerRow.createCell(2);
        percentageHeaderCell.setCellValue("Pourcentage");
        percentageHeaderCell.setCellStyle(headerStyle);

        // Grouper les cours par ID utilisateur et compter
        Map<Integer, Long> userCounts = allCoursList.stream()
                .collect(Collectors.groupingBy(Cour::getUser_id, Collectors.counting()));

        // Trier par nombre de cours (décroissant)
        List<Map.Entry<Integer, Long>> sortedEntries = userCounts.entrySet().stream()
                .sorted(Map.Entry.<Integer, Long>comparingByValue().reversed())
                .collect(Collectors.toList());

        // Données
        int rowNum = 3;
        double total = allCoursList.size();

        for (Map.Entry<Integer, Long> entry : sortedEntries) {
            Row row = sheet.createRow(rowNum++);

            Cell userCell = row.createCell(0);
            userCell.setCellValue("User " + entry.getKey());
            userCell.setCellStyle(dataStyle);

            Cell countCell = row.createCell(1);
            countCell.setCellValue(entry.getValue());
            countCell.setCellStyle(dataStyle);

            Cell percentageCell = row.createCell(2);
            double percentage = (entry.getValue() / total) * 100;
            percentageCell.setCellValue(String.format("%.2f%%", percentage));
            percentageCell.setCellStyle(dataStyle);
        }
    }

    /**
     * Méthode pour retourner à la page principale
     */
    @FXML
    private void retourPage() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wissem/scgestion/back/UI.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Gestion des cours");
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/com/wissem/scgestion/back/stylesheet.css").toExternalForm());
            stage.setScene(scene);

            // Fermer la fenêtre actuelle
            Stage currentStage = (Stage) totalCoursLabel.getScene().getWindow();
            currentStage.close();

            stage.show();
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors du retour à la page principale", e);
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Erreur de navigation : " + e.getMessage());
        }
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
     * Libère les ressources à la fermeture
     */
    public void shutdown() {
        executorService.shutdown();
    }
}