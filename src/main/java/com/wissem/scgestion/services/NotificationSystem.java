package com.wissem.scgestion.services;

import java.awt.TrayIcon.MessageType;
import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.awt.Toolkit;
import java.awt.Image;
import java.awt.AWTException;

public class NotificationSystem {

    public static void showNotification(String title, String message, NotificationType type) {
        try {
            if (!SystemTray.isSupported()) {
                System.out.println("Les notifications système ne sont pas supportées");
                return;
            }

            SystemTray tray = SystemTray.getSystemTray();

            Image image = Toolkit.getDefaultToolkit().createImage(
                    NotificationSystem.class.getResource("/com/wissem/scgestion/imagesW/logo.jpeg"));

            if (image == null) {
                image = Toolkit.getDefaultToolkit().createImage(
                        NotificationSystem.class.getResource("/com/wissem/scgestion/imagesW/course_default.jpg"));
            }

            if (image == null) {
                image = Toolkit.getDefaultToolkit().createImage(new byte[0]);
                System.out.println("Aucune image trouvée pour la notification");
            }

            TrayIcon trayIcon = new TrayIcon(image, "SCGestion");
            trayIcon.setImageAutoSize(true);

            MessageType messageType;
            switch (type) {
                case WARNING:
                    messageType = MessageType.WARNING;
                    break;
                case ERROR:
                    messageType = MessageType.ERROR;
                    break;
                case SUCCESS:
                case INFO:
                default:
                    messageType = MessageType.INFO;
                    break;
            }

            try {
                tray.add(trayIcon);
            } catch (AWTException e) {
                // L'icône existe peut-être déjà
            }

            trayIcon.displayMessage(title, message, messageType);

        } catch (Exception e) {
            System.err.println("Erreur lors de l'affichage de la notification système: " + e.getMessage());
        }
    }

    public enum NotificationType {
        SUCCESS, ERROR, INFO, WARNING
    }

    public static void showSuccess(String message) {
        showNotification("Succès", message, NotificationType.SUCCESS);
    }

    public static void showError(String message) {
        showNotification("Erreur", message, NotificationType.ERROR);
    }

    public static void showInfo(String message) {
        showNotification("Information", message, NotificationType.INFO);
    }

    public static void showWarning(String message) {
        showNotification("Attention", message, NotificationType.WARNING);
    }
}