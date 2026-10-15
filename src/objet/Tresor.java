package objet;

public class Tresor extends Objet {
    private int valeur;

    public Tresor(String id, String nom, String description, int valeur) {
        super(id, nom, description);
        this.valeur = valeur;
    }

    public int getValeur() {
        return valeur;
    }
}