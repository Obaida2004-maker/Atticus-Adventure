package personnage;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import objet.Arme;

public class Monstre extends Personnage {
    final private int agressivite;

    public Monstre(String nom, int pointsVieMax, Arme armeEquipee, int agressivite) {
        super(nom, pointsVieMax, armeEquipee);
        this.agressivite = agressivite;
    }

    /**
     * Sélectionne la cible que va attaquer le monstre parmi une liste de personnage
     * @param cibles {@code List<Personnage>}
     * @return {@code Personnage}
     */
    //Comment je choisis la cible ?? En utilisant l'agressivité ??
    public Personnage choisirCible(List<Personnage> cibles) {
        if(cibles==null || cibles.isEmpty()){
            return null;
        }
        int indice = ThreadLocalRandom.current().nextInt(cibles.size());
        return cibles.get(indice);
    }

}