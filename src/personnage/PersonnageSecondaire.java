package personnage;
import objet.Arme;
import util.Camp;
import static util.Camp.ALLIE;

public class PersonnageSecondaire extends Personnage {
    final private Camp campReel;
    private boolean campRevele;

    public PersonnageSecondaire(String nom, int pointsVieMax, Arme armeEquipee, Camp campReel) {
        super(nom, pointsVieMax, armeEquipee);
        this.campReel = campReel;
        this.campRevele = false;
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