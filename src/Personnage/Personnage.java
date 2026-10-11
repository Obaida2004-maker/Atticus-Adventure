import Objet.Arme.Arme;

abstract class personnage {
    String nom;
    int PointsVie;
    int final pointsVieMax;
    Arme armeEquipee;

    personnage() {

    }

    void attaquer(Personnage cible) {

    }

    void recevoirDegats(int Degats) {


    }

    void soigner(int points) {
        PointsVie += points;
        if (pointsVie > pointsVieMax) {
            pointsVie = pointsVieMax;
        }
    }
}
