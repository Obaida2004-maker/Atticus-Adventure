package personnage;

import objet.TypeArme;
import util.Camp;

public enum TypePersonnageSecondaire {
    PAYSAN("Paysan", 8, TypeArme.GROS_GOURDIN, "🧑"),
    NINJA("Ninja", 9, TypeArme.DAGUE, "🥷"),
    ARCHER("Archer", 10, TypeArme.ARC, "🧝"),
    MAGE("Mage", 8, TypeArme.BATON_MAGIQUE, "🧙"),
    CHEVALIER("Chevalier", 14, TypeArme.LAME_ROUILLEE, "💂");

    private final String nom;
    private final int pointsVie;
    private final TypeArme arme;
    private final String emoji;

    TypePersonnageSecondaire(String nom, int pointsVie, TypeArme arme, String emoji) {
        this.emoji = emoji;
        this.nom = nom;
        this.pointsVie = pointsVie;
        this.arme = arme;
    }

    public String getNom() { return nom; }
    public int getPointsVie() { return pointsVie; }
    public TypeArme getArme() { return arme; }
    public String getEmoji() { return emoji; }

    public PersonnageSecondaire creer(Camp camp) {
        return new PersonnageSecondaire(this, camp);
    }
}
