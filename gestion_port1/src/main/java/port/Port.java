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
    private final Registre<String, Navire> navires = new Registre<>("imo");     // clé = OMI
    private final Registre<Integer, Quai> quais = new Registre<>("numero");     // clé = numéro du quai
    private final Queue<Escale> fileAttente = new PriorityQueue<>(new ComparateurPriorite()); // file triée par priorité
    private final Map<Integer, Escale> escalesEnCours = new HashMap<>();        // clé = numéro du quai
    private final List<Escale> historique = new ArrayList<>();
    private final EnumMap<TypeNavire, Double> revenusParType = new EnumMap<>(TypeNavire.class);
    private StrategieAllocation strategie;
    private int heureCourante;
    // transient : non sauvegardé (ses abonnés sont des objets de l'interface)
    private transient Journal<Evenement> journal = new Journal<>();

    public Port(String nom, StrategieAllocation strategie) {
        this.nom = nom;
        this.strategie = strategie;
    }

    // noter : publie un événement dans le journal
    private void noter(TypeEvenement type, String message) {
        journal.publier(new Evenement(type, heureCourante, message));
    }

    // ajouterQuai : enregistre le quai (doublon de numéro -> DonneeInvalideException)
    public void ajouterQuai(Quai quai) throws DonneeInvalideException {
        quais.ajouter(quai);
    }

    // ajouterNavire : enregistre, crée l'escale, la met en file, puis tente d'attribuer les quais
    public void ajouterNavire(Navire navire) throws DonneeInvalideException {
        navires.ajouter(navire); // lance l'exception si l'OMI existe déjà
        Escale escale = new Escale(navire, heureCourante);
        fileAttente.add(escale); // add : ajoute dans la file (triée automatiquement)
        noter(TypeEvenement.ARRIVEE, navire.getNom() + " arrive au port");
        attribuerQuais();
    }

    // attribuerQuais : retire chaque escale de la file, demande un quai à la stratégie, démarre l'escale
    public void attribuerQuais() {
        List<Escale> reportees = new ArrayList<>(); // escales qui restent en attente
        Escale escale;
        while ((escale = fileAttente.poll()) != null) { // poll : retire et renvoie la tête de file (null si vide)
            try {
                Quai quai = strategie.choisirQuai(escale.getNavire(), quais.liste());
                escale.demarrer(quai, heureCourante);
                escalesEnCours.put(quai.getNumero(), escale); // put : range l'escale sous le numéro du quai
                noter(TypeEvenement.ACCOSTAGE, escale.getNavire().getNom() + " accoste au quai " + quai.getNumero());
            } catch (QuaiIndisponibleException e) {
                reportees.add(escale); // le navire attend
            } catch (NavireIncompatibleException e) {
                reportees.add(escale);
                noter(TypeEvenement.REFUS, escale.getNavire().getNom() + " refusé : " + e.getRaisons());
            } catch (PortException e) {
                reportees.add(escale);
                noter(TypeEvenement.ERREUR, e.getMessage());
            }
        }
        fileAttente.addAll(reportees); // addAll : remet les escales sans quai en file
    }

    // libererQuai : termine l'escale, l'archive, cumule le revenu, relance l'attribution
    public void libererQuai(int numero) throws PortException {
        Quai quai = quais.chercher(numero) // chercher : Optional<Quai>
                .orElseThrow(() -> new PortException("Quai inconnu : " + numero)); // orElseThrow : lance si vide
        Escale escale = escalesEnCours.remove(numero); // remove : retire et renvoie (null si absent)
        if (escale == null) {
            throw new PortException("Le quai " + numero + " est déjà libre");
        }
        quai.liberer();
        escale.terminer(heureCourante);
        historique.add(escale);
        // merge : ajoute le tarif au total du type (crée l'entrée si absente) ; Double::sum additionne
        revenusParType.merge(escale.getNavire().getType(), escale.getTarifFinal(), Double::sum);
        noter(TypeEvenement.DEPART, escale.getNavire().getNom() + " quitte le quai " + numero);
        attribuerQuais();
    }

    // avancerTemps : avance l'horloge et libère les escales terminées
    public void avancerTemps(int heures) {
        heureCourante += heures;
        List<Integer> aLiberer = new ArrayList<>();
        for (Escale e : escalesEnCours.values()) { // values : toutes les escales en cours
            if (e.getHeureFin() <= heureCourante) {
                aLiberer.add(e.getQuai().getNumero());
            }
        }
        for (int numero : aLiberer) { // on libère après le parcours (on ne modifie pas la map pendant la boucle)
            try {
                libererQuai(numero);
            } catch (PortException e) {
                noter(TypeEvenement.ERREUR, e.getMessage());
            }
        }
    }

    public void setStrategie(StrategieAllocation strategie) {
        this.strategie = strategie;
        attribuerQuais(); // une nouvelle stratégie peut débloquer des navires en attente
    }

    // afficherEtat : texte de l'état du port (pour les tests)
    public String afficherEtat() {
        StringBuilder sb = new StringBuilder(); // StringBuilder : construit un texte morceau par morceau
        sb.append("Port ").append(nom).append(" - heure ").append(heureCourante)
          .append(" - stratégie : ").append(strategie).append('\n');
        for (Quai q : quais.liste()) sb.append("  ").append(q).append('\n');
        sb.append("  File d'attente : ").append(getFileAttente()).append('\n');
        sb.append("  Historique : ").append(historique.size()).append(" escale(s)\n");
        return sb.toString();
    }

    // Accès en lecture seule pour l'interface
    public Collection<Quai> getQuais() { return quais.liste(); }
    public Collection<Navire> getNavires() { return navires.liste(); }

    // getFileAttente : un parcours de PriorityQueue n'est pas trié -> copie triée avec le même comparateur
    public List<Escale> getFileAttente() {
        List<Escale> copie = new ArrayList<>(fileAttente);
        copie.sort(new ComparateurPriorite()); // sort : trie la liste avec le comparateur
        return Collections.unmodifiableList(copie);
    }

    public List<Escale> getHistorique() { return Collections.unmodifiableList(historique); }
    public Map<TypeNavire, Double> getRevenusParType() { return Collections.unmodifiableMap(revenusParType); }
    public Journal<Evenement> getJournal() { return journal; }
    public StrategieAllocation getStrategie() { return strategie; }
    public int getHeureCourante() { return heureCourante; }
    public String getNom() { return nom; }

    // readObject : appelé après le chargement ; recrée le journal et recale le compteur d'escales
    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();      // defaultReadObject : relit tous les champs non transient
        journal = new Journal<>();   // le journal n'était pas sauvegardé
        int maxId = 0;
        List<Escale> toutes = new ArrayList<>(fileAttente);
        toutes.addAll(escalesEnCours.values());
        toutes.addAll(historique);
        for (Escale e : toutes) maxId = Math.max(maxId, e.getId()); // Math.max : le plus grand des deux
        Escale.setProchainId(Math.max(Escale.getProchainId(), maxId + 1));
    }
}