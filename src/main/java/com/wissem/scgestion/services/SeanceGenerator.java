package com.wissem.scgestion.services;

import com.wissem.scgestion.model.Cour;
import com.wissem.scgestion.model.Seance;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.*;
//API IA
public class SeanceGenerator {
//Configuration de cle d'accee
    private static final String API_KEY = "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";
   //url OPENAI
    private static final String API_URL = "https://api.openai.com/v1/chat/completions";

    // Méthode pour générer une séance à partir d'un cours
    public static Seance generateSeance(Cour cour, Date date, String professeur) {
        try {
            // Créer le prompt comme message
            String prompt = "Générer une séance pour le cours " + cour.getNom() +
                    " qui dure " + cour.getDuree() +
                    ". La séance doit inclure une date et un professeur.";

            // Créer la requête JSON pour ChatCompletion
            String jsonPayload = "{"
                    + "\"model\": \"gpt-3.5-turbo\","
                    + "\"messages\": ["
                    + "  {\"role\": \"system\", \"content\": \"Vous êtes un assistant pédagogique.\"},"
                    + "  {\"role\": \"user\", \"content\": \"" + prompt + "\"}"
                    + "],"
                    + "\"max_tokens\": 100"
                    + "}";

            // Connexion à l'API OpenAI
            URL url = new URL(API_URL);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Authorization", "Bearer " + API_KEY);
            connection.setDoOutput(true);

            // Envoyer la requête
            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = jsonPayload.getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            // Lire la réponse
            try (BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream(), "utf-8"))) {
                StringBuilder response = new StringBuilder();
                String responseLine;
                while ((responseLine = br.readLine()) != null) {
                    response.append(responseLine.trim());
                }

                // Analyser la réponse pour extraire la date et le professeur
                String responseString = response.toString();
                String seanceDescription = extractSeanceDescription(responseString);

                // Vous pouvez définir la date dans un format correct ici.
                SimpleDateFormat formatter = new SimpleDateFormat("dd-MMM-yyyy", Locale.ENGLISH);

                // Retourner une nouvelle séance générée
                return new Seance(1, cour.getId(), date, professeur);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static String extractSeanceDescription(String responseString) {

        return responseString;
    }

    public static List<Seance> generateSeancesForCours(Cour cour, int nombreSeances, Date startDate, String professeur) {
        List<Seance> seancesList = new ArrayList<>();

        for (int i = 0; i < nombreSeances; i++) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(startDate);
            calendar.add(Calendar.DAY_OF_MONTH, i*2);  // + 5 jours

            Date newDate = calendar.getTime();
            Seance seance = generateSeance(cour, newDate, professeur);
            if (seance != null) {
                seancesList.add(seance);
            }


        }

        return seancesList;
    }
//hathi benesba ll IA mregle
}
