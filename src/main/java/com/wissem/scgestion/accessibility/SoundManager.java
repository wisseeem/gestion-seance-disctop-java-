package com.wissem.scgestion.accessibility;

import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Gestionnaire de sons pour le retour audio du TalkBack
 * Utilise l'API audio standard de Java (javax.sound.sampled)
 */
public class SoundManager {
    // Cache des clips audio
    private final Map<String, Clip> clipCache = new HashMap<>();

    // Chemins des fichiers sons
    private static final String ACTIVATION_SOUND = "/com/wissem/scgestion/sounds/activation.wav";
    private static final String DEACTIVATION_SOUND = "/com/wissem/scgestion/sounds/deactivation.wav";
    private static final String NAVIGATION_SOUND = "/com/wissem/scgestion/sounds/navigation.wav";
    private static final String SELECTION_SOUND = "/com/wissem/scgestion/sounds/selection.wav";
    private static final String ERROR_SOUND = "/com/wissem/scgestion/sounds/error.wav";

    // Volume des sons (0.0 à 1.0)
    private float volume = 0.5f;

    /**
     * Constructeur par défaut
     */
    public SoundManager() {
        // Précharger les sons
        try {
            preloadSounds();
        } catch (Exception e) {
            System.err.println("Erreur lors du préchargement des sons : " + e.getMessage());
        }
    }

    /**
     * Précharge les sons pour une meilleure performance
     */
    private void preloadSounds() {
        try {
            // Préchargement silencieux des sons (si les fichiers existent)
            preloadSound(ACTIVATION_SOUND);
            preloadSound(DEACTIVATION_SOUND);
            preloadSound(NAVIGATION_SOUND);
            preloadSound(SELECTION_SOUND);
            preloadSound(ERROR_SOUND);
        } catch (Exception e) {
            System.err.println("Erreur lors du préchargement des sons : " + e.getMessage());
        }
    }

    /**
     * Précharge un son sans le jouer
     * @param soundPath Chemin du fichier son
     */
    private void preloadSound(String soundPath) {
        try {
            // Obtenir le flux d'entrée pour le fichier audio
            InputStream inputStream = getClass().getResourceAsStream(soundPath);
            if (inputStream == null) {
                System.out.println("Son introuvable (sera simulé) : " + soundPath);
                return;
            }

            // Utiliser un BufferedInputStream pour de meilleures performances
            BufferedInputStream bufferedStream = new BufferedInputStream(inputStream);

            // Obtenir un flux audio à partir du flux d'entrée
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(bufferedStream);

            // Créer un clip audio
            Clip clip = AudioSystem.getClip();
            clip.open(audioStream);

            // Définir le volume
            setClipVolume(clip, volume);

            // Mettre en cache
            clipCache.put(soundPath, clip);

            // Fermer les flux
            audioStream.close();

        } catch (Exception e) {
            System.err.println("Erreur lors du préchargement du son " + soundPath + " : " + e.getMessage());
        }
    }

    /**
     * Définit le volume d'un clip
     * @param clip Le clip audio
     * @param volume Volume entre 0.0f et 1.0f
     */
    private void setClipVolume(Clip clip, float volume) {
        try {
            FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            // Convertir la plage linéaire 0.0 - 1.0 en décibels
            float dB = (float) (Math.log(volume) / Math.log(10.0) * 20.0);
            gainControl.setValue(dB);
        } catch (Exception e) {
            System.err.println("Erreur lors de la définition du volume : " + e.getMessage());
        }
    }

    /**
     * Joue un son à partir de son chemin
     * @param soundPath Chemin du fichier son
     */
    private void playSound(String soundPath) {
        try {
            // Vérifier si le son est dans le cache
            final Clip clip = clipCache.get(soundPath);

            if (clip != null) {
                // Arrêter et remettre à zéro avant de jouer
                clip.stop();
                clip.setFramePosition(0);

                // Jouer le son
                clip.start();
            } else {
                // Essayer de charger le son à la volée
                InputStream inputStream = getClass().getResourceAsStream(soundPath);
                if (inputStream != null) {
                    BufferedInputStream bufferedStream = new BufferedInputStream(inputStream);
                    AudioInputStream audioStream = AudioSystem.getAudioInputStream(bufferedStream);

                    final Clip newClip = AudioSystem.getClip();
                    newClip.open(audioStream);

                    setClipVolume(newClip, volume);
                    newClip.start();

                    // Ajouter un écouteur pour fermer le clip après la lecture
                    newClip.addLineListener(event -> {
                        if (event.getType() == LineEvent.Type.STOP) {
                            newClip.close();
                        }
                    });

                    // Fermer le flux audio
                    audioStream.close();
                } else {
                    // Simulation avec message console si le son n'existe pas
                    System.out.println("SOUND: " + soundPath.substring(soundPath.lastIndexOf('/') + 1));
                }
            }
        } catch (Exception e) {
            // Fallback en cas d'erreur : simuler le son avec un message console
            System.out.println("SOUND: " + soundPath + " (simulé)");
            System.err.println("Erreur lors de la lecture du son : " + e.getMessage());
        }
    }

    /**
     * Définit le volume des sons (0.0 à 1.0)
     * @param volume Volume entre 0.0 (muet) et 1.0 (maximum)
     */
    public void setVolume(float volume) {
        if (volume < 0.0f) volume = 0.0f;
        if (volume > 1.0f) volume = 1.0f;

        this.volume = volume;

        // Mettre à jour le volume de tous les clips en cache
        for (Clip clip : clipCache.values()) {
            setClipVolume(clip, volume);
        }
    }

    /**
     * Libère les ressources lors de la fermeture de l'application
     */
    public void cleanup() {
        for (Clip clip : clipCache.values()) {
            clip.close();
        }
        clipCache.clear();
    }

    /**
     * Joue le son d'activation du TalkBack
     */
    public void playActivationSound() {
        playSound(ACTIVATION_SOUND);
    }


    public void playDeactivationSound() {
        playSound(DEACTIVATION_SOUND);
    }

    public void playNavigationSound() {
        playSound(NAVIGATION_SOUND);
    }


    public void playSelectionSound() {
        playSound(SELECTION_SOUND);
    }


    public void playErrorSound() {
        playSound(ERROR_SOUND);
    }
}