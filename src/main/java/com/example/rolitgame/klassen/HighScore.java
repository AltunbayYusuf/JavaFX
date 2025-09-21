package com.example.rolitgame.klassen;

import java.io.*;
import java.util.*;

public class HighScore {

    public HighScore() {
    }

    public void bewaarHighScores(String naam, int score, int aantalSpelers) {
        String bestandsNaam = "highscores_" + aantalSpelers + "speler.txt";
        List<String> highScores = laadHighScores(bestandsNaam);

        String dataScore = naam + ";" + score;
        highScores.add(dataScore);

        Collections.sort(highScores, (a, b) -> {
            int scoreA = Integer.parseInt(a.split(";")[1]);
            int scoreB = Integer.parseInt(b.split(";")[1]);
            return Integer.compare(scoreB, scoreA);
        });

        if (highScores.size() > 5) {
            highScores = highScores.subList(0, 5);
        }

        try (BufferedWriter schrijf = new BufferedWriter(new FileWriter(bestandsNaam))) {
            for (String lijn : highScores) {
                schrijf.write(lijn);
                schrijf.newLine();
            }
        } catch (IOException e) {
            System.out.println("Probleem met opslaan van de highscores: " + e.getMessage());
        }
    }

    public List<String> laadHighScores(String bestandsNaam) {
        List<String> highScores = new ArrayList<>();
        File bestand = new File(bestandsNaam);

        if (!bestand.exists()) {
            return highScores;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(bestandsNaam))) {
            String line;
            while ((line = reader.readLine()) != null) {
                highScores.add(line);
            }
        } catch (IOException e) {
            System.out.println("Probleem met laden van highscores: " + e.getMessage());
        }

        return highScores;
    }

    public void toonHighScores(int aantalSpelers) {
        String bestandsNaam = "highscores_" + aantalSpelers + "speler.txt";
        List<String> highScores = laadHighScores(bestandsNaam);

        System.out.println("Top 5 High Scores for " + aantalSpelers + " players:");
        for (String score : highScores) {
            String[] scoreParts = score.split(";");
            String naam = scoreParts[0];
            String scoreValue = scoreParts[1];
            System.out.println("Player: " + naam + " - Score: " + scoreValue);
        }
    }
}
