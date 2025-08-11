package com.wissem.scgestion.accessibility;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/**
 * Fenêtre de configuration du service TalkBack
 * Permet aux utilisateurs de personnaliser les fonctionnalités d'accessibilité
 */
public class TalkBackSettingsDialog {
    private final TalkBackService talkBackService;
    private final Stage parentStage;

    // Options de configuration
    private boolean enableSounds = true;
    private boolean enableGestures = true;
    private int speechRate = 5; // 1-10, 5 étant la vitesse normale
    private String voiceType = "Femme";

    /**
     * Constructeur
     * @param talkBackService Service TalkBack à configurer
     * @param parentStage Fenêtre parente
     */
    public TalkBackSettingsDialog(TalkBackService talkBackService, Stage parentStage) {
        this.talkBackService = talkBackService;
        this.parentStage = parentStage;
    }

    /**
     * Méthode utilitaire pour définir les propriétés d'accessibilité de manière sécurisée
     * @param node Le nœud à configurer
     * @param text Le texte accessible
     * @param help L'aide accessible
     */
    private void setAccessibleProps(Object node, String text, String help) {
        try {
            // Vérifier le type et appliquer les méthodes appropriées
            if (node instanceof Labeled) {
                Labeled labeled = (Labeled) node;
                labeled.setAccessibleText(text);
                labeled.setAccessibleHelp(help);
            } else if (node instanceof Control) {
                Control control = (Control) node;
                control.setAccessibleText(text);
                control.setAccessibleHelp(help);
            }
            // Autres types peuvent être ajoutés selon les besoins
        } catch (Exception e) {
            System.err.println("Erreur de définition des propriétés d'accessibilité: " + e.getMessage());
        }
    }

    /**
     * Affiche la fenêtre de configuration
     */
    public void show() {
        // Créer la fenêtre de dialogue
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initOwner(parentStage);
        dialog.setTitle("Configuration TalkBack");
        dialog.initStyle(StageStyle.UTILITY);

        // Conteneur principal
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.TOP_CENTER);
        root.setStyle("-fx-background-color: white;");

        // Titre
        Text title = new Text("Configuration de l'accessibilité TalkBack");
        title.setFont(Font.font("System", FontWeight.BOLD, 16));
        title.setFill(Color.web("#2262c6"));

        // Section activation TalkBack
        CheckBox enableTalkBack = new CheckBox("Activer TalkBack");
        enableTalkBack.setSelected(talkBackService.isEnabled());
        enableTalkBack.setFont(Font.font("System", 14));
        enableTalkBack.setId("enableTalkBack");
        setAccessibleProps(enableTalkBack, "Activer TalkBack",
                "Cochez pour activer le lecteur d'écran TalkBack");

        // Section des sons
        CheckBox enableSoundsCheckBox = new CheckBox("Activer les sons de navigation");
        enableSoundsCheckBox.setSelected(enableSounds);
        enableSoundsCheckBox.setFont(Font.font("System", 14));
        enableSoundsCheckBox.setId("enableSounds");
        setAccessibleProps(enableSoundsCheckBox, "Activer les sons",
                "Cochez pour activer les retours sonores pendant la navigation");

        // Section des gestes
        CheckBox enableGesturesCheckBox = new CheckBox("Activer les gestes tactiles (double-tap)");
        enableGesturesCheckBox.setSelected(enableGestures);
        enableGesturesCheckBox.setFont(Font.font("System", 14));
        enableGesturesCheckBox.setId("enableGestures");
        setAccessibleProps(enableGesturesCheckBox, "Activer les gestes tactiles",
                "Cochez pour activer la reconnaissance des gestes comme le double-tap");

        // Section vitesse de parole
        HBox speechRateBox = new HBox(10);
        speechRateBox.setAlignment(Pos.CENTER_LEFT);

        Label speechRateLabel = new Label("Vitesse de parole:");
        speechRateLabel.setFont(Font.font("System", 14));

        Slider speechRateSlider = new Slider(1, 10, speechRate);
        speechRateSlider.setShowTickLabels(true);
        speechRateSlider.setShowTickMarks(true);
        speechRateSlider.setMajorTickUnit(1);
        speechRateSlider.setMinorTickCount(0);
        speechRateSlider.setSnapToTicks(true);
        speechRateSlider.setPrefWidth(200);
        speechRateSlider.setId("speechRate");
        setAccessibleProps(speechRateSlider, "Vitesse de parole",
                "Ajustez pour changer la vitesse de parole du lecteur d'écran");

        Label slowLabel = new Label("Lent");
        Label fastLabel = new Label("Rapide");

        speechRateBox.getChildren().addAll(speechRateLabel, slowLabel, speechRateSlider, fastLabel);

        // Section type de voix
        HBox voiceTypeBox = new HBox(10);
        voiceTypeBox.setAlignment(Pos.CENTER_LEFT);

        Label voiceTypeLabel = new Label("Type de voix:");
        voiceTypeLabel.setFont(Font.font("System", 14));

        ComboBox<String> voiceTypeCombo = new ComboBox<>();
        voiceTypeCombo.getItems().addAll("Homme", "Femme", "Enfant");
        voiceTypeCombo.setValue(voiceType);
        voiceTypeCombo.setId("voiceType");
        setAccessibleProps(voiceTypeCombo, "Type de voix",
                "Sélectionnez le type de voix pour le lecteur d'écran");

        voiceTypeBox.getChildren().addAll(voiceTypeLabel, voiceTypeCombo);

        // Section de description des raccourcis clavier
        TitledPane shortcutsPane = new TitledPane();
        shortcutsPane.setText("Raccourcis clavier disponibles");

        VBox shortcutsBox = new VBox(5);
        shortcutsBox.setPadding(new Insets(10));

        shortcutsBox.getChildren().addAll(
                new Label("F11: Activer/désactiver TalkBack"),
                new Label("TAB / Shift+TAB: Naviguer entre les éléments"),
                new Label("ENTRÉE: Activer l'élément sélectionné"),
                new Label("Flèches HAUT/BAS: Naviguer dans une liste"),
                new Label("F1: Afficher l'aide"),
                new Label("Ctrl+F: Activer la recherche"),
                new Label("Ctrl+HOME: Aller au début"),
                new Label("Ctrl+END: Aller à la fin"),
                new Label("ÉCHAP: Revenir en arrière / fermer un dialogue")
        );

        shortcutsPane.setContent(shortcutsBox);

        // Boutons
        HBox buttonsBox = new HBox(10);
        buttonsBox.setAlignment(Pos.CENTER);

        Button saveButton = new Button("Appliquer");
        saveButton.setDefaultButton(true);
        saveButton.setId("saveButton");
        setAccessibleProps(saveButton, "Appliquer les modifications",
                "Enregistre et applique les modifications à la configuration TalkBack");

        saveButton.setOnAction(e -> {
            // Sauvegarder les configurations
            boolean newTalkBackState = enableTalkBack.isSelected();
            enableSounds = enableSoundsCheckBox.isSelected();
            enableGestures = enableGesturesCheckBox.isSelected();
            speechRate = (int) speechRateSlider.getValue();
            voiceType = voiceTypeCombo.getValue();

            // Appliquer les modifications
            Scene parentScene = parentStage.getScene();
            if (parentScene != null) {
                if (talkBackService.isEnabled() != newTalkBackState) {
                    talkBackService.setEnabled(newTalkBackState, parentScene);
                }

                // Si le service était activé, annoncer les changements
                if (newTalkBackState) {
                    talkBackService.announceScreen("Configuration TalkBack mise à jour");
                }
            }

            dialog.close();
        });

        Button testButton = new Button("Tester la voix");
        testButton.setId("testButton");
        setAccessibleProps(testButton, "Tester la voix",
                "Permet de tester les paramètres de voix actuels");

        testButton.setOnAction(e -> {
            talkBackService.announceScreen("Ceci est un test de la synthèse vocale TalkBack. " +
                    "Vitesse configurée à " + speechRateSlider.getValue() + " sur 10. " +
                    "Type de voix: " + voiceTypeCombo.getValue() + ".");
        });

        Button cancelButton = new Button("Annuler");
        cancelButton.setCancelButton(true);
        cancelButton.setId("cancelButton");
        setAccessibleProps(cancelButton, "Annuler",
                "Ferme la fenêtre sans enregistrer les modifications");

        cancelButton.setOnAction(e -> dialog.close());

        buttonsBox.getChildren().addAll(testButton, saveButton, cancelButton);

        // Ajouter tous les éléments au conteneur principal
        root.getChildren().addAll(
                title,
                new Separator(),
                enableTalkBack,
                enableSoundsCheckBox,
                enableGesturesCheckBox,
                speechRateBox,
                voiceTypeBox,
                new Separator(),
                shortcutsPane,
                buttonsBox
        );

        // Configurer les raccourcis clavier
        Scene scene = new Scene(root, 500, 500);
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                dialog.close();
            } else if (event.getCode() == KeyCode.ENTER && !event.isConsumed()) {
                saveButton.fire();
            }
        });

        // Annoncer l'ouverture du dialogue
        if (talkBackService.isEnabled()) {
            talkBackService.announceScreen("Configuration TalkBack ouverte. Utilisez TAB pour naviguer entre les options.");
        }

        dialog.setScene(scene);
        dialog.show();
    }
}
