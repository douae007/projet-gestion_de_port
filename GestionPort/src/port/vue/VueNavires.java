package port.vue;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javafx.geometry.HPos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import port.DonneeInvalideException;
import port.Escale;
import port.Navire;
import port.NavireIncompatibleException;
import port.Port;
import port.TypeNavire;
import port.io.GestionFichiers;

public class VueNavires extends GridPane {
    private static final int LIGNES_MAX = 10;

    private final Port port;
    private final Label typeChoisi = new Label();
    private final Label libelleImo = new Label("Numéro OMI");
    private final Label libelleNom = new Label("Nom");
    private final Label libelleLongueur = new Label("Longueur (m)");
    private final Label libelleTirantEau = new Label("Tirant d'eau (m)");
    private final Label libelleValeur = new Label();
    private final TextField champImo = new TextField();
    private final TextField champNom = new TextField();
    private final TextField champLongueur = new TextField();
    private final TextField champTirantEau = new TextField();
    private final TextField champValeur = new TextField();
    private final Label message = new Label();
    private final GridPane file = new GridPane();

    private final Map<TypeNavire, String> textes = new EnumMap<>(TypeNavire.class);
    private final Map<String, Label> libelles = new HashMap<>();
    private TypeNavire type;

    public VueNavires(Port port) {
        this.port = port;

        textes.put(TypeNavire.CARGO, "Nombre de conteneurs");
        textes.put(TypeNavire.PASSAGER, "Nombre de passagers");
        textes.put(TypeNavire.PECHE, "Capture (tonnes)");
        textes.put(TypeNavire.PETROLIER, "Volume (m³)");

        libelles.put("imo", libelleImo);
        libelles.put("nom", libelleNom);
        libelles.put("longueur", libelleLongueur);
        libelles.put("tirantEau", libelleTirantEau);

        setVgap(10);
        file.setHgap(25);
        file.setVgap(5);

        Label titre = new Label("Nouveau navire");
        titre.setFont(new Font(20));
        Label titreFile = new Label("File d'attente");
        titreFile.setFont(new Font(20));

        Button ajouter = new Button("Ajouter le navire");
        ajouter.setOnMouseClicked((evt) -> ajouter());

        GridPane formulaire = new GridPane();
        formulaire.setHgap(10);
        formulaire.setVgap(10);
        formulaire.add(libelleImo, 0, 0);
        formulaire.add(champImo, 1, 0);
        formulaire.add(libelleLongueur, 2, 0);
        formulaire.add(champLongueur, 3, 0);
        formulaire.add(libelleNom, 0, 1);
        formulaire.add(champNom, 1, 1);
        formulaire.add(libelleTirantEau, 2, 1);
        formulaire.add(champTirantEau, 3, 1);
        formulaire.add(libelleValeur, 0, 2);
        formulaire.add(champValeur, 1, 2);
        formulaire.add(ajouter, 3, 2);
        GridPane.setHalignment(ajouter, HPos.RIGHT);

        add(titre, 0, 0);
        add(creerBoutonsType(), 0, 1);
        add(formulaire, 0, 2);
        add(message, 0, 3);
        add(titreFile, 0, 4);
        add(file, 0, 5);

        choisirType(TypeNavire.CARGO);
        rafraichir();
    }

    public void rafraichir() {
        file.getChildren().clear();
        List<Escale> attente = port.getFileAttente();
        if (attente.isEmpty()) {
            file.add(new Label("Aucun navire en attente"), 0, 0);
            return;
        }
        ajouterLigne(0, "Type", "OMI", "Nom", "Longueur", "Risque", "Priorité", "Arrivée");
        int ligne = 1;
        for (Escale escale : attente) {
            if (ligne > LIGNES_MAX) {
                file.add(new Label("... et " + (attente.size() - LIGNES_MAX) + " autres"), 0, ligne);
                return;
            }
            Navire n = escale.getNavire();
            ajouterLigne(ligne, n.getType().toString(), n.getImo(), n.getNom(), n.getLongueur() + " m",
                    n.getRisque().toString(), "" + n.getPriorite(), escale.getHeureArrivee() + " h");
            ligne++;
        }
    }

    private void ajouterLigne(int ligne, String... valeurs) {
        for (int colonne = 0; colonne < valeurs.length; colonne++) {
            file.add(new Label(valeurs[colonne]), colonne, ligne);
        }
    }

    private GridPane creerBoutonsType() {
        GridPane boutons = new GridPane();
        boutons.setHgap(10);
        int colonne = 0;
        for (TypeNavire t : TypeNavire.values()) {
            Button bouton = new Button(t.toString());
            bouton.setOnMouseClicked((evt) -> choisirType(t));
            boutons.add(bouton, colonne, 0);
            colonne++;
        }
        boutons.add(typeChoisi, colonne, 0);
        return boutons;
    }

    private void choisirType(TypeNavire nouveau) {
        type = nouveau;
        typeChoisi.setText("Type choisi : " + type);
        libelleValeur.setText(textes.get(type));
    }

    private void ajouter() {
        effacerErreurs();
        try {
            Navire navire = GestionFichiers.creerNavire(type, champImo.getText(), champNom.getText(),
                    champLongueur.getText(), champTirantEau.getText(), champValeur.getText());
            port.ajouterNavire(navire);
            rafraichir();
            viderFormulaire();
            message.setTextFill(Color.GREEN);
            message.setText(navire.getNom() + (estEnAttente(navire) ? " attend un quai libre" : " a accosté"));
        } catch (DonneeInvalideException e) {
            libelles.getOrDefault(e.getChamp(), libelleValeur).setTextFill(Color.RED);
            afficherErreur(e.getMessage());
        } catch (NavireIncompatibleException e) {
            afficherErreur("Navire refusé :\n" + String.join("\n", e.getRaisons()));
        }
    }

    private boolean estEnAttente(Navire navire) {
        for (Escale escale : port.getFileAttente()) {
            if (escale.getNavire().equals(navire)) {
                return true;
            }
        }
        return false;
    }

    private void afficherErreur(String texte) {
        message.setTextFill(Color.RED);
        message.setText(texte);
    }

    private void effacerErreurs() {
        for (Label libelle : libelles.values()) {
            libelle.setTextFill(Color.BLACK);
        }
        libelleValeur.setTextFill(Color.BLACK);
        message.setText("");
    }

    private void viderFormulaire() {
        champImo.clear();
        champNom.clear();
        champLongueur.clear();
        champTirantEau.clear();
        champValeur.clear();
    }
}
