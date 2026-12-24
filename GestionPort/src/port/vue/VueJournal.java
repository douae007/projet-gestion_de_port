package port.vue;

import java.util.ArrayList;
import java.util.List;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Font;

import port.Evenement;
import port.Port;
import port.TypeEvenement;

public class VueJournal extends GridPane {
    private static final int LIGNES_MAX = 18;

    private final Port port;
    private final GridPane evenements = new GridPane();
    private final Label filtreChoisi = new Label();
    private TypeEvenement filtre;

    public VueJournal(Port port) {
        this.port = port;

        setVgap(10);
        evenements.setHgap(25);
        evenements.setVgap(5);

        Label titre = new Label("Journal des événements");
        titre.setFont(new Font(20));

        Button tous = new Button("TOUS");
        tous.setOnMouseClicked((evt) -> choisirFiltre(null));

        GridPane boutons = new GridPane();
        boutons.setHgap(10);
        boutons.add(tous, 0, 0);
        int colonne = 1;
        for (TypeEvenement type : TypeEvenement.values()) {
            Button bouton = new Button(type.toString());
            bouton.setOnMouseClicked((evt) -> choisirFiltre(type));
            boutons.add(bouton, colonne, 0);
            colonne++;
        }
        boutons.add(filtreChoisi, colonne, 0);

        add(titre, 0, 0);
        add(boutons, 0, 1);
        add(evenements, 0, 2);

        port.getJournal().abonner(evenement -> rafraichir());
        choisirFiltre(null);
    }

    public void rafraichir() {
        List<Evenement> choisis = new ArrayList<>();
        for (Evenement evenement : port.getJournal().getElements()) {
            if (filtre == null || evenement.getType() == filtre) {
                choisis.add(evenement);
            }
        }

        evenements.getChildren().clear();
        if (choisis.isEmpty()) {
            evenements.add(new Label("Aucun événement"), 0, 0);
            return;
        }
        int debut = Math.max(0, choisis.size() - LIGNES_MAX);
        int ligne = 0;
        for (Evenement evenement : choisis.subList(debut, choisis.size())) {
            evenements.add(new Label(evenement.getHeure() + " h"), 0, ligne);
            evenements.add(new Label(evenement.getType().toString()), 1, ligne);
            evenements.add(new Label(evenement.getMessage()), 2, ligne);
            ligne++;
        }
    }

    private void choisirFiltre(TypeEvenement type) {
        filtre = type;
        filtreChoisi.setText("Filtre : " + (type == null ? "TOUS" : type));
        rafraichir();
    }
}
