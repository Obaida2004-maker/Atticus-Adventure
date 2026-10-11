import Personnage.Personnage.*

public class Nourriture extends Objet {
    private int pointsSoin;

    public Nourriture(String id, String nom, String description, int pointsSoin) {
        this.pointsSoin = pointsSoin;
        super.id = id;
        super.nom = nom;
        super.description = description;
    }

    public void consommer(Joueur p) {
        p.soigner(pointsSoin);
        p.sac.retirer(this);
    }

}