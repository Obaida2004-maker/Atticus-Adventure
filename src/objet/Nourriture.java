package objet;

import personnage.Joueur;
import salle.Position;

public class Nourriture extends Objet {
    private int pointsSoin;

    public Nourriture(String nom, String description, int pointsSoin, Position pos) {
        super(nom, description, pos);
        this.pointsSoin = pointsSoin;
    }

    public void consommer(Joueur p) {
        p.soigner(pointsSoin);
    }

}