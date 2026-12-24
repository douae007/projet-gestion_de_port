package port.vue;

import java.io.File;
import java.io.IOException;
import java.util.List;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import port.DonneeInvalideException;
import port.MeilleurAjustement;
import port.NiveauRisque;
import port.Port;
import port.PortException;
import port.PremierQuaiLibre;
import port.Quai;
import port.TypeNavire;
import port.io.GestionFichiers;
import port.io.JournalFichier;

public class PortApplication extends Application {
    private final GridPane grille = new GridPane();
    private final Label horloge = new Label();
    private final Label strategie = new Label();
    private final Label message = new Label();
    private final TextField champSauvegarde = new TextField("fichiers/port.sauvegarde");
    private final TextField champNavires = new TextField("fichiers/navires.csv");
    private final TextField champHistorique = new TextField("fichiers/historique.csv");

    private Port port;
    private JournalFichier journalFichier;
    private VueQuais vueQuais;
    private VueNavires vueNavires;
    private VueJournal vueJournal;
    private VueStatistiques vueStatistiques;
    private GridPane vueFichiers;
    private GridPane vueAffichee;

    @Override
    public void start(Stage stage) {
        grille.setHgap(10);
        grille.setVgap(10);
        grille.setPadding(new Insets(25));

        try {
            journalFichier = new JournalFichier(new File("fichiers/journal.txt"));
        } catch (PortException e) {
            afficherErreur(e.getMessage());
        }

        message.setWrapText(true);
        message.setMaxWidth(950);
        grille.add(creerMenu(), 0, 0);
        grille.add(message, 0, 2);
        vueFichiers = creerVueFichiers();
        installerPort(creerPortExemple());

        Scene scene = new Scene(grille, 1000, 650);
        stage.setTitle("Gestion d'un port");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() throws IOException {
        if (journalFichier != null) {
            journalFichier.close();
        }
    }

    private GridPane creerMenu() {
        Label titre = new Label("Gestion d'un port");
        titre.setFont(new Font(25));

        Button boutonQuais = new Button("Quais");
        boutonQuais.setOnMouseClicked((evt) -> afficher(vueQuais));
        Button boutonNavires = new Button("Navires");
        boutonNavires.setOnMouseClicked((evt) -> afficher(vueNavires));
        Button boutonJournal = new Button("Journal");
        boutonJournal.setOnMouseClicked((evt) -> afficher(vueJournal));
        Button boutonStatistiques = new Button("Statistiques");
        boutonStatistiques.setOnMouseClicked((evt) -> afficher(vueStatistiques));
        Button boutonFichiers = new Button("Fichiers");
        boutonFichiers.setOnMouseClicked((evt) -> afficher(vueFichiers));
        Button boutonAvancer = new Button("Avancer d'1 h");
        boutonAvancer.setOnMouseClicked((evt) -> avancer());
        Button boutonStrategie = new Button("Changer de stratégie");
        boutonStrategie.setOnMouseClicked((evt) -> changerStrategie());

        GridPane menu = new GridPane();
        menu.setHgap(10);
        menu.setVgap(10);
        menu.add(titre, 0, 0, 5, 1);
        menu.add(boutonQuais, 0, 1);
        menu.add(boutonNavires, 1, 1);
        menu.add(boutonJournal, 2, 1);
        menu.add(boutonStatistiques, 3, 1);
        menu.add(boutonFichiers, 4, 1);
        menu.add(boutonAvancer, 5, 1);
        menu.add(boutonStrategie, 6, 1);
        menu.add(horloge, 0, 2, 2, 1);
        menu.add(strategie, 2, 2, 5, 1);
        return menu;
    }

    private GridPane creerVueFichiers() {
        Label titre = new Label("Fichiers");
        titre.setFont(new Font(20));
        champNavires.setPrefColumnCount(25);

        Button sauvegarder = new Button("Sauvegarder");
        sauvegarder.setOnMouseClicked((evt) -> sauvegarder());
        Button charger = new Button("Charger");
        charger.setOnMouseClicked((evt) -> charger());
        Button importer = new Button("Importer");
        importer.setOnMouseClicked((evt) -> importer());
        Button exporter = new Button("Exporter");
        exporter.setOnMouseClicked((evt) -> exporter());

        GridPane vue = new GridPane();
        vue.setHgap(10);
        vue.setVgap(10);
        vue.add(titre, 0, 0, 4, 1);
        vue.add(new Label("Sauvegarde du port"), 0, 1);
        vue.add(champSauvegarde, 1, 1);
        vue.add(sauvegarder, 2, 1);
        vue.add(charger, 3, 1);
        vue.add(new Label("Navires à importer (CSV)"), 0, 2);
        vue.add(champNavires, 1, 2);
        vue.add(importer, 2, 2);
        vue.add(new Label("Historique à exporter (CSV)"), 0, 3);
        vue.add(champHistorique, 1, 3);
        vue.add(exporter, 2, 3);
        return vue;
    }

    private Port creerPortExemple() {
        Port exemple = new Port("Port principal", new PremierQuaiLibre());
        try {
            exemple.ajouterQuai(new Quai(1, 300, 12, 100, NiveauRisque.ELEVE, TypeNavire.PETROLIER, TypeNavire.CARGO));
            exemple.ajouterQuai(new Quai(2, 250, 10, 80, NiveauRisque.MOYEN, TypeNavire.CARGO, TypeNavire.PECHE));
            exemple.ajouterQuai(new Quai(3, 350, 9, 150, NiveauRisque.FAIBLE, TypeNavire.PASSAGER, TypeNavire.PECHE));
        } catch (DonneeInvalideException e) {
            afficherErreur(e.getMessage());
        }
        return exemple;
    }

    private void installerPort(Port nouveau) {
        port = nouveau;
        if (journalFichier != null) {
            port.getJournal().abonner(journalFichier);
        }
        vueQuais = new VueQuais(port);
        vueNavires = new VueNavires(port);
        vueJournal = new VueJournal(port);
        vueStatistiques = new VueStatistiques(port);
        afficher(vueQuais);
    }

    private void afficher(GridPane vue) {
        grille.getChildren().remove(vueAffichee);
        grille.add(vue, 0, 1);
        vueAffichee = vue;
        message.setText("");
        rafraichirTout();
    }

    private void rafraichirTout() {
        horloge.setText("Heure : " + port.getHeureCourante());
        strategie.setText("Stratégie : " + port.getStrategie());
        vueQuais.rafraichir();
        vueNavires.rafraichir();
        vueJournal.rafraichir();
        vueStatistiques.rafraichir();
    }

    private void avancer() {
        port.avancerTemps(1);
        message.setText("");
        rafraichirTout();
    }

    private void changerStrategie() {
        if (port.getStrategie() instanceof PremierQuaiLibre) {
            port.setStrategie(new MeilleurAjustement());
        } else {
            port.setStrategie(new PremierQuaiLibre());
        }
        rafraichirTout();
    }

    private void sauvegarder() {
        try {
            GestionFichiers.sauvegarder(port, new File(champSauvegarde.getText()));
            afficherSucces("Port sauvegardé dans " + champSauvegarde.getText());
        } catch (PortException e) {
            afficherErreur(e.getMessage());
        }
    }

    private void charger() {
        try {
            installerPort(GestionFichiers.charger(new File(champSauvegarde.getText())));
            afficherSucces("Port chargé depuis " + champSauvegarde.getText());
        } catch (PortException e) {
            afficherErreur(e.getMessage());
        }
    }

    private void importer() {
        int avant = port.getNavires().size();
        try {
            List<String> erreurs = GestionFichiers.importerCsv(new File(champNavires.getText()), port);
            int ajoutes = port.getNavires().size() - avant;
            if (erreurs.isEmpty()) {
                afficherSucces(ajoutes + " navires importés");
            } else {
                afficherErreur(ajoutes + " navires importés, " + erreurs.size() + " lignes fausses :\n"
                        + String.join("\n", erreurs));
            }
        } catch (PortException e) {
            afficherErreur(e.getMessage());
        }
        rafraichirTout();
    }

    private void exporter() {
        try {
            GestionFichiers.exporterHistorique(port, new File(champHistorique.getText()));
            afficherSucces("Historique exporté dans " + champHistorique.getText());
        } catch (PortException e) {
            afficherErreur(e.getMessage());
        }
    }

    private void afficherSucces(String texte) {
        message.setTextFill(Color.GREEN);
        message.setText(texte);
    }

    private void afficherErreur(String texte) {
        message.setTextFill(Color.RED);
        message.setText(texte);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
