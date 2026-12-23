<<<<<<< HEAD
package port;

public final class NavirePassagers extends Navire {

    private int nombrePassagers;

    public NavirePassagers(String imo, String nom, double longueur, double tirantEau,int nombrePassagers) throws DonneeInvalideException {
        super(imo, nom, longueur, tirantEau);
        if (nombrePassagers < 0) {
            throw new DonneeInvalideException("nombrePassagers","le nombre de passagers ne peut pas être négatif");
        }
        this.nombrePassagers = nombrePassagers;
    }

    public int getNombrePassagers() {
        return nombrePassagers;
    }

    @Override
    public TypeNavire getType() {
        return TypeNavire.PASSAGER;
    }

    @Override
    public int getPriorite() {
        return 2;
    }

    @Override
    public int estimerDureeEscale() {
        return 8 + nombrePassagers / 1000;
    }

    @Override
    public double supplementTarif() {
        return nombrePassagers * 25;
    }

    @Override
    public String toString() {
        return super.toString() + ", " + nombrePassagers + " passagers";
    }
}
=======
package port;

public final class NavirePassagers extends Navire {
    private static final long serialVersionUID = 1L;

    private int nombrePassagers;

    public NavirePassagers(String imo, String nom, double longueur, double tirantEau,int nombrePassagers) throws DonneeInvalideException {
        super(imo, nom, longueur, tirantEau);
        if (nombrePassagers < 0) {
            throw new DonneeInvalideException("nombrePassagers","le nombre de passagers ne peut pas être négatif");
        }
        this.nombrePassagers = nombrePassagers;
    }

    public int getNombrePassagers() {
        return nombrePassagers;
    }

    @Override
    public TypeNavire getType() {
        return TypeNavire.PASSAGER;
    }

    @Override
    public int getPriorite() {
        return 2;
    }

    @Override
    public int estimerDureeEscale() {
        return 8 + nombrePassagers / 1000;
    }

    @Override
    public double supplementTarif() {
        return nombrePassagers * 25;
    }

    @Override
    public String toString() {
        return super.toString() + ", " + nombrePassagers + " passagers";
    }
}
>>>>>>> branch 'main' of https://github.com/douae007/projet-gestion_de_port.git
