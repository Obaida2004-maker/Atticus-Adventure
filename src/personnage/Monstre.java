package personnage;


import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import objet.Arme;
import util.Configuration;

/**
 * Monstre que le joueur peut combattre. Il choisit ses cibles parmi le joueur et ses alliés.
 */

public class Monstre extends Personnage {
    final private int agressivite;
    final private TypeMonstre type;

    public Monstre(String nom, int pointsVieMax, Arme armeEquipee, int agressivite) {
        super(nom, pointsVieMax, armeEquipee);
        this.agressivite = agressivite;
        this.type = null ;
    }

    public Monstre(TypeMonstre type) {
        super(type.getNom(), Configuration.getPvMonstre(), type.getArme().creer());
        this.agressivite = type.getAgressivite();
        this.type = type;
    }

    public TypeMonstre getType() {
        return type;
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