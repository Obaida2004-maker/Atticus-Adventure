package personnage;

import objet.Arme;

import java.util.List;

public class Monstre extends Personnage {
    private int agressivite;

    public Monstre(String nom, int pointsVieMax, Arme armeEquipee, int agressivite) {
        super(nom, pointsVieMax, armeEquipee);
        this.agressivite = agressivite;
    }

    //Comment je choisis la cible ?? En utilisant l'agressivité ??
    public Personnage choisirCible(List<Personnage> cibles) {
        return cibles.get(0);
    }

}