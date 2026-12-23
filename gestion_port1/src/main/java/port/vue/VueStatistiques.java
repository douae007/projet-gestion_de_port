package port.vue;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import javafx.geometry.Insets;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import port.Escale;
import port.Port;
import port.TypeNavire;

// extends VBox : héritage d'un conteneur JavaFX
public class VueStatistiques extends VBox {
    private final Port port;
    private final Label attenteMoyenne = new Label();
    private final Label revenusTotal = new Label();
    private final Label nbTermines = new Label();
    private final Label nbEnFile = new Label();
    private final BarChart<String, Number> histogramme = new BarChart<>(new CategoryAxis(), new NumberAxis());
    private final PieChart camembert = new PieChart();

    public VueStatistiques(Port port) {
        super(10);
        this.port = port;
        setPadding(new Insets(10));

        histogramme.setTitle("Revenus par type de navire");
        histogramme.setAnimated(false); // animation coupée : évite les bugs d'affichage au rafraîchissement
        camembert.setTitle("Escales terminées par type");

        HBox indicateurs = new HBox(25, attenteMoyenne, revenusTotal, nbTermines, nbEnFile);
        HBox graphiques = new HBox(10, histogramme, camembert);
        getChildren().addAll(new Label("Statistiques"), indicateurs, graphiques);
        rafraichir();
    }

    // rafraichir : recalcule les indicateurs et redessine les graphiques
    public void rafraichir() {
        List<Escale> historique = port.getHistorique();

        double sommeAttente = 0;
        for (Escale e : historique) sommeAttente += e.getAttente();
        double moyenne = historique.isEmpty() ? 0 : sommeAttente / historique.size();

        double total = 0;
        for (double v : port.getRevenusParType().values()) total += v; // values : tous les revenus

        attenteMoyenne.setText(String.format("Attente moyenne : %.1f h", moyenne));
        revenusTotal.setText(String.format("Revenus totaux : %.0f", total));
        nbTermines.setText("Escales terminées : " + historique.size());
        nbEnFile.setText("Navires en attente : " + port.getFileAttente().size());

        // Histogramme : une barre par type de navire ayant rapporté de l'argent
        XYChart.Series<String, Number> serie = new XYChart.Series<>(); // Series : un jeu de données du graphique
        serie.setName("Revenus");
        for (Map.Entry<TypeNavire, Double> en : port.getRevenusParType().entrySet()) {
            serie.getData().add(new XYChart.Data<>(en.getKey().toString(), en.getValue()));
        }
        histogramme.getData().clear();
        histogramme.getData().add(serie);

        // Camembert : nombre d'escales terminées par type
        EnumMap<TypeNavire, Integer> compte = new EnumMap<>(TypeNavire.class);
        for (Escale e : historique) {
            compte.merge(e.getNavire().getType(), 1, Integer::sum); // merge : +1 pour ce type
        }
        camembert.getData().clear();
        for (Map.Entry<TypeNavire, Integer> en : compte.entrySet()) {
            camembert.getData().add(new PieChart.Data(en.getKey().toString(), en.getValue()));
        }
    }
}
