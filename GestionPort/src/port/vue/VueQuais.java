package port.vue;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import port.DonneeInvalideException;
import port.Escale;
import port.NiveauRisque;
import port.Port;
import port.PortException;
import port.Quai;
import port.TypeNavire;

public class VueQuais extends GridPane {
    private final Port port;
    private final GridPane quais = new GridPane();
    private final TextField champNumero = new TextField();
    private final TextField champLongueur = new TextField();
    private final TextField champProfondeur = new TextField();
    private final TextField champTarif = new TextField();
    private final Label risqueChoisi = new Label();
    private final Label typesChoisis = new Label();
    private final Label message = new Label();

    private final Set<TypeNavire> types = EnumSet.noneOf(TypeNavire.class);
    private NiveauRisque risque;

    public VueQuais(Port port) {
        this.port = port;

        setVgap(10);
        quais.setHgap(25);
        quais.setVgap(8);

        Label titre = new Label("Quais du port");
        titre.setFont(new Font(20));
        Label titreAjout = new Label("Nouveau quai");
        titreAjout.setFont(new Font(20));

        Button ajouter = new Button("Ajouter le quai");
        ajouter.setOnMouseClicked((evt) -> ajouterQuai());

        GridPane formulaire = new GridPane();
        formulaire.setHgap(10);
        formulaire.setVgap(10);
        formulaire.add(new Label("Numéro"), 0, 0);
        formulaire.add(champNumero, 1, 0);
        formulaire.add(new Label("Longueur max (m)"), 2, 0);
        formulaire.add(champLongueur, 3, 0);
        formulaire.add(new Label("Tarif horaire"), 0, 1);
        formulaire.add(champTarif, 1, 1);
        formulaire.add(new Label("Profondeur (m)"), 2, 1);
        formulaire.add(champProfondeur, 3, 1);

        add(titre, 0, 0);
        add(quais, 0, 1);
        add(titreAjout, 0, 2);
        add(formulaire, 0, 3);
        add(creerBoutonsRisque(), 0, 4);
        add(creerBoutonsTypes(), 0, 5);
        add(ajouter, 0, 6);
        add(message, 0, 7);

        choisirRisque(NiveauRisque.MOYEN);
        afficherTypes();
        rafraichir();
    }

    public void rafraichir() {
        quais.getChildren().clear();
        String[] titres = {"Quai", "Longueur", "Profondeur", "Types acceptés", "Risque max", "État", "Navire", "Fin"};
        for (int colonne = 0; colonne < titres.length; colonne++) {
            quais.add(new Label(titres[colonne]), colonne, 0);
        }
        int ligne = 1;
        for (Quai quai : port.getQuais()) {
            ajouterLigne(quai, ligne);
            ligne++;
        }
    }

    private void ajouterLigne(Quai quai, int ligne) {
        quais.add(new Label("" + quai.getNumero()), 0, ligne);
        quais.add(new Label(quai.getLongueurMax() + " m"), 1, ligne);
        quais.add(new Label(quai.getProfondeur() + " m"), 2, ligne);
        quais.add(new Label(quai.getTypesAcceptes().toString()), 3, ligne);
        quais.add(new Label(quai.getRisqueMax().toString()), 4, ligne);

        Label etat = new Label();
        quais.add(etat, 5, ligne);
        if (quai.estLibre()) {
            etat.setText("Libre");
            etat.setTextFill(Color.GREEN);
        } else {
            etat.setText("Occupé");
            etat.setTextFill(Color.RED);
            Escale escale = quai.getEscaleActuelle();
            Button liberer = new Button("Libérer");
            liberer.setOnMouseClicked((evt) -> libererQuai(quai.getNumero()));
            quais.add(new Label(escale.getNavire().getNom()), 6, ligne);
            quais.add(new Label(escale.getHeureFin() + " h"), 7, ligne);
            quais.add(liberer, 8, ligne);
        }
    }

    private GridPane creerBoutonsRisque() {
        GridPane boutons = new GridPane();
        boutons.setHgap(10);
        boutons.add(new Label("Risque max"), 0, 0);
        int colonne = 1;
        for (NiveauRisque r : NiveauRisque.values()) {
            Button bouton = new Button(r.toString());
            bouton.setOnMouseClicked((evt) -> choisirRisque(r));
            boutons.add(bouton, colonne, 0);
            colonne++;
        }
        boutons.add(risqueChoisi, colonne, 0);
        return boutons;
    }

    private GridPane creerBoutonsTypes() {
        GridPane boutons = new GridPane();
        boutons.setHgap(10);
        boutons.add(new Label("Types acceptés"), 0, 0);
        int colonne = 1;
        for (TypeNavire t : TypeNavire.values()) {
            Button bouton = new Button(t.toString());
            bouton.setOnMouseClicked((evt) -> choisirType(t));
            boutons.add(bouton, colonne, 0);
            colonne++;
        }
        boutons.add(typesChoisis, colonne, 0);
        return boutons;
    }

    private void choisirRisque(NiveauRisque nouveau) {
        risque = nouveau;
        risqueChoisi.setText("Choisi : " + risque);
    }

    private void choisirType(TypeNavire type) {
        if (types.contains(type)) {
            types.remove(type);
        } else {
            types.add(type);
        }
        afficherTypes();
    }

    private void afficherTypes() {
        typesChoisis.setText("Choisis : " + types);
    }

    private void libererQuai(int numero) {
        try {
            port.libererQuai(numero);
            message.setText("");
        } catch (PortException e) {
            afficherErreur(e.getMessage());
        }
        rafraichir();
    }

    private void ajouterQuai() {
        if (types.isEmpty()) {
            afficherErreur("Choisir au moins un type de navire");
            return;
        }
        try {
            int numero = Integer.parseInt(champNumero.getText().trim());
            double longueur = lireDecimal(champLongueur);
            double profondeur = lireDecimal(champProfondeur);
            double tarif = lireDecimal(champTarif);

            List<TypeNavire> choix = new ArrayList<>(types);
            TypeNavire premier = choix.remove(0);
            TypeNavire[] autres = choix.toArray(new TypeNavire[0]);

            port.ajouterQuai(new Quai(numero, longueur, profondeur, tarif, risque, premier, autres));
            viderFormulaire();
            message.setTextFill(Color.GREEN);
            message.setText("Quai " + numero + " ajouté");
        } catch (NumberFormatException e) {
            afficherErreur("Le numéro, la longueur, la profondeur et le tarif doivent être des nombres");
        } catch (DonneeInvalideException e) {
            afficherErreur(e.getMessage());
        }
        rafraichir();
    }

    private double lireDecimal(TextField champ) {
        return Double.parseDouble(champ.getText().trim().replace(',', '.'));
    }

    private void afficherErreur(String texte) {
        message.setTextFill(Color.RED);
        message.setText(texte);
    }

    private void viderFormulaire() {
        champNumero.clear();
        champLongueur.clear();
        champProfondeur.clear();
        champTarif.clear();
        types.clear();
        afficherTypes();
    }
}
