package objet;

public class Tresor extends Objet {
    private int valeur;

    public Tresor(String id, String nom, String description, int valeur, int x_pos, int y_pos) {
        super(id, nom, description, x_pos, y_pos);
        this.valeur = valeur;
    }

    public int getValeur() {
        return valeur;
    }
}