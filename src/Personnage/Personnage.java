import Objet.Arme.Arme;

abstract class personnage {
    private String nom;
    private int pointsVie;
    private int final pointsVieMax;
    private Arme armeEquipee;

    public personnage(String nom,int pointsVie, int pointsVieMax, Arme armeEquipee) {
        this.nom = nom;
        this.pointsVie = pointsVie;
        this.pointsVieMax = pointsVieMax;
        this.armeEquipee = armeEquipee;
    }

    public void attaquer(Personnage cible) {
        if (armeEquipee.touche()) {
            cible.recevoirDegats(armeEquipee.degats);
        }
    }

    public void recevoirDegats(int degats) {
        this.pointsVie -= degats;
        if (pointsVie < 0) {
            pointsVie = 0;
        }
    }

    public void soigner(int points) {
        PointsVie += points;
        if (pointsVie > pointsVieMax) {
            pointsVie = pointsVieMax;
        }
    }

    public boolean estVivant() {
        return !pointsVie == 0;
    }

    public void equiperArme(Arme arme) {
        this.armeEquipee = arme;
    }

    public int getPointsVie() { return pointsVie; }
}
