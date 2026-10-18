package personnage;
import objet.Arme;
import salle.Position;

public abstract class Personnage {
    private final String nom;
    private int pointsVie;
    private final int pointsVieMax;
    private Arme armeEquipee;
    private Position pos;

    public Personnage(String nom, int pointsVieMax, Arme armeEquipee) {
        this.nom = nom;
        this.pointsVie = pointsVieMax;
        this.pointsVieMax = pointsVieMax;
        this.armeEquipee = armeEquipee;
    }

    public void attaquer(Personnage cible) {
        if (armeEquipee.touche()) {
            cible.recevoirDegats(armeEquipee.calculerDegats());
        }
    }

    public void recevoirDegats(int degats) {
        this.pointsVie -= degats;
        if (pointsVie < 0) {
            pointsVie = 0;
        }
    }

    public Position getPosition() {
        return this.pos;
    }
    public void setPosition(Position p) {
        if (p == null) {
            throw new IllegalArgumentException("Position invalide");
        }
        this.pos = p;
    }

    public void soigner(int points) {
        pointsVie += points;
        if (pointsVie > pointsVieMax) {
            pointsVie = pointsVieMax;
        }
    }

    public boolean estVivant() {
        return !(pointsVie == 0);
    }

    public void equiperArme(Arme arme) {
        this.armeEquipee = arme;
    }

    public int getPointsVie() { return pointsVie; }

    public String getNom() { return nom; }

    public Arme getArmeEquipee() { return armeEquipee; }

    void setArmeEquipee(Arme armeEquipe) {
        this.armeEquipee = armeEquipe;
    }
}
