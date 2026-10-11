import Personnage.Personnage.*

public class Nourriture extends Objet {
    private int pointsSoin;

    public Nourriture(String id, String nom, String description, int pointsSoin) {
        super(id, nom, description);
        this.pointsSoin = pointsSoin;
    }

    public void consommer(Joueur p) {
        p.soigner(pointsSoin);
        p.sac.retirer(this);
    }

}