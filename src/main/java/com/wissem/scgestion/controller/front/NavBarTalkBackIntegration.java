package com.wissem.scgestion.controllers.front;

import com.wissem.scgestion.accessibility.TalkBackService;
import com.wissem.scgestion.accessibility.TalkBackSettingsDialog;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

/**
 * Cette classe montre comment ajouter un menu d'accessibilité TalkBack
 * dans la barre de navigation de votre application
 */
public class NavBarTalkBackIntegration {

    private TalkBackService talkBackService;

    @FXML
    private MenuButton settingsMenu; // Bouton de paramètres existant dans votre UI.fxml

    /**
     * Initialise le menu d'accessibilité dans la barre de navigation
     */
    public void initAccessibilityMenu() {
        // Obtenir l'instance unique du service TalkBack
        talkBackService = TalkBackService.getInstance();

        // Créer un bouton d'accessibilité pour la barre de navigation
        // Si vous avez déjà un bouton de paramètres dans votre application,
        // vous pouvez simplement y ajouter les éléments d'accessibilité

        // Option 1: Ajouter à un menu existant comme un MenuButton
        if (settingsMenu != null) {
            // Créer un séparateur pour le menu
            javafx.scene.control.SeparatorMenuItem separator = new javafx.scene.control.SeparatorMenuItem();

            // Créer l'élément de menu pour l'accessibilité
            MenuItem accessibilityItem = new MenuItem("Accessibilité TalkBack");

            // Ajouter une icône d'accessibilité
            try {
                ImageView icon = new ImageView(new Image(getClass().getResourceAsStream("/com/wissem/scgestion/imagesW/accessibility_icon.png")));
                icon.setFitWidth(16);
                icon.setFitHeight(16);
                accessibilityItem.setGraphic(icon);
            } catch (Exception e) {
                // Continuer sans icône si l'image n'est pas trouvée
                System.err.println("Icône d'accessibilité non trouvée");
            }

            // Configurer l'action d'ouverture des paramètres TalkBack
            accessibilityItem.setOnAction(event -> {
                openTalkBackSettings();
            });

            // Ajouter l'élément au menu existant
            settingsMenu.getItems().addAll(separator, accessibilityItem);

            // Configurer l'accessibilité pour l'élément de menu
            // MenuItem n'a pas les méthodes setAccessibleText et setAccessibleHelp
            // Utiliser seulement setId pour identifier l'élément
            accessibilityItem.setId("talkback_settings_item");

            // Note: MenuItem n'implémente pas les méthodes d'accessibilité comme
            // setAccessibleText et setAccessibleHelp
        }

        // Option 2: Créer un bouton dédié à l'accessibilité dans la barre de navigation
        // (à ajouter dans votre fichier FXML ou programmatiquement)
        Button accessibilityButton = createAccessibilityButton();
    }

    /**
     * Crée un bouton d'accessibilité dédié
     * Ce bouton peut être ajouté à votre barre de navigation
     * @return Le bouton d'accessibilité
     */
    private Button createAccessibilityButton() {
        Button accessButton = new Button();

        // Configurer l'apparence du bouton
        try {
            ImageView icon = new ImageView(new Image(getClass().getResourceAsStream("/com/wissem/scgestion/imagesW/accessibility_icon.png")));
            icon.setFitWidth(18);
            icon.setFitHeight(18);
            accessButton.setGraphic(icon);
        } catch (Exception e) {
            // Utiliser du texte si l'icône n'est pas disponible
            accessButton.setText("A11y");
        }

        // Style CSS pour le bouton (à adapter à votre charte graphique)
        accessButton.getStyleClass().add("nav-button");
        accessButton.getStyleClass().add("accessibility-button");

        // Configurer l'accessibilité du bouton
        accessButton.setId("accessibility_button");

        // Vérifier si la classe Button prend en charge les méthodes d'accessibilité
        try {
            // Ces lignes peuvent ne pas fonctionner dans toutes les versions de JavaFX
            // Les placer dans un bloc try-catch pour éviter les erreurs
            accessButton.setAccessibleText("Accessibilité");
            accessButton.setAccessibleHelp("Ouvre les paramètres d'accessibilité pour configurer TalkBack");
        } catch (Exception e) {
            System.err.println("Méthodes d'accessibilité non disponibles pour Button: " + e.getMessage());
        }

        // Ajouter l'action pour ouvrir les paramètres
        accessButton.setOnAction(event -> {
            openTalkBackSettings();
        });

        return accessButton;
    }

    /**
     * Ouvre la fenêtre de configuration TalkBack
     */
    private void openTalkBackSettings() {
        if (settingsMenu != null && settingsMenu.getScene() != null) {
            TalkBackSettingsDialog dialog = new TalkBackSettingsDialog(
                    talkBackService,
                    (Stage) settingsMenu.getScene().getWindow()
            );
            dialog.show();
        }
    }

    /**
     * Active ou désactive rapidement TalkBack
     * Cette méthode peut être liée à un raccourci clavier global
     */
    public void toggleTalkBack() {
        if (settingsMenu != null && settingsMenu.getScene() != null) {
            boolean currentState = talkBackService.isEnabled();
            talkBackService.setEnabled(!currentState, settingsMenu.getScene());
        }
    }
}