package personnage;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import objet.Arme;

public class Monstre extends Personnage {
    private int agressivite;

    public Monstre(String nom, int pointsVieMax, Arme armeEquipee, int agressivite) {
        super(nom, pointsVieMax, armeEquipee);
        this.agressivite = agressivite;
    }

    //Comment je choisis la cible ?? En utilisant l'agressivité ??
    public Personnage choisirCible(List<Personnage> cibles) {
        int indice = ThreadLocalRandom.current().nextInt(cibles.size());
        return cibles.get(indice);
    }

}