package com.wissem.scgestion.front;

<?xml version="1.0" encoding="UTF-8"?>

<?import javafx.geometry.Insets?>
<?import javafx.scene.control.Label?>
<?import javafx.scene.control.ScrollPane?>
<?import javafx.scene.control.TextField?>
<?import javafx.scene.image.Image?>
<?import javafx.scene.image.ImageView?>
<?import javafx.scene.layout.AnchorPane?>
<?import javafx.scene.layout.HBox?>
<?import javafx.scene.layout.VBox?>
<?import javafx.scene.text.Font?>

<AnchorPane prefHeight="580.0" prefWidth="981.0" stylesheets="@stylesheet.css" xmlns="http://javafx.com/javafx/23.0.1" xmlns:fx="http://javafx.com/fxml/1" fx:controller="com.wissem.scgestion.controller.front.UICOntroller" focusTraversable="true">
    <children>
        <!-- Navbar -->
        <HBox alignment="CENTER_LEFT" layoutX="0.0" layoutY="0.0" prefHeight="60.0" prefWidth="981.0" spacing="20.0" style="-fx-background-color: #ffffff;" styleClass="navbar" AnchorPane.leftAnchor="0.0" AnchorPane.rightAnchor="0.0" AnchorPane.topAnchor="0.0">
            <children>
                <!-- Logo avec description d'accessibilité -->
                <ImageView fitHeight="44.0" fitWidth="51.0" pickOnBounds="true" preserveRatio="true" focusTraversable="true" accessibleRole="IMAGE" accessibleText="Logo de l'application Edunova">
                    <image>
                        <Image url="@../images/logo.jpeg" />
                    </image>
                </ImageView>

                <Label text="Edunova" textFill="#2262c6" accessibleText="Edunova" accessibleHelp="Nom de l'application">
                    <font>
                        <Font name="Berlin Sans FB" size="20.0" />
                    </font>
                </Label>

                <Label onMouseClicked="#openUix" styleClass="nav-item" text="Mes Cours" textFill="#2262c6" focusTraversable="true" accessibleRole="BUTTON" accessibleText="Mes Cours" accessibleHelp="Cliquez pour voir vos cours" />
                <Label styleClass="nav-item" text="Mes Club" textFill="#2262c6" focusTraversable="true" accessibleRole="BUTTON" accessibleText="Mes Clubs" accessibleHelp="Cliquez pour voir vos clubs" />
                <Label styleClass="nav-item" text="Mes Blog" textFill="#2262c6" focusTraversable="true" accessibleRole="BUTTON" accessibleText="Mes Blogs" accessibleHelp="Cliquez pour voir vos blogs" />
                <Label styleClass="nav-item" text="Mes User" textFill="#2262c6" focusTraversable="true" accessibleRole="BUTTON" accessibleText="Mes Utilisateurs" accessibleHelp="Cliquez pour voir les utilisateurs" />
                <Label styleClass="nav-item" text="Starred" textFill="#2262c6" focusTraversable="true" accessibleRole="BUTTON" accessibleText="Éléments favoris" accessibleHelp="Cliquez pour voir vos éléments favoris" />
                <Label styleClass="nav-item" text="Trash" textFill="#2262c6" focusTraversable="true" accessibleRole="BUTTON" accessibleText="Corbeille" accessibleHelp="Cliquez pour voir la corbeille" />
                <Label styleClass="nav-item" text="Backups" textFill="#2262c6" focusTraversable="true" accessibleRole="BUTTON" accessibleText="Sauvegardes" accessibleHelp="Cliquez pour voir vos sauvegardes" />

                <!-- Spacer -->
                <HBox HBox.hgrow="ALWAYS" />

                <!-- Icons avec descriptions d'accessibilité -->
                <ImageView fitHeight="22.0" fitWidth="18.0" pickOnBounds="true" preserveRatio="true" focusTraversable="true" accessibleRole="BUTTON" accessibleText="Notifications" accessibleHelp="Cliquez pour voir vos notifications">
                    <image>
                        <Image url="@../images/icons8_bell_24px.png" />
                    </image>
                </ImageView>

                <ImageView fitHeight="22.0" fitWidth="18.0" pickOnBounds="true" preserveRatio="true" focusTraversable="true" accessibleRole="BUTTON" accessibleText="Aide" accessibleHelp="Cliquez pour obtenir de l'aide">
                    <image>
                        <Image url="@../images/icons8_help_32px.png" />
                    </image>
                </ImageView>

                <ImageView fitHeight="22.0" fitWidth="18.0" pickOnBounds="true" preserveRatio="true" focusTraversable="true" accessibleRole="BUTTON" accessibleText="Paramètres" accessibleHelp="Cliquez pour accéder aux paramètres">
                    <image>
                        <Image url="@../images/icons8_settings_26px.png" />
                    </image>
                </ImageView>

                <ImageView fitHeight="22.0" fitWidth="18.0" pickOnBounds="true" preserveRatio="true" focusTraversable="true" accessibleRole="BUTTON" accessibleText="Options avancées" accessibleHelp="Cliquez pour accéder aux options avancées">
                    <image>
                        <Image url="@../images/icons8_slider_50px.png" />
                    </image>
                </ImageView>
            </children>
            <padding>
                <Insets left="10.0" right="10.0" />
            </padding>
        </HBox>

        <!-- Main Content Container -->
        <VBox layoutX="0.0" layoutY="60.0" spacing="15.0" AnchorPane.bottomAnchor="0.0" AnchorPane.leftAnchor="0.0" AnchorPane.rightAnchor="0.0" AnchorPane.topAnchor="60.0">
            <padding>
                <Insets bottom="20.0" left="20.0" right="20.0" top="20.0" />
            </padding>

            <children>
                <!-- Header with search bar -->
                <HBox alignment="CENTER_LEFT" spacing="20.0">
                    <children>
                        <Label styleClass="section-title" text="Mes Cours" textFill="#2262c6" accessibleText="Mes Cours" accessibleHelp="Section principale pour vos cours">
                            <font>
                                <Font name="Berlin Sans FB" size="24.0" />
                            </font>
                        </Label>
                  <ImageView fitHeight="41.0" fitWidth="47.0" onMouseClicked="#openFav" pickOnBounds="true" preserveRatio="true" focusTraversable="true" accessibleRole="BUTTON" accessibleText="Voir mes cours favoris" accessibleHelp="Cliquez pour voir vos cours favoris">
                     <image>
                        <Image url="@fav.png" />
                     </image>
                  </ImageView>

                        <HBox prefHeight="41.0" prefWidth="493.0" HBox.hgrow="ALWAYS" />

                        <!-- Search Box Container avec accessibilité améliorée -->
                        <HBox alignment="CENTER_RIGHT" styleClass="search-box" accessibleRole="SEARCH_BOX" accessibleText="Recherche de cours">
                            <children>
                                <ImageView fitHeight="16.0" fitWidth="16.0" pickOnBounds="true" preserveRatio="true" accessibleRole="IMAGE" accessibleText="Icône de recherche">
                                    <image>
                                        <Image url="@../images/icons8_search_24px.png" />
                                    </image>
                                    <HBox.margin>
                                        <Insets left="10.0" />
                                    </HBox.margin>
                                </ImageView>
                                <TextField fx:id="searchField" onKeyReleased="#handleSearch" prefHeight="30.0" promptText="Chercher un cours" styleClass="search-field" HBox.hgrow="ALWAYS" focusTraversable="true" accessibleRole="TEXT_FIELD" accessibleText="Chercher un cours" accessibleHelp="Tapez pour rechercher des cours">
                                    <font>
                                        <Font name="Berlin Sans FB" size="13.0" />
                                    </font>
                                </TextField>
                            </children>
                        </HBox>
                    </children>
                </HBox>

                <!-- Recent Courses Section -->
                <VBox spacing="10.0">
                    <children>
                        <Label styleClass="section-subtitle" text="Recent" textFill="#545352" accessibleText="Cours récents" accessibleHelp="Liste des cours consultés récemment">
                            <font>
                                <Font name="Berlin Sans FB" size="14.0" />
                            </font>
                        </Label>

                        <!-- Recent Courses Container -->
                        <ScrollPane fitToWidth="true" hbarPolicy="NEVER" styleClass="transparent-scroll-pane" VBox.vgrow="NEVER" accessibleRole="SCROLL_PANE" accessibleText="Liste horizontale des cours récents" focusTraversable="true">
                            <content>
                                <HBox fx:id="recenthb" spacing="15.0" />
                            </content>
                        </ScrollPane>
                    </children>
                </VBox>

                <!-- All Courses Section -->
                <VBox spacing="10.0" VBox.vgrow="ALWAYS">
                    <children>
                        <Label styleClass="section-subtitle" text="Tous les Cours" textFill="#545352" accessibleText="Tous les cours" accessibleHelp="Liste complète de tous vos cours">
                            <font>
                                <Font name="Berlin Sans FB" size="14.0" />
                            </font>
                        </Label>

                        <!-- All Courses Container -->
                        <ScrollPane fitToHeight="true" fitToWidth="true" styleClass="transparent-scroll-pane" VBox.vgrow="ALWAYS" accessibleRole="SCROLL_PANE" accessibleText="Liste verticale de tous les cours" focusTraversable="true">
                            <content>
                                <VBox fx:id="touslecoure" spacing="5.0" />
                            </content>
                        </ScrollPane>

                        <!-- No Results Message -->
                        <Label fx:id="noResultsLabel" styleClass="no-results" text="Aucun cours trouvé" visible="false" accessibleText="Aucun cours trouvé" accessibleHelp="Aucun cours ne correspond à votre recherche" />
                    </children>
                </VBox>
            </children>
        </VBox>
    </children>
</AnchorPane>