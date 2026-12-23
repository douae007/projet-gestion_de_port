<<<<<<< HEAD
package port;

public class Cargo extends Navire {

    private int nombreConteneurs;

    public Cargo(String imo, String nom, double longueur, double tirantEau, int nombreConteneurs) throws DonneeInvalideException {
        super(imo, nom, longueur, tirantEau);
        if (nombreConteneurs < 0) {
            throw new DonneeInvalideException("nombreConteneurs", "le nombre de conteneurs ne peut pas être négatif");
        }
        this.nombreConteneurs = nombreConteneurs;
    }

    public int getNombreConteneurs() {
        return nombreConteneurs;
    }

    @Override
    public TypeNavire getType() {
        return TypeNavire.CARGO;
    }

    @Override
    public int estimerDureeEscale() {
        return 1 + nombreConteneurs / 50;
    }

    @Override
    public double supplementTarif() {
        return nombreConteneurs * 12;
    }

    @Override
    public String toString() {
        return super.toString() + ", " + nombreConteneurs + " conteneurs";
    }
}
=======
package port;

public class Cargo extends Navire {
    private static final long serialVersionUID = 1L;

    private int nombreConteneurs;

    public Cargo(String imo, String nom, double longueur, double tirantEau, int nombreConteneurs) throws DonneeInvalideException {
        super(imo, nom, longueur, tirantEau);
        if (nombreConteneurs < 0) {
            throw new DonneeInvalideException("nombreConteneurs", "le nombre de conteneurs ne peut pas être négatif");
        }
        this.nombreConteneurs = nombreConteneurs;
    }

    public int getNombreConteneurs() {
        return nombreConteneurs;
    }

    @Override
    public TypeNavire getType() {
        return TypeNavire.CARGO;
    }

    @Override
    public int estimerDureeEscale() {
        return 1 + nombreConteneurs / 50;
    }

    @Override
    public double supplementTarif() {
        return nombreConteneurs * 12;
    }

    @Override
    public String toString() {
        return super.toString() + ", " + nombreConteneurs + " conteneurs";
    }
}
>>>>>>> branch 'main' of https://github.com/douae007/projet-gestion_de_port.git
