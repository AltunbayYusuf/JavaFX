package com.example.rolitgame.model;

import com.example.rolitgame.View.naamSelecter.SpelersNamenView;
import com.example.rolitgame.View.plaats.PlaatsPresenter;
import com.example.rolitgame.View.plaats.PlaatsView;
import com.example.rolitgame.View.winaarscherm.WinnaarPresenter;
import com.example.rolitgame.View.winaarscherm.WinnaarView;
import com.example.rolitgame.klassen.*;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.util.*;

import static com.example.rolitgame.klassen.Constants.BOARD_SIZE;

/**
 * @author Ali, Yusuf
 */
public class ModelSpel {
    private SpelersNamenView spelersNamenView;
    private SpelBord spelBord;
    private PlaatsView plaatsView;
    private PlaatsPresenter plaatsPresenter;
    private int huidigeSpeler = 1; // Start met speler 1
    private int totaalSpelers;
    private Map<Integer, Kleur> spelersKleuren;
    private Stack<int[]> stapHistory = new Stack<>();
    private int aantalZetten = 0;


    // Constructor zonder parameters, maakt een bord aan

    public ModelSpel() {
        spelBord = new SpelBord(BOARD_SIZE);
    }

    // Constructor met bord en aantal spelers

    public ModelSpel(SpelBord spelBord, int aantalSpelers) {
        this.spelBord = spelBord;
        this.totaalSpelers = aantalSpelers;
        this.spelersKleuren = new HashMap<>();
        bepaalSpelerKleuren();
    }

    // Bepaalt kleuren voor de spelers

    public void bepaalSpelerKleuren() {
        Kleur[] mogelijkeKleuren = {Kleur.ROOD, Kleur.BLAUW, Kleur.GROEN, Kleur.GEEL};
        for (int i = 0; i < totaalSpelers; i++) {
            spelersKleuren.put(i + 1, mogelijkeKleuren[i]);
        }
    }

    // Controleert of de zet geldig is (geen bezette plek en minimaal één bal in de omgeving)

    public boolean isGeldigeZet(int x, int y) {
        if (spelBord.getPlaats(x, y).getKleur() != Kleur.LEEG) {
            System.out.println("Zet niet geldig: vak is bezet.");
            return false;
        }

        int[][] omgevingen = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}, {-1, -1}, {-1, 1}, {1, -1}, {1, 1}};
        for (int[] ints : omgevingen) {
            int nx = x + ints[0];
            int ny = y + ints[1];

            if (nx >= 0 && nx < spelBord.getGrootte() && ny >= 0 && ny < spelBord.getGrootte()) {
                if (spelBord.getPlaats(nx, ny).getKleur() != Kleur.LEEG) {
                    System.out.println("Geldige zet: er ligt een bal in de omgevingen.");
                    return true;
                }
            }
        }
        System.out.println("Zet niet geldig: geen bal in de omgeving.");
        return false;
    }

    // Verandert de kleur op het bord als de zet geldig is

    public void plaatsKleurVeranderen(int x, int y) {
        if (!isGeldigeZet(x, y)) {
            return;
        }

        Kleur kleur = spelersKleuren.get(huidigeSpeler);

        // Sla de zet op in de stack voordat je het bord bijwerkt
        stapHistory.push(new int[]{x, y, kleur.ordinal()});

        // Zet de kleur op het bord
        spelBord.getPlaats(x, y).setKleur(kleur);

        System.out.println("Speler " + huidigeSpeler + " zet een " + kleur + " bal op: " + x + ", " + y);

        checkLijnKleurBal(x, y, kleur);

        if (!spelBord.isAlleZetGebruikt()) {
            huidigeSpeler = (huidigeSpeler % totaalSpelers) + 1;
            System.out.println("Beurt: Speler " + huidigeSpeler);
        }
        checkGameOver();
    }

    // Update de ranking weergave

    public void updateRanking(String ranking) {
        plaatsView.getRankingLabel().setText("Ranking: \n" + ranking);
    }

    // Update het aantal zetten op het scherm

    public void updateAantalZetten(int aantalZetten) {
        plaatsView.getAantalZettenLabel().setText("Aantal Zetten: " + aantalZetten);
    }

    // Update de afbeelding van de huidige speler


    public void updateHuidigeSpelerAfbeelding(String kleur) {
        String imagePath = "button_" + kleur + ".png"; // Zorg dat je de juiste afbeeldingen hebt
        plaatsView.getHuidigeSpelerImageView().setImage(new Image(imagePath));
    }

    // Toon de kleur van de huidige speler




    // Controleer of er een lijn van dezelfde kleur is

    public void checkLijnKleurBal(int x, int y, Kleur kleur) {
        int[][] omgevingen = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}, {-1, -1}, {-1, 1}, {1, -1}, {1, 1}};

        for (int[] richting : omgevingen) {
            List<int[]> eenKleurLijn = new ArrayList<>();
            int nx = x + richting[0];
            int ny = y + richting[1];
            boolean bevatLegePlek = false;

            while (nx >= 0 && nx < BOARD_SIZE && ny >= 0 && ny < BOARD_SIZE) {
                Plaats plaats = spelBord.getPlaats(nx, ny);
                if (plaats.getKleur() == kleur) {
                    if (!bevatLegePlek) {
                        for (int[] ints : eenKleurLijn) {
                            spelBord.getPlaats(ints[0], ints[1]).setKleur(kleur);
                        }
                    }
                    break;
                } else if (plaats.getKleur() == Kleur.LEEG) {
                    bevatLegePlek = true;
                }
                eenKleurLijn.add(new int[]{nx, ny});
                nx += richting[0];
                ny += richting[1];
            }
        }
    }

    // Set de PlaatsView voor de weergave van het bord


    public void setPlaatsView(PlaatsView plaatsView) {
        this.plaatsView = plaatsView;
    }

    // Tel het aantal bolletjes per speler

    public Map<Kleur, Integer> getAantalBolletjesPerSpeler() {
        Map<Kleur, Integer> aantalBolletjes = new HashMap<>();

        // Loop door het bord en tel de bolletjes per kleur
        for (int i = 0; i < spelBord.getGrootte(); i++) {
            for (int j = 0; j < spelBord.getGrootte(); j++) {
                Kleur kleur = spelBord.getPlaats(i, j).getKleur();

                if (kleur != Kleur.LEEG) {  // Veronderstel dat 'LEEG' een speciale kleur is die geen speler is
                    aantalBolletjes.put(kleur, aantalBolletjes.getOrDefault(kleur, 0) + 1);
                }
            }
        }

        return aantalBolletjes;
    }

    // Geef de kleur van de huidige speler

    public String getHuidigeSpelerKleur() {
        Kleur kleur = spelersKleuren.get(huidigeSpeler);
        return kleur.toString();  // Of gebruik een andere manier om de kleur te verkrijgen
    }

    // Controleer of het spel afgelopen is

    public boolean checkGameOver() {
        // Check of alle plekken bezet zijn of het aantal zetten gelijk is aan 60
        if (spelBord.isAlleZetGebruikt()) {
            return true;
        }
        return false;
    }

    // Geef het aantal spelers terug

    public int getAantalSpelers() {
        return totaalSpelers;
    }

    // Controleer of er dubbele namen zijn

    public boolean hasDuplicateNames(List<String> namen) {
        long uniqueCount = namen.stream().distinct().count();
        return uniqueCount < namen.size();  // Als het aantal unieke namen kleiner is dan het totale aantal, zijn er duplicaten
    }

    // Methode om te controleren of er lege tekstvelden zijn

    public boolean hasEmptyFields(List<String> namen) {
        return namen.stream().anyMatch(String::isEmpty);  // Controleer of een van de namen leeg is
    }

    public void showDuplicateNamesAlert() {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Dubbele Namen");
        alert.setHeaderText("Er zijn dubbele namen ingevoerd!");
        alert.setContentText("Zorg ervoor dat elke speler een unieke naam heeft.");
        alert.showAndWait();
    }

    public void showEmptyFieldsAlert() {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Lege Velden");
        alert.setHeaderText("Er zijn lege velden!");
        alert.setContentText("Zorg ervoor dat elk tekstveld is ingevuld.");
        alert.showAndWait();
    }

    public void toonRanking() {
        Map<Kleur, Integer> bolletjesPerKleur = getAantalBolletjesPerSpeler();

        List<Map.Entry<Kleur, Integer>> rankedSpelers = new ArrayList<>(bolletjesPerKleur.entrySet());
        rankedSpelers.sort((entry1, entry2) -> entry2.getValue().compareTo(entry1.getValue()));

        StringBuilder ranking = new StringBuilder();
        for (int i = 0; i < rankedSpelers.size(); i++) {
            Kleur kleur = rankedSpelers.get(i).getKey();
            Integer aantalBolletjesPerSpeler = rankedSpelers.get(i).getValue();
            ranking.append(String.format("%d. %s: %d bolletjes\n", i + 1, kleur, aantalBolletjesPerSpeler));
        }

        updateRanking(ranking.toString());

    }

    public void updateHuidigeSpelerAfbeelding() {
        String huidigeSpelerKleur = getHuidigeSpelerKleur();
        updateHuidigeSpelerAfbeelding(huidigeSpelerKleur);
    }

    public int getAantalZetten() {
        return aantalZetten;
    }

    public void setAantalZetten(int aantalZetten) {
        this.aantalZetten = aantalZetten;
    }

    public void updateAantalZetten() {
        updateAantalZetten(aantalZetten);
    }

    public void toonFoutMelding(String bericht) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Fout");
        alert.setHeaderText(null);
        alert.setContentText(bericht);
        alert.showAndWait();
    }



    public void showWinner() {
        Stage winnerStage = new Stage();
        WinnaarView winnaarView = new WinnaarView();
        WinnaarPresenter winnaarPresenter = new WinnaarPresenter(winnaarView,this);


        winnerStage.setTitle("Game Over - Winner");
        winnerStage.setScene(new Scene(winnaarView, 300, 200));
        winnerStage.show();
    }

    public void toonWinnaar(WinnaarView winnaarView, HighScore highScore) {

        Map<Kleur, Integer> bolletjesPerSpeler = getAantalBolletjesPerSpeler();


        Kleur winnaar = null;
        int maxBolletjes = 0;
        for (Map.Entry<Kleur, Integer> entry : bolletjesPerSpeler.entrySet()) {
            if (entry.getValue() > maxBolletjes) {
                winnaar = entry.getKey();
                maxBolletjes = entry.getValue();
            }
        }

        String winnaarInfo = "Winner: " + winnaar + "\nBolletjes: " + maxBolletjes;

        winnaarView.updateWinnerInfo(winnaarInfo);
        winnaarView.getWinnaarLabel().setText(winnaarInfo);

        String winnaarNaam = winnaar.toString();
        int aantalSpelers = getAantalSpelers();
        highScore.bewaarHighScores(winnaarNaam, maxBolletjes, aantalSpelers);

        winnaarView.showHighScores(aantalSpelers);
    }


    public void undoLaatsteZet() {
        if (!stapHistory.isEmpty()) {
            int[] laatsteZet = stapHistory.pop();
            int x = laatsteZet[0];
            int y = laatsteZet[1];

            // Zet de plaats terug naar leeg
            spelBord.getPlaats(x, y).setKleur(Kleur.LEEG);

            // Verminder het aantal zetten
            aantalZetten--;

            // Zet de speler terug naar de vorige
            huidigeSpeler = (huidigeSpeler - 2 + totaalSpelers) % totaalSpelers + 1;

            System.out.println("Undo uitgevoerd: Zet op " + x + ", " + y + " verwijderd.");
        } else {
            System.out.println("Geen zetten om ongedaan te maken.");
        }
    }


}
