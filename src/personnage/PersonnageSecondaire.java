package personnage;
import objet.Arme;
import util.Camp;
import static util.Camp.ALLIE;

public class PersonnageSecondaire extends Personnage {
    private Camp campReel;
    private boolean campRevele;

    public PersonnageSecondaire(String nom, int pointsVieMax, Arme armeEquipee, Camp campReel) {
        super(nom, pointsVieMax, armeEquipee);
        this.campReel = campReel;
        this.campRevele = false;
    }

    public void revelerCamp() {
        this.campRevele = true;
    }

    public boolean estAllie() {
        return this.campReel == ALLIE;
    }

    public boolean estRevele() { return campRevele; }

}