import Personnage.Personnage.Personnage;

public class Monstre extends Personnage {
    private int agressivite;

    public monstre(String nom,int pointsVie, int pointsVieMax, int agressivite) {
        super(nom, pointsVie, pointsVieMax, armeEquipee);
        this.agressivite = agressivite;
    }

    //Comment je choisis la cible ?? En utilisant l'agressivité ??
    public Personnage choisirCible(List<Personnage> cibles) {
        return cibles[0];
    }

}