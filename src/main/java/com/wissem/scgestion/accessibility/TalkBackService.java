package com.wissem.scgestion.accessibility;

import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service TalkBack pour l'accessibilité des personnes non-voyantes dans l'application
 * Gère la lecture d'écran, la navigation par clavier et les gestes spécifiques
 */
public class TalkBackService {
    // Constantes pour les messages d'aide
    private static final String HELP_MESSAGE = "Aide TalkBack: Utilisez la touche TAB pour naviguer, " +
            "ENTRÉE pour activer l'élément sélectionné, " +
            "les flèches pour parcourir les listes, " +
            "F1 pour l'aide, " +
            "CTRL+F pour la recherche, " +
            "ÉCHAP pour revenir en arrière.";

    private static final String WELCOME_MESSAGE = "Bienvenue sur Edunova. Mode TalkBack activé. " +
            "Utilisez la touche TAB pour naviguer et ENTRÉE pour sélectionner un élément.";

    // État du TalkBack
    private boolean isEnabled = false;
    private boolean isAnnouncing = false;
    private List<Node> focusableElements = new ArrayList<>();
    private int currentFocusIndex = 0;

    // Instance unique (Singleton)
    private static TalkBackService instance;

    // Gestionnaire de notifications sonores
    private SoundManager soundManager;

    // Constructeur privé (singleton)
    private TalkBackService() {
        soundManager = new SoundManager();
    }

    /**
     * Obtient l'instance unique du service TalkBack
     * @return L'instance TalkBack
     */
    public static TalkBackService getInstance() {
        if (instance == null) {
            instance = new TalkBackService();
        }
        return instance;
    }

    /**
     * Active ou désactive le mode TalkBack
     * @param enabled État d'activation
     * @param scene La scène sur laquelle appliquer TalkBack
     */
    public void setEnabled(boolean enabled, Scene scene) {
        this.isEnabled = enabled;

        if (enabled) {
            // Activer TalkBack
            collectFocusableElements(scene.getRoot());
            setupKeyboardNavigation(scene);
            announceScreen(WELCOME_MESSAGE);
            soundManager.playActivationSound();
        } else {
            // Désactiver TalkBack
            if (scene != null) {
                scene.removeEventFilter(KeyEvent.KEY_PRESSED, this::handleKeyNavigation);
            }
            announceScreen("Mode TalkBack désactivé");
            soundManager.playDeactivationSound();
        }
    }

    /**
     * Indique si le mode TalkBack est activé
     * @return true si TalkBack est actif
     */
    public boolean isEnabled() {
        return isEnabled;
    }

    /**
     * Configure la navigation par clavier sur une scène
     * @param scene La scène à configurer
     */
    public void setupKeyboardNavigation(Scene scene) {
        if (scene != null) {
            scene.addEventFilter(KeyEvent.KEY_PRESSED, this::handleKeyNavigation);
        }
    }

    /**
     * Gère les événements clavier pour la navigation TalkBack
     * @param event L'événement clavier
     */
    private void handleKeyNavigation(KeyEvent event) {
        if (!isEnabled) return;

        // Mettre à jour la liste des éléments si nécessaire
        if (focusableElements.isEmpty() && event.getSource() instanceof Scene) {
            collectFocusableElements(((Scene) event.getSource()).getRoot());
        }

        if (focusableElements.isEmpty()) return;

        switch (event.getCode()) {
            case TAB:
                handleTabNavigation(event);
                break;

            case ENTER:
                activateFocusedElement();
                event.consume();
                break;

            case F1:
                announceHelp();
                event.consume();
                break;

            case ESCAPE:
                announceScreen("Retour en arrière");
                // Le traitement réel du retour arrière est géré dans le contrôleur
                break;

            case UP:
            case DOWN:
                if (isFocusedElementInList()) {
                    navigateInList(event.getCode() == KeyCode.UP ? -1 : 1);
                    event.consume();
                }
                break;

            case HOME:
                if (event.isControlDown()) {
                    navigateToStart();
                    event.consume();
                }
                break;

            case END:
                if (event.isControlDown()) {
                    navigateToEnd();
                    event.consume();
                }
                break;

            case F:
                if (event.isControlDown()) {
                    focusSearchField();
                    event.consume();
                }
                break;

            default:
                break;
        }
    }

    /**
     * Gère la navigation avec la touche Tab
     * @param event L'événement clavier
     */
    private void handleTabNavigation(KeyEvent event) {
        if (!event.isShiftDown()) {
            // Tab - avancer
            currentFocusIndex = (currentFocusIndex + 1) % focusableElements.size();
        } else {
            // Shift+Tab - reculer
            currentFocusIndex = (currentFocusIndex - 1 + focusableElements.size()) % focusableElements.size();
        }

        Node targetNode = focusableElements.get(currentFocusIndex);
        targetNode.requestFocus();

        // Jouer un son de navigation
        soundManager.playNavigationSound();

        // Annoncer l'élément
        announceElementDescription(targetNode);

        event.consume();
    }

    /**
     * Active l'élément actuellement sélectionné
     */
    private void activateFocusedElement() {
        if (currentFocusIndex >= 0 && currentFocusIndex < focusableElements.size()) {
            Node focusedNode = focusableElements.get(currentFocusIndex);

            // Jouer un son d'activation
            soundManager.playSelectionSound();

            // Activer différents types d'éléments
            if (focusedNode instanceof Label && ((Label) focusedNode).getOnMouseClicked() != null) {
                ((Label) focusedNode).getOnMouseClicked().handle(null);
                announceScreen("Action exécutée");
            } else {
                // Simuler un clic
                focusedNode.fireEvent(new javafx.scene.input.MouseEvent(
                        javafx.scene.input.MouseEvent.MOUSE_CLICKED,
                        0, 0, 0, 0, javafx.scene.input.MouseButton.PRIMARY, 1,
                        true, true, true, true, true, true, true, true, true, true, null
                ));
                announceScreen("Action exécutée");
            }
        }
    }

    /**
     * Vérifie si l'élément actuellement sélectionné fait partie d'une liste
     * @return true si l'élément est dans une liste
     */
    private boolean isFocusedElementInList() {
        if (currentFocusIndex >= 0 && currentFocusIndex < focusableElements.size()) {
            Node focusedNode = focusableElements.get(currentFocusIndex);

            // Vérifier si le parent existe et son role accessible
            if (focusedNode.getParent() != null) {
                // Vérifier si le parent est une liste via son id ou ses propriétés
                Parent parent = focusedNode.getParent();
                String parentId = parent.getId();

                // Vérifier si l'élément lui-même est un item de liste
                // via une vérification plus robuste
                boolean isListItem = false;
                if (focusedNode.getId() != null && focusedNode.getId().contains("item")) {
                    isListItem = true;
                }

                // Vérifier via le style ou d'autres attributs
                boolean isInList = false;
                if (parentId != null && (parentId.contains("list") ||
                        parentId.equals("recenthb") ||
                        parentId.equals("touslecoure"))) {
                    isInList = true;
                }

                // Retourner vrai si c'est un élément de liste ou dans une liste
                return isListItem || isInList;
            }
        }
        return false;
    }

    /**
     * Navigation dans une liste avec les flèches
     * @param direction Direction (1 pour bas, -1 pour haut)
     */
    private void navigateInList(int direction) {
        // Trouver les éléments de la même liste
        Node currentNode = focusableElements.get(currentFocusIndex);
        Parent parent = currentNode.getParent();

        List<Node> listItems = new ArrayList<>();
        int currentIndexInList = 0;

        // Collecter tous les éléments de la même liste
        for (int i = 0; i < focusableElements.size(); i++) {
            Node node = focusableElements.get(i);
            if (node.getParent() == parent) {
                listItems.add(node);
                if (node == currentNode) {
                    currentIndexInList = listItems.size() - 1;
                }
            }
        }

        if (!listItems.isEmpty()) {
            // Calculer le nouvel index dans la liste
            int newIndexInList = (currentIndexInList + direction + listItems.size()) % listItems.size();
            Node targetNode = listItems.get(newIndexInList);

            // Trouver l'index global du nœud cible
            for (int i = 0; i < focusableElements.size(); i++) {
                if (focusableElements.get(i) == targetNode) {
                    currentFocusIndex = i;
                    targetNode.requestFocus();
                    announceElementDescription(targetNode);
                    soundManager.playNavigationSound();
                    break;
                }
            }
        }
    }

    /**
     * Navigue vers le premier élément focusable
     */
    private void navigateToStart() {
        if (!focusableElements.isEmpty()) {
            currentFocusIndex = 0;
            focusableElements.get(0).requestFocus();
            announceScreen("Navigation au début de la page");
            announceElementDescription(focusableElements.get(0));
            soundManager.playNavigationSound();
        }
    }

    /**
     * Navigue vers le dernier élément focusable
     */
    private void navigateToEnd() {
        if (!focusableElements.isEmpty()) {
            currentFocusIndex = focusableElements.size() - 1;
            focusableElements.get(currentFocusIndex).requestFocus();
            announceScreen("Navigation à la fin de la page");
            announceElementDescription(focusableElements.get(currentFocusIndex));
            soundManager.playNavigationSound();
        }
    }

    /**
     * Donne le focus au champ de recherche
     */
    private void focusSearchField() {
        // Recherche du champ de recherche
        for (int i = 0; i < focusableElements.size(); i++) {
            Node node = focusableElements.get(i);
            if (node.getId() != null && node.getId().equals("searchField")) {
                currentFocusIndex = i;
                node.requestFocus();
                announceScreen("Recherche activée. Saisissez votre texte puis appuyez sur Entrée pour rechercher.");
                soundManager.playActivationSound();
                break;
            }
        }
    }

    /**
     * Collecte tous les éléments focusables à partir d'un nœud racine
     * @param root Le nœud racine
     */
    public void collectFocusableElements(Node root) {
        focusableElements.clear();
        collectFocusableElementsFromNode(root);

        // Si aucun élément n'est focusable, rendre le premier élément focusable
        if (focusableElements.isEmpty() && root instanceof Parent) {
            List<Node> allNodes = getAllNodes((Parent) root);
            if (!allNodes.isEmpty()) {
                Node firstNode = allNodes.get(0);
                firstNode.setFocusTraversable(true);
                focusableElements.add(firstNode);
            }
        }
    }

    /**
     * Collecte tous les nœuds d'un parent
     * @param parent Le parent
     * @return Liste de tous les nœuds
     */
    private List<Node> getAllNodes(Parent parent) {
        List<Node> nodes = new ArrayList<>();
        for (Node node : parent.getChildrenUnmodifiable()) {
            nodes.add(node);
            if (node instanceof Parent) {
                nodes.addAll(getAllNodes((Parent) node));
            }
        }
        return nodes;
    }

    /**
     * Collecte récursivement les éléments focusables à partir d'un nœud
     * @param node Le nœud parent
     */
    private void collectFocusableElementsFromNode(Node node) {
        if (node == null) return;

        // Ajouter le nœud s'il est focusable ou a un gestionnaire de clic
        boolean isFocusable = false;

        // Vérification de la capacité de focus
        if (node.isFocusTraversable()) {
            isFocusable = true;
        }
        // Vérification si c'est un Label avec un gestionnaire de clic
        else if (node instanceof Label && ((Label) node).getOnMouseClicked() != null) {
            isFocusable = true;
        }
        // Vérification via l'ID ou d'autres attributs
        else if (node.getId() != null) {
            String id = node.getId();
            if (id.contains("button") || id.contains("btn") ||
                    id.contains("link") || id.contains("menu") ||
                    id.contains("checkbox") || id.contains("radio") ||
                    id.contains("combo") || id.contains("text") ||
                    id.contains("field") || id.contains("item")) {

                isFocusable = true;
            }
        }

        if (isFocusable) {
            focusableElements.add(node);
        }

        // Rechercher récursivement dans les enfants
        if (node instanceof Parent) {
            for (Node child : ((Parent) node).getChildrenUnmodifiable()) {
                collectFocusableElementsFromNode(child);
            }
        }
    }

    /**
     * Annonce la description d'un élément pour les lecteurs d'écran
     * @param node L'élément à décrire
     */
    public void announceElementDescription(Node node) {
        if (!isEnabled) return;

        String description = "";

        // Obtenir la description accessible
        if (node.getAccessibleText() != null && !node.getAccessibleText().isEmpty()) {
            description = node.getAccessibleText();
        } else if (node instanceof Label) {
            description = ((Label) node).getText();
        } else if (node.getId() != null) {
            description = "Élément " + describeElementType(node);

            // Ajouter l'ID si disponible pour aider à identifier l'élément
            if (!node.getId().isEmpty()) {
                description += " " + node.getId();
            }
        } else {
            description = "Élément non identifié";
        }

        // Ajouter l'aide contextuelle si disponible
        if (node.getAccessibleHelp() != null && !node.getAccessibleHelp().isEmpty()) {
            description += ". " + node.getAccessibleHelp();
        }

        // Annoncer la description
        announceScreen(description);
    }


    private String describeElementType(Node node) {
        String id = node.getId() != null ? node.getId().toLowerCase() : "";

        if (id.contains("button") || id.contains("btn")) {
            return "bouton";
        } else if (id.contains("checkbox") || id.contains("check")) {
            return "case à cocher";
        } else if (id.contains("combo") || id.contains("dropdown")) {
            return "liste déroulante";
        } else if (id.contains("image") || id.contains("img") || id.contains("icon")) {
            return "image";
        } else if (id.contains("list")) {
            return "liste";
        } else if (id.contains("item")) {
            return "élément de liste";
        } else if (id.contains("menu")) {
            return "menu";
        } else if (id.contains("radio")) {
            return "bouton radio";
        } else if (id.contains("text") || id.contains("label")) {
            return "texte";
        } else if (id.contains("field") || id.contains("input")) {
            return "champ de texte";
        } else if (id.contains("link")) {
            return "lien";
        }

        // Par défaut, utiliser le nom de la classe
        return node.getClass().getSimpleName().toLowerCase();
    }


    public void announceHelp() {
        if (!isEnabled) return;

        announceScreen(HELP_MESSAGE);

        // Afficher également une boîte de dialogue d'aide pour les utilisateurs voyants
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Aide TalkBack");
        alert.setHeaderText("Guide d'utilisation du mode TalkBack");
        alert.setContentText(HELP_MESSAGE);

        // Rendre la boîte de dialogue accessible
        alert.getDialogPane().getScene().getWindow().setOnCloseRequest(e ->
                announceScreen("Fenêtre d'aide fermée. Retour à l'application.")
        );

        alert.showAndWait();
    }


    public void announceScreen(String message) {
        if (!isEnabled) return;

        // Éviter les annonces simultanées
        if (isAnnouncing) return;

        isAnnouncing = true;

        // Afficher le message dans la console pour le développement
        System.out.println("LECTEUR D'ÉCRAN: " + message);
        speak(message);

        // Dans une application réelle, utiliser l'API JavaFX Accessible
        try {
            // Créer un nœud temporaire pour l'annonce
            Label announcement = new Label(message);

            // Utiliser un ID et des propriétés qui indiquent que c'est une alerte
            announcement.setId("screenReaderAlert");
            announcement.getStyleClass().add("screen-reader-alert");
            announcement.setVisible(false);

            // Trouver une scène pour ajouter l'annonce
            Scene scene = null;
            if (!focusableElements.isEmpty()) {
                scene = focusableElements.get(0).getScene();
            }

            if (scene != null && scene.getRoot() instanceof Parent) {
                Parent root = scene.getRoot();

                // Ajouter temporairement le nœud d'annonce
                if (root instanceof javafx.scene.layout.Pane) {
                    ((javafx.scene.layout.Pane) root).getChildren().add(announcement);

                    // Retirer après un court délai
                    new Thread(() -> {
                        try {
                            Thread.sleep(100);  // Attendre que l'annonce soit lue
                            javafx.application.Platform.runLater(() -> {
                                ((javafx.scene.layout.Pane) root).getChildren().remove(announcement);
                                isAnnouncing = false;
                            });
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                            isAnnouncing = false;
                        }
                    }).start();
                } else {
                    isAnnouncing = false;
                }
            } else {
                isAnnouncing = false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            isAnnouncing = false;
        }
    }


    public Optional<ButtonType> showAccessibleAlert(Alert.AlertType type, String title, String message) {
        // Annoncer l'alerte
        announceScreen(title + ": " + message);

        // Créer l'alerte
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        // Rendre la boîte de dialogue accessible
        alert.getDialogPane().getScene().addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                announceScreen("Fermeture de la fenêtre d'alerte");
                alert.close();
            }
        });

        // Retourner le résultat
        return alert.showAndWait();
    }



    public void setupTalkBackGestures(Node node, String description, Runnable action) {
        if (!isEnabled) return;

        // Variables pour suivre les gestes
        final int[] tapCount = {0};
        final long[] lastTapTime = {0};

        // Écouteur de clic pour détecter les doubles tapotements
        node.setOnMouseClicked(event -> {
            long currentTime = System.currentTimeMillis();

            if (currentTime - lastTapTime[0] < 500) { // Double tap détecté
                tapCount[0] = 0;
                lastTapTime[0] = 0;

                // Jouer un son d'activation
                soundManager.playSelectionSound();

                // Annoncer l'action
                announceScreen(description);

                // Exécuter l'action
                action.run();
            } else {
                // Premier tap, annoncer le nœud
                tapCount[0] = 1;
                lastTapTime[0] = currentTime;

                // Jouer un son de navigation
                soundManager.playNavigationSound();

                // Annoncer la description du nœud pour le premier tap
                if (node.getAccessibleText() != null) {
                    announceScreen(node.getAccessibleText());
                } else if (node instanceof Label) {
                    announceScreen(((Label) node).getText());
                } else {
                    announceScreen("Élément sélectionné. Tapez à nouveau pour activer.");
                }
            }
        });
    }


    public void refreshFocusableElements(Scene scene) {
        if (scene != null) {
            collectFocusableElements(scene.getRoot());
        }
    }
    public void speak(String text) {
        try {
            // Échapper les caractères spéciaux
            String escapedText = text.replace("\"", "\\\"");

            // Commande pour utiliser la voix féminine en français
            String command = "\"C:\\Program Files\\eSpeak NG\\espeak-ng.exe\" -v fr+f6 \"" + escapedText + "\"";

            // Exécution de la commande
            Runtime.getRuntime().exec(command);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }



}