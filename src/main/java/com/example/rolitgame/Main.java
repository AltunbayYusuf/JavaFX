package com.example.rolitgame;

import com.example.rolitgame.View.startScherm.StartSchermPresenter;
import com.example.rolitgame.View.startScherm.StartSchermView;
import javafx.application.Application;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressBar;
import javafx.stage.Stage;
import javafx.scene.Scene;

public class Main extends Application {

    public static void main(String[] args) {
        launch(args); // Start de applicatie
    }

    @Override
    public void start(Stage primaryStage) {
        StartSchermView startSchermUI = new StartSchermView();
        StartSchermPresenter startSchermPresenter = new StartSchermPresenter(startSchermUI);

        Scene sceneStart = new Scene(startSchermUI, 800, 600);
        sceneStart.getStylesheets().add("index.css"); // Voeg de stylesheet toe


        primaryStage.setScene(sceneStart);
        primaryStage.setTitle("Rolit Startscherm"); // Zet de titel van het venster
        primaryStage.setMaximized(true); // Maximaliseer het venster
        primaryStage.show();
    }
}
