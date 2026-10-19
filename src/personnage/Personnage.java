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

    /**
     * Attaque le personnage ciblé
     * @param cible {@code Personnage}
     */
    public void attaquer(Personnage cible) {
        cible.recevoirDegats(armeEquipee.calculerDegats());
    }

    /**
     * Inflige des dégats à ce personnage
     * @param degats {@code int}
     */
    public void recevoirDegats(int degats) {
        this.pointsVie -= degats;
        if (pointsVie < 0) {
            pointsVie = 0;
        }
    }

    /**
     * Renvoi la position de ce personnage
     * @return {@code Position}
     */
    public Position getPosition() {
        return this.pos;
    }

    /**
     * Modifie la position de ce personnage
     * @param p {@code Position}
     */
    public void setPosition(Position p) {
        if (p == null) {
            throw new IllegalArgumentException("Position invalide");
        }
        this.pos = p;
    }

    /**
     * Soigne ce personnage
     * @param points {@code int}
     */
    public void soigner(int points) {
        pointsVie += points;
        if (pointsVie > pointsVieMax) {
            pointsVie = pointsVieMax;
        }
    }

    /**
     * Vérifie si ce personnage est encore en vie
     * @return {@code boolean}
     */
    public boolean estVivant() {
        return !(pointsVie == 0);
    }

    /**
     * Renvoi le nombre de points de vies de ce personnage
     * @return {@code int}
     */
    public int getPointsVie() { return pointsVie; }

    /**
     * Renvoi le nom de ce personnage
     * @return {@code String}
     */
    public String getNom() { return nom; }

    /**
     * Renvoi l'arme équipée par ce personnage
     * @return {@code Arme}
     */
    public Arme getArmeEquipee() { return armeEquipee; }

    /**
     * Modifie l'arme équipée par ce personnage
     * @param armeEquipe {@code Arme}
     */
    public void setArmeEquipee(Arme armeEquipe) {
        this.armeEquipee = armeEquipe;
    }
}
