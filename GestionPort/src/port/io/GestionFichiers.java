package port.io;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import port.Cargo;
import port.DonneeInvalideException;
import port.Escale;
import port.Navire;
import port.NavireIncompatibleException;
import port.NavirePassagers;
import port.NavirePeche;
import port.Petrolier;
import port.Port;
import port.PortException;
import port.TypeNavire;

public class GestionFichiers {
    private static final String SEPARATEUR = ";";
    private static final int NB_COLONNES = 6;

    private GestionFichiers() { }

    public static void sauvegarder(Port port, File fichier) throws PortException {
        try (ObjectOutputStream sortie = new ObjectOutputStream(new FileOutputStream(fichier))) {
            sortie.writeObject(port);
        } catch (IOException e) {
            throw new PortException("Sauvegarde impossible : " + e.getMessage(), e);
        }
    }

    public static Port charger(File fichier) throws PortException {
        try (ObjectInputStream entree = new ObjectInputStream(new FileInputStream(fichier))) {
            Object objet = entree.readObject();
            if (!(objet instanceof Port)) {
                throw new PortException("Ce fichier ne contient pas un port");
            }
            return (Port) objet;
        } catch (InvalidClassException e) {
            throw new PortException("Cette sauvegarde vient d'une ancienne version du programme", e);
        } catch (IOException | ClassNotFoundException e) {
            throw new PortException("Le fichier " + fichier.getName() + " n'est pas une sauvegarde lisible", e);
        }
    }

    public static List<String> importerCsv(File fichier, Port port) throws PortException {
        List<String> erreurs = new ArrayList<>();
        try (BufferedReader lecteur = new BufferedReader(new FileReader(fichier, StandardCharsets.UTF_8))) {
            String ligne;
            int numero = 0;
            while ((ligne = lecteur.readLine()) != null) {
                numero++;
                if (numero == 1 || ligne.isBlank()) {
                    continue;
                }
                try {
                    port.ajouterNavire(lireNavire(ligne));
                } catch (DonneeInvalideException | NavireIncompatibleException e) {
                    erreurs.add("ligne " + numero + " : " + e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new PortException("Import impossible : " + e.getMessage(), e);
        }
        return erreurs;
    }

    private static Navire lireNavire(String ligne) throws DonneeInvalideException {
        String[] valeurs = ligne.split(SEPARATEUR, -1);
        if (valeurs.length != NB_COLONNES) {
            throw new DonneeInvalideException("ligne",
                    NB_COLONNES + " valeurs attendues, " + valeurs.length + " trouvées");
        }
        return creerNavire(lireType(valeurs[0]), valeurs[1], valeurs[2],
                valeurs[3], valeurs[4], valeurs[5]);
    }

    public static Navire creerNavire(TypeNavire type, String imo, String nom, String longueur,
                                     String tirantEau, String valeur) throws DonneeInvalideException {
        String numero = imo.trim();
        double l = lireDecimal("longueur", longueur);
        double t = lireDecimal("tirantEau", tirantEau);

        return switch (type) {
            case CARGO -> new Cargo(numero, nom, l, t, lireEntier("nombreConteneurs", valeur));
            case PASSAGER -> new NavirePassagers(numero, nom, l, t, lireEntier("nombrePassagers", valeur));
            case PECHE -> new NavirePeche(numero, nom, l, t, lireDecimal("captureTonnes", valeur));
            case PETROLIER -> new Petrolier(numero, nom, l, t, lireDecimal("volume", valeur));
        };
    }

    private static double lireDecimal(String champ, String texte) throws DonneeInvalideException {
        try {
            return Double.parseDouble(texte.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new DonneeInvalideException(champ, "nombre invalide : \"" + texte.trim() + "\"", e);
        }
    }

    private static int lireEntier(String champ, String texte) throws DonneeInvalideException {
        try {
            return Integer.parseInt(texte.trim());
        } catch (NumberFormatException e) {
            throw new DonneeInvalideException(champ, "nombre entier invalide : \"" + texte.trim() + "\"", e);
        }
    }

    private static TypeNavire lireType(String texte) throws DonneeInvalideException {
        try {
            return TypeNavire.valueOf(texte.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new DonneeInvalideException("type", "type inconnu : " + texte.trim(), e);
        }
    }

    public static void exporterHistorique(Port port, File fichier) throws PortException {
        try (BufferedWriter ecrivain = new BufferedWriter(new FileWriter(fichier, StandardCharsets.UTF_8))) {
            ecrivain.write("navire;quai;duree;tarif");
            ecrivain.newLine();
            for (Escale escale : port.getHistorique()) {
                String nom = escale.getNavire().getNom().replace(SEPARATEUR, ",");
                ecrivain.write(String.format(Locale.FRANCE, "%s;%d;%d;%.2f",
                        nom, escale.getQuai().getNumero(), escale.getDuree(), escale.getTarifFinal()));
                ecrivain.newLine();
            }
        } catch (IOException e) {
            throw new PortException("Export impossible : " + e.getMessage(), e);
        }
    }
}
