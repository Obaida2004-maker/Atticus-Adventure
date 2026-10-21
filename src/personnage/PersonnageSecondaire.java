package personnage;
import objet.Arme;
import util.Camp;
import static util.Camp.ALLIE;
import util.Configuration;

public class PersonnageSecondaire extends Personnage {
    final private Camp campReel;
    final private TypePersonnageSecondaire type;
    private boolean campRevele;
    

    public PersonnageSecondaire(String nom, int pointsVieMax, Arme armeEquipee, Camp campReel) {
        super(nom, pointsVieMax, armeEquipee);
        this.campReel = campReel;
        this.campRevele = false;
        this.type = null;
    }

    public PersonnageSecondaire(TypePersonnageSecondaire type, Camp campReel) {
        super(type.getNom(),Configuration.getPvJoueur(), type.getArme().creer());
        this.campReel = campReel;
        this.campRevele = false;
        this.type = type;
    }

    public TypePersonnageSecondaire getType() {
        return type;
    }
    /**
     * Permet de révéler le camp de ce personnage Secondaire
     */
    public void revelerCamp() {
        this.campRevele = true;
    }

    /**
     * Vérifie si ce personnage est un allié
     * @return {@code boolean}
     */
    public boolean estAllie() {
        return this.campReel == ALLIE;
    }

    /**
     * Vérifie si ce personnage est révélé
     * @return {@code boolean}
     */
    public boolean estRevele() { return campRevele; }
}