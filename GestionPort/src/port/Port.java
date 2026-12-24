package port;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;

public class Port implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String nom;
    private final Registre<String, Navire> navires = new Registre<>("imo");
    private final Registre<Integer, Quai> quais = new Registre<>("numero");
    private final Queue<Escale> fileAttente = new PriorityQueue<>(new ComparateurPriorite());
    private final Map<Integer, Escale> escalesEnCours = new HashMap<>();
    private final List<Escale> historique = new ArrayList<>();
    private final EnumMap<TypeNavire, Double> revenusParType = new EnumMap<>(TypeNavire.class);
    private StrategieAllocation strategie;
    private int heureCourante;
    private transient Journal<Evenement> journal = new Journal<>();

    public Port(String nom, StrategieAllocation strategie) {
        this.nom = nom;
        this.strategie = strategie;
    }

    private void noter(TypeEvenement type, String message) {
        journal.publier(new Evenement(type, heureCourante, message));
    }

    public void ajouterQuai(Quai quai) throws DonneeInvalideException {
        quais.ajouter(quai);
        attribuerQuais();
    }

    public void ajouterNavire(Navire navire) throws DonneeInvalideException, NavireIncompatibleException {
        verifierCompatibilite(navire);
        navires.ajouter(navire);
        Escale escale = new Escale(navire, heureCourante);
        fileAttente.add(escale);
        noter(TypeEvenement.ARRIVEE, navire.getNom() + " arrive au port");
        attribuerQuais();
    }

    private void verifierCompatibilite(Navire navire) throws NavireIncompatibleException {
        List<String> raisons = new ArrayList<>();
        for (Quai quai : quais.liste()) {
            if (quai.estCompatible(navire)) {
                return;
            }
            raisons.add("quai " + quai.getNumero() + " : " + String.join(", ", quai.raisonsIncompatibilite(navire)));
        }
        if (!raisons.isEmpty()) {
            noter(TypeEvenement.REFUS, navire.getNom() + " refusé, aucun quai compatible");
            throw new NavireIncompatibleException(raisons);
        }
    }

    public void attribuerQuais() {
        List<Escale> reportees = new ArrayList<>();
        Escale escale;
        while ((escale = fileAttente.poll()) != null) {
            try {
                Quai quai = strategie.choisirQuai(escale.getNavire(), quais.liste());
                escale.demarrer(quai, heureCourante);
                escalesEnCours.put(quai.getNumero(), escale);
                noter(TypeEvenement.ACCOSTAGE, escale.getNavire().getNom() + " accoste au quai " + quai.getNumero());
            } catch (QuaiIndisponibleException e) {
                reportees.add(escale);
            } catch (NavireIncompatibleException e) {
                reportees.add(escale);
                noter(TypeEvenement.REFUS, escale.getNavire().getNom() + " refusé : " + e.getRaisons());
            } catch (PortException e) {
                reportees.add(escale);
                noter(TypeEvenement.ERREUR, e.getMessage());
            }
        }
        fileAttente.addAll(reportees);
    }

    public void libererQuai(int numero) throws PortException {
        Quai quai = quais.chercher(numero)
                .orElseThrow(() -> new PortException("Quai inconnu : " + numero));
        Escale escale = escalesEnCours.remove(numero);
        if (escale == null) {
            throw new PortException("Le quai " + numero + " est déjà libre");
        }
        quai.liberer();
        escale.terminer(heureCourante);
        historique.add(escale);
        revenusParType.merge(escale.getNavire().getType(), escale.getTarifFinal(), Double::sum);
        noter(TypeEvenement.DEPART, escale.getNavire().getNom() + " quitte le quai " + numero);
        attribuerQuais();
    }

    public void avancerTemps(int heures) {
        for (int i = 0; i < heures; i++) {
            heureCourante++;
            libererEscalesTerminees();
        }
    }

    private void libererEscalesTerminees() {
        List<Integer> aLiberer = new ArrayList<>();
        for (Escale e : escalesEnCours.values()) {
            if (e.getHeureFin() <= heureCourante) {
                aLiberer.add(e.getQuai().getNumero());
            }
        }
        for (int numero : aLiberer) {
            try {
                libererQuai(numero);
            } catch (PortException e) {
                noter(TypeEvenement.ERREUR, e.getMessage());
            }
        }
    }

    public void setStrategie(StrategieAllocation strategie) {
        this.strategie = strategie;
        attribuerQuais();
    }

    public String afficherEtat() {
        StringBuilder sb = new StringBuilder();
        sb.append("Port ").append(nom).append(" - heure ").append(heureCourante)
          .append(" - stratégie : ").append(strategie).append('\n');
        for (Quai q : quais.liste()) sb.append("  ").append(q).append('\n');
        sb.append("  File d'attente : ").append(getFileAttente()).append('\n');
        sb.append("  Historique : ").append(historique.size()).append(" escale(s)\n");
        return sb.toString();
    }

    public Collection<Quai> getQuais() { return quais.liste(); }
    public Collection<Navire> getNavires() { return navires.liste(); }

    public List<Escale> getFileAttente() {
        List<Escale> copie = new ArrayList<>(fileAttente);
        copie.sort(new ComparateurPriorite());
        return Collections.unmodifiableList(copie);
    }

    public List<Escale> getHistorique() { return Collections.unmodifiableList(historique); }
    public Map<TypeNavire, Double> getRevenusParType() { return Collections.unmodifiableMap(revenusParType); }
    public Journal<Evenement> getJournal() { return journal; }
    public StrategieAllocation getStrategie() { return strategie; }
    public int getHeureCourante() { return heureCourante; }
    public String getNom() { return nom; }

    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        journal = new Journal<>();
        int maxId = 0;
        List<Escale> toutes = new ArrayList<>(fileAttente);
        toutes.addAll(escalesEnCours.values());
        toutes.addAll(historique);
        for (Escale e : toutes) maxId = Math.max(maxId, e.getId());
        Escale.setProchainId(Math.max(Escale.getProchainId(), maxId + 1));
    }
}
