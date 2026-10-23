package objet;

import personnage.Joueur;
import salle.Position;

/**
 * Objet que le joueur peut consommer pour regagner des points de vie.
 */

public class Nourriture extends Objet {
    private final int pointsSoin;
    private final TypeNourriture type;

    public Nourriture(String nom, String description, int pointsSoin, Position pos) {
        super(nom, description, pos);
        this.pointsSoin = pointsSoin;
        this.type = null;
    }

    public Nourriture(TypeNourriture type, Position pos) {
        super(type.getNom(), type.getDescription(), pos);
        this.pointsSoin = type.getPointsSoin();
        this.type = type;
    }

    public TypeNourriture getType() {
        return type;
    }
    public int getPv() {
        return pointsSoin;
    }
    /**
     * Méthode pour consommer de la nourriture
     * @param p {@code Jouer}
     */
    public void consommer(Joueur p) {
        p.soigner(pointsSoin);
    }

}