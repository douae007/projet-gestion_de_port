<<<<<<< HEAD
package port;

public class Petrolier extends Navire {

    private double volume;

    public Petrolier(String imo, String nom, double longueur, double tirantEau, double volume) throws DonneeInvalideException {
        super(imo, nom, longueur, tirantEau);
        if (volume < 0) {
            throw new DonneeInvalideException("volume", "le volume ne peut pas être négatif");
        }
        this.volume = volume;
    }

    public double getVolume() {
        return volume; 
    }

    @Override
    public TypeNavire getType() {
        return TypeNavire.PETROLIER;
    }

    @Override
    public NiveauRisque getRisque() {
        return NiveauRisque.ELEVE;
    }

    @Override
    public int estimerDureeEscale() {
        return 1 + (int) (volume / 2000);
    }

    @Override
    public double supplementTarif() {
        return volume * 0.5;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(", volume %.0f m³", volume);
    }
=======
package port;

public class Petrolier extends Navire {
    private static final long serialVersionUID = 1L;

    private double volume;

    public Petrolier(String imo, String nom, double longueur, double tirantEau, double volume) throws DonneeInvalideException {
        super(imo, nom, longueur, tirantEau);
        if (volume < 0) {
            throw new DonneeInvalideException("volume", "le volume ne peut pas être négatif");
        }
        this.volume = volume;
    }

    public double getVolume() {
        return volume; 
    }

    @Override
    public TypeNavire getType() {
        return TypeNavire.PETROLIER;
    }

    @Override
    public NiveauRisque getRisque() {
        return NiveauRisque.ELEVE;
    }

    @Override
    public int estimerDureeEscale() {
        return 1 + (int) (volume / 2000);
    }

    @Override
    public double supplementTarif() {
        return volume * 0.5;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(", volume %.0f m³", volume);
    }
>>>>>>> branch 'main' of https://github.com/douae007/projet-gestion_de_port.git
}