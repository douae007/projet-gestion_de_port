package port;

public class Escale {
	private final int id = 0;
	private static int prochainId ;
	private final Navire navire ;
	

	public Navire getNavire() {
		// TODO Auto-generated method stub
		return null;
	}

	public static int getProchainId() {
		return prochainId;
	}

	public static void setProchainId(int prochainId) {
		Escale.prochainId = prochainId;
	}

	public int getId() {
		return id;
	}

}
