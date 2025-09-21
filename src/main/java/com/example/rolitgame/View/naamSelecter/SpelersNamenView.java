package com.example.rolitgame.View.naamSelecter;

import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.util.ArrayList;
import java.util.List;

public class SpelersNamenView extends VBox {
    private List<TextField> naamVelden;
    private Button startSpelButton;
    private Button returnBtn;
    private Text titleLabel;
    private MenuBar menuBar;
    private MenuItem Naam;

    public SpelersNamenView(int aantalSpelers) {
        initialiseNodes(aantalSpelers);
        layoutNodes();
    }

    private void initialiseNodes(int aantalSpelers) {
        naamVelden = new ArrayList<>();
        startSpelButton = new Button("Start Spel");
        returnBtn = new Button("Return");
        titleLabel = new Text("Voer de namen van de spelers in:");
        titleLabel.getStyleClass().add("title-label");
        titleLabel.getStyleClass().add("text");// Add this line
        menuBar = new MenuBar();
        Menu menu = new Menu("namen");
        Naam = new MenuItem("naam");
        menu.getItems().add(Naam);
        menuBar.getMenus().add(menu);



        for (int i = 0; i < aantalSpelers; i++) {
            TextField naamVeld = new TextField();
            naamVeld.setPromptText("Naam speler " + (i + 1));
            naamVelden.add(naamVeld);
        }
    }

    private void layoutNodes() {
        setAlignment(Pos.CENTER);
        setSpacing(10);
        getChildren().add(titleLabel);
        getChildren().addAll(naamVelden);
        getChildren().add(startSpelButton);
        getChildren().add(returnBtn);
        getChildren().add(menuBar);
    }

    public List<String> getSpelersNamen() {
        List<String> namen = new ArrayList<>();
        for (TextField naamVeld : naamVelden) {
            String naam = naamVeld.getText();
            if (!naam.isEmpty()) {
                namen.add(naam);
            }
        }
        return namen;
    }

    public MenuItem getNaam() {
        return Naam;
    }

    public List<TextField> getNaamVelden() {
        return naamVelden;
    }

    public Button getStartSpelButton() {
        return startSpelButton;
    }

    public Button getReturnBtn() {
        return returnBtn;
    }
}
