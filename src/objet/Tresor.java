package objet;

import salle.Position;

public class Tresor extends Objet {
    private int valeur;

    public Tresor(String nom, String description, Position pos, int valeur) {
        super(nom, description, pos);
        this.valeur = valeur;
    }

    public int getValeur() {
        return valeur;
    }
}