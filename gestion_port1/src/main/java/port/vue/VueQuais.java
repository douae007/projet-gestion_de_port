package port.vue;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import port.DonneeInvalideException;
import port.Escale;
import port.NiveauRisque;
import port.Port;
import port.Quai;
import port.TypeNavire;
import port.PortException;

// extends VBox : la vue est elle-même un conteneur vertical (héritage)
public class VueQuais extends VBox {
    private final Port port;
    private final FlowPane cartes = new FlowPane(10, 10); // FlowPane : range les cartes en ligne, à la ligne si besoin

    // Champs du formulaire d'ajout d'un quai
    private final TextField champNumero = new TextField();
    private final TextField champLongueur = new TextField();
    private final TextField champProfondeur = new TextField();
    private final TextField champTarif = new TextField();
    private final ComboBox<NiveauRisque> choixRisque = new ComboBox<>();
    private final Map<TypeNavire, CheckBox> casesTypes = new EnumMap<>(TypeNavire.class);

    public VueQuais(Port port) {
        super(10);
        this.port = port;
        setPadding(new Insets(10));

        champNumero.setPromptText("N°");
        champLongueur.setPromptText("Longueur max (m)");
        champProfondeur.setPromptText("Profondeur (m)");
        champTarif.setPromptText("Tarif horaire");
        choixRisque.getItems().addAll(NiveauRisque.values()); // values : toutes les valeurs de l'énumération
        choixRisque.setValue(NiveauRisque.MOYEN);

        HBox ligneChamps = new HBox(8, champNumero, champLongueur, champProfondeur, champTarif, choixRisque);
        HBox ligneTypes = new HBox(8, new Label("Types acceptés :"));
        for (TypeNavire t : TypeNavire.values()) {
            CheckBox c = new CheckBox(t.toString());
            casesTypes.put(t, c);
            ligneTypes.getChildren().add(c); // getChildren : liste des éléments enfants du conteneur
        }
        Button ajouter = new Button("Ajouter un quai");
        ajouter.setOnAction(e -> ajouterQuai()); // setOnAction : action exécutée au clic

        cartes.setPadding(new Insets(5));
        ScrollPane defilement = new ScrollPane(cartes); // ScrollPane : ajoute une barre de défilement
        defilement.setFitToWidth(true);

        getChildren().addAll(new Label("Quais du port"), ligneChamps, ligneTypes, ajouter, defilement);
        rafraichir();
    }

    // rafraichir : reconstruit toutes les cartes à partir de l'état du port
    public void rafraichir() {
        cartes.getChildren().clear();
        for (Quai q : port.getQuais()) {
            cartes.getChildren().add(creerCarte(q));
        }
    }

    // creerCarte : une carte par quai (libre ou occupé)
    private VBox creerCarte(Quai q) {
        VBox carte = new VBox(6);
        carte.setPadding(new Insets(10));
        carte.setPrefWidth(230);

        Label titre = new Label("Quai " + q.getNumero());
        titre.getStyleClass().add("carte-titre"); // getStyleClass : classes CSS de style.css
        Label details = new Label(String.format("max %.0f m, prof. %.1f m%n%s%nRisque max : %s",
                q.getLongueurMax(), q.getProfondeur(), q.getTypesAcceptes(), q.getRisqueMax()));

        Escale e = q.getEscaleActuelle();
        Label occupant = new Label("Libre");
        ProgressBar barre = new ProgressBar(0);
        barre.setMaxWidth(Double.MAX_VALUE);
        String classe = "carte-libre";

        if (e != null) {
            // switch sur l'état de l'escale : choisit la couleur de la carte
            classe = switch (e.getEtat()) {
                case EN_COURS -> "carte-occupe";
                default -> "carte-libre";
            };
            occupant.setText(e.getNavire().getNom() + " (fin à h" + e.getHeureFin() + ")");
            double avancement = e.getDuree() == 0 ? 0
                    : (double) (port.getHeureCourante() - e.getHeureDebut()) / e.getDuree();
            barre.setProgress(Math.min(1.0, Math.max(0.0, avancement))); // Math.min/max : borne entre 0 et 1
        }
        carte.getStyleClass().addAll("carte", classe);

        Button liberer = new Button("Libérer");
        liberer.setDisable(e == null); // setDisable : grise le bouton si le quai est libre
        liberer.setOnAction(ev -> libererQuai(q.getNumero()));

        carte.getChildren().addAll(titre, details, occupant, barre, liberer);
        return carte;
    }

    // libererQuai : appelle le moteur ; une erreur s'affiche dans une boîte d'alerte
    private void libererQuai(int numero) {
        try {
            port.libererQuai(numero);
        } catch (PortException ex) {
            PortApplication.afficherErreur("Libération impossible", ex.getMessage());
        }
        rafraichir();
    }

    // ajouterQuai : lit le formulaire, crée le Quai et l'ajoute au port
    private void ajouterQuai() {
        try {
            int numero = Integer.parseInt(champNumero.getText().trim());   // parseInt : texte -> int
            double longueur = Double.parseDouble(champLongueur.getText().trim()); // parseDouble : texte -> double
            double profondeur = Double.parseDouble(champProfondeur.getText().trim());
            double tarif = Double.parseDouble(champTarif.getText().trim());

            List<TypeNavire> choisis = new ArrayList<>();
            for (Map.Entry<TypeNavire, CheckBox> en : casesTypes.entrySet()) { // entrySet : paires (type, case)
                if (en.getValue().isSelected()) choisis.add(en.getKey());
            }
            if (choisis.isEmpty()) {
                PortApplication.afficherErreur("Quai invalide", "Choisir au moins un type de navire.");
                return;
            }
            TypeNavire premier = choisis.get(0);
            TypeNavire[] autres = choisis.subList(1, choisis.size()).toArray(new TypeNavire[0]); // subList + toArray : le reste en tableau

            port.ajouterQuai(new Quai(numero, longueur, profondeur, tarif, choixRisque.getValue(), premier, autres));
            champNumero.clear();
            champLongueur.clear();
            champProfondeur.clear();
            champTarif.clear();
        } catch (NumberFormatException ex) {
            PortApplication.afficherErreur("Quai invalide", "Les champs numériques doivent contenir des nombres.");
        } catch (DonneeInvalideException ex) {
            PortApplication.afficherErreur("Quai invalide", ex.getMessage());
        }
        rafraichir();
    }
}