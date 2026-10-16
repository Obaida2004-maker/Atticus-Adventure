package objet;

import personnage.Joueur;

public class Nourriture extends Objet {
    private int pointsSoin;

    public Nourriture(String id, String nom, String description, int pointsSoin, int x_pos, int y_pos) {
        super(id, nom, description, x_pos, y_pos);
        this.pointsSoin = pointsSoin;
    }

    public void consommer(Joueur p) {
        p.soigner(pointsSoin);
    }

}