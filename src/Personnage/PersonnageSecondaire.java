import Personnage.Personnage.*;
import Enum.Camp.*


public class Personnage extends Personnage {
    private Camp campReel;
    private boolean campRevele;

    public personnage(String nom,int pointsVieMax, Arme armeEquipee, Camp campReel) {
        super(nom, pointsVieMax, armeEquipee);
        this.campReel = campReel;
        this.campRevele = false;
    }

    public void revelerCamp() {
        this.campRevele = true;
    }

    public boolean estAllie() {
        return Camp == ALLIE;
    }

    public boolean estRevele() { return campRevele; }

}