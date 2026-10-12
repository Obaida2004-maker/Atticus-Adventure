import Personnage.Personnage.Personnage;
import Objet.Arme.*;

public class Monstre extends Personnage {
    private int agressivite;

    public monstre(String nom, int pointsVieMax, Arme armeEquipee, int agressivite) {
        super(nom, pointsVieMax, armeEquipee);
        this.agressivite = agressivite;
    }

    //Comment je choisis la cible ?? En utilisant l'agressivité ??
    public Personnage choisirCible(List<Personnage> cibles) {
        return cibles[0];
    }

}