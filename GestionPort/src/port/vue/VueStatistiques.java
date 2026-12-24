package port.vue;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Font;

import port.Escale;
import port.Port;
import port.TypeNavire;

public class VueStatistiques extends GridPane {
    private final Port port;
    private final Label attenteMoyenne = new Label();
    private final Label revenusTotal = new Label();
    private final Label escalesTerminees = new Label();
    private final Label naviresEnAttente = new Label();
    private final GridPane tableau = new GridPane();

    public VueStatistiques(Port port) {
        this.port = port;

        setHgap(20);
        setVgap(10);
        tableau.setHgap(40);
        tableau.setVgap(8);

        Label titre = new Label("Statistiques");
        titre.setFont(new Font(20));
        Label titreTypes = new Label("Par type de navire");
        titreTypes.setFont(new Font(20));

        add(titre, 0, 0, 2, 1);
        add(new Label("Attente moyenne"), 0, 1);
        add(attenteMoyenne, 1, 1);
        add(new Label("Revenus totaux"), 0, 2);
        add(revenusTotal, 1, 2);
        add(new Label("Escales terminées"), 0, 3);
        add(escalesTerminees, 1, 3);
        add(new Label("Navires en attente"), 0, 4);
        add(naviresEnAttente, 1, 4);
        add(titreTypes, 0, 5, 2, 1);
        add(tableau, 0, 6, 2, 1);
        rafraichir();
    }

    public void rafraichir() {
        List<Escale> historique = port.getHistorique();
        Map<TypeNavire, Integer> nombres = new EnumMap<>(TypeNavire.class);
        double sommeAttente = 0;
        double total = 0;
        for (Escale escale : historique) {
            sommeAttente += escale.getAttente();
            total += escale.getTarifFinal();
            nombres.merge(escale.getNavire().getType(), 1, Integer::sum);
        }
        double moyenne = historique.isEmpty() ? 0 : sommeAttente / historique.size();

        attenteMoyenne.setText(String.format("%.1f h", moyenne));
        revenusTotal.setText(String.format("%.2f", total));
        escalesTerminees.setText("" + historique.size());
        naviresEnAttente.setText("" + port.getFileAttente().size());

        tableau.getChildren().clear();
        tableau.add(new Label("Type"), 0, 0);
        tableau.add(new Label("Escales"), 1, 0);
        tableau.add(new Label("Revenus"), 2, 0);
        int ligne = 1;
        for (TypeNavire type : TypeNavire.values()) {
            double revenu = port.getRevenusParType().getOrDefault(type, 0.0);
            tableau.add(new Label(type.toString()), 0, ligne);
            tableau.add(new Label("" + nombres.getOrDefault(type, 0)), 1, ligne);
            tableau.add(new Label(String.format("%.2f", revenu)), 2, ligne);
            ligne++;
        }
    }
}
