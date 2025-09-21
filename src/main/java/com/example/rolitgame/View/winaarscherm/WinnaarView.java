package com.example.rolitgame.View.winaarscherm;

import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import com.example.rolitgame.klassen.HighScore;

public class WinnaarView extends BorderPane {
    private Label winnaarLabel;
    private Label highScoresLabel;

    public WinnaarView() {
        initiliaseNodes();
        layoutNodes();
    }


    public void initiliaseNodes() {
        winnaarLabel = new Label();
        highScoresLabel = new Label();
    }


        public void layoutNodes() {
            VBox layout = new VBox(10);
            layout.getChildren().addAll(winnaarLabel, highScoresLabel);
            this.setCenter(layout); // Make sure the layout is added to the center of the BorderPane
        }

    public Label getWinnaarLabel() {
        return winnaarLabel;
    }
    public void updateWinnerInfo(String winnaarInfo) {

        winnaarLabel.setText(winnaarInfo);
    }

    // Methode om de high scores weer te geven
    public void showHighScores(int aantalSpelers) {
        HighScore highScore = new HighScore();
        highScore.toonHighScores(aantalSpelers);  // Toon de top 5 scores voor het juiste aantal spelers

        // Voeg de high scores toe aan het label
        highScoresLabel.setText("Top 5 High Scores:");

        // Laad de high scores voor het juiste aantal spelers
        for (String score : highScore.laadHighScores("highscores_" + aantalSpelers + "spelers.txt")) {
            highScoresLabel.setText(highScoresLabel.getText() + "\n" + score);
        }
    }


}
