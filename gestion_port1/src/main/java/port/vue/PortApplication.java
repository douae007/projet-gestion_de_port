package port.vue;

import java.io.File;
import java.net.URL;
import java.util.List;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import port.DonneeInvalideException;
import port.MeilleurAjustement;
import port.NiveauRisque;
import port.Port;
import port.PremierQuaiLibre;
import port.Quai;
import port.StrategieAllocation;
import port.TypeNavire;
import port.io.GestionFichiers;
import port.PortException;

// extends Application : classe de base d'une application JavaFX (héritage)
public class PortApplication extends Application {
    private Port port;
    private Stage fenetre;
    private final BorderPane racine = new BorderPane();
    private final Label horloge = new Label();
    private final ComboBox<StrategieAllocation> choixStrategie = new ComboBox<>();
    private VueQuais vueQuais;
    private VueNavires vueNavires;
    private VueJournal vueJournal;
    private VueStatistiques vueStatistiques;
    private boolean rafraichissementPlanifie = false;

    // start : appelée par JavaFX au lancement ; construit la fenêtre
    @Override
    public void start(Stage stage) {
        this.fenetre = stage;
        choixStrategie.getItems().addAll(new PremierQuaiLibre(), new MeilleurAjustement());
        choixStrategie.setOnAction(e -> {
            if (port != null && choixStrategie.getValue() != null) {
                port.setStrategie(choixStrategie.getValue()); // setStrategie : change de stratégie en cours de route
                rafraichirTout();
            }
        });

        racine.setTop(creerBarreOutils());
        installerPort(creerPortExemple());

        Scene scene = new Scene(racine, 1050, 680);
        URL css = getClass().getResource("/style.css"); // getResource : cherche style.css dans les ressources
        if (css != null) scene.getStylesheets().add(css.toExternalForm());
        stage.setTitle("Gestion d'un port");
        stage.setScene(scene);
        stage.show();
    }

    // creerPortExemple : port de départ avec 3 quais
    private Port creerPortExemple() {
        Port p = new Port("Port principal", new PremierQuaiLibre());
        try {
            p.ajouterQuai(new Quai(1, 300, 12, 100, NiveauRisque.ELEVE, TypeNavire.PETROLIER, TypeNavire.CARGO));
            p.ajouterQuai(new Quai(2, 250, 10, 80, NiveauRisque.MOYEN, TypeNavire.CARGO, TypeNavire.PECHE));
            p.ajouterQuai(new Quai(3, 350, 9, 150, NiveauRisque.FAIBLE, TypeNavire.PASSAGER, TypeNavire.PECHE));
        } catch (DonneeInvalideException e) {
            afficherErreur("Quai invalide", e.getMessage());
        }
        return p;
    }

    // installerPort : (re)crée les 4 vues autour d'un Port ; utilisé au démarrage et après un chargement
    private void installerPort(Port nouveau) {
        this.port = nouveau;
        vueQuais = new VueQuais(port);
        vueNavires = new VueNavires(port);
        vueJournal = new VueJournal(port); // s'abonne au journal du nouveau port
        vueStatistiques = new VueStatistiques(port);

        TabPane onglets = new TabPane(
                new Tab("Quais", vueQuais),
                new Tab("Navires", vueNavires),
                new Tab("Journal", vueJournal),
                new Tab("Statistiques", vueStatistiques));
        onglets.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE); // onglets non fermables
        racine.setCenter(onglets);

        // Chaque événement du journal déclenche un rafraîchissement de la fenêtre
        port.getJournal().abonner(evenement -> planifierRafraichissement());

        // Sélectionne dans la liste la stratégie du port (même classe)
        for (StrategieAllocation s : choixStrategie.getItems()) {
            if (s.getClass() == port.getStrategie().getClass()) choixStrategie.setValue(s);
        }
        rafraichirTout();
    }

    // planifierRafraichissement : runLater attend la fin de l'opération en cours (état du port cohérent)
    private void planifierRafraichissement() {
        if (rafraichissementPlanifie) return;
        rafraichissementPlanifie = true;
        Platform.runLater(() -> {
            rafraichissementPlanifie = false;
            rafraichirTout();
        });
    }

    // rafraichirTout : met à jour l'horloge et les 4 onglets
    private void rafraichirTout() {
        horloge.setText("Heure : " + port.getHeureCourante());
        vueQuais.rafraichir();
        vueNavires.rafraichir();
        vueJournal.rafraichir();
        vueStatistiques.rafraichir();
    }

    // creerBarreOutils : boutons fichiers, stratégie et horloge
    private HBox creerBarreOutils() {
        Button sauvegarder = new Button("Sauvegarder");
        sauvegarder.setOnAction(e -> sauvegarder());
        Button charger = new Button("Charger");
        charger.setOnAction(e -> charger());
        Button importer = new Button("Importer CSV");
        importer.setOnAction(e -> importerCsv());
        Button exporter = new Button("Exporter l'historique");
        exporter.setOnAction(e -> exporterHistorique());
        Button avancer = new Button("Avancer d'1 h");
        avancer.setOnAction(e -> {
            port.avancerTemps(1);
            rafraichirTout();
        });

        HBox barre = new HBox(10, sauvegarder, charger, importer, exporter,
                new Label("Stratégie :"), choixStrategie, avancer, horloge);
        barre.setPadding(new Insets(10));
        return barre;
    }

    // choisirFichier : ouvre un FileChooser ; renvoie null si l'utilisateur annule
    private File choisirFichier(String titre, boolean sauvegarde) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(titre);
        return sauvegarde ? chooser.showSaveDialog(fenetre) : chooser.showOpenDialog(fenetre);
    }

    private void sauvegarder() {
        File f = choisirFichier("Sauvegarder le port", true);
        if (f == null) return;
        try {
            GestionFichiers.sauvegarder(port, f);
        } catch (PortException e) {
            afficherErreur("Sauvegarde impossible", e.getMessage());
        }
    }

    private void charger() {
        File f = choisirFichier("Charger un port", false);
        if (f == null) return;
        try {
            installerPort(GestionFichiers.charger(f)); // les vues s'abonnent au nouveau journal
        } catch (PortException e) {
            afficherErreur("Chargement impossible", e.getMessage());
        }
    }

    private void importerCsv() {
        File f = choisirFichier("Importer des navires (CSV)", false);
        if (f == null) return;
        try {
            List<String> erreurs = GestionFichiers.importerCsv(f, port); // lignes fausses : « ligne n : message »
            if (!erreurs.isEmpty()) {
                afficherErreur("Import terminé avec des erreurs", String.join("\n", erreurs));
            }
        } catch (PortException e) {
            afficherErreur("Import impossible", e.getMessage());
        }
        rafraichirTout();
    }

    private void exporterHistorique() {
        File f = choisirFichier("Exporter l'historique", true);
        if (f == null) return;
        try {
            GestionFichiers.exporterHistorique(port, f);
        } catch (PortException e) {
            afficherErreur("Export impossible", e.getMessage());
        }
    }

    // afficherErreur : boîte d'alerte partagée par toutes les vues
    public static void afficherErreur(String titre, String message) {
        Alert alerte = new Alert(Alert.AlertType.ERROR);
        alerte.setTitle(titre);
        alerte.setHeaderText(titre);
        alerte.setContentText(message);
        alerte.showAndWait(); // showAndWait : affiche et attend la fermeture
    }

    public static void main(String[] args) {
        launch(args); // launch : démarre JavaFX et appelle start()
    }
}
