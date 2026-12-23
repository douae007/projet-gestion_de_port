<<<<<<< HEAD
package port;

public class NavirePeche extends Navire {

    private double captureTonnes;

    public NavirePeche(String imo, String nom, double longueur, double tirantEau,double captureTonnes) throws DonneeInvalideException {
        super(imo, nom, longueur, tirantEau);
        if (captureTonnes < 0) {
            throw new DonneeInvalideException("captureTonnes","la capture ne peut pas être négative");
        }
        this.captureTonnes = captureTonnes;
    }

    public double getCaptureTonnes() {
        return captureTonnes;
    }

    @Override
    public TypeNavire getType() {
        return TypeNavire.PECHE;
    }

    @Override
    public int estimerDureeEscale() {
        return 2 + (int) (captureTonnes / 100);
    }

    @Override
    public double supplementTarif() {
        return captureTonnes * 2;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(", capture %.1f t", captureTonnes);
    }
}
=======
package port;

public class NavirePeche extends Navire {
    private static final long serialVersionUID = 1L;

    private double captureTonnes;

    public NavirePeche(String imo, String nom, double longueur, double tirantEau,double captureTonnes) throws DonneeInvalideException {
        super(imo, nom, longueur, tirantEau);
        if (captureTonnes < 0) {
            throw new DonneeInvalideException("captureTonnes","la capture ne peut pas être négative");
        }
        this.captureTonnes = captureTonnes;
    }

    public double getCaptureTonnes() {
        return captureTonnes;
    }

    @Override
    public TypeNavire getType() {
        return TypeNavire.PECHE;
    }

    @Override
    public int estimerDureeEscale() {
        return 2 + (int) (captureTonnes / 100);
    }

    @Override
    public double supplementTarif() {
        return captureTonnes * 2;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(", capture %.1f t", captureTonnes);
    }
}
>>>>>>> branch 'main' of https://github.com/douae007/projet-gestion_de_port.git
