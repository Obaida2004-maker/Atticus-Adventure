package personnage;

import objet.TypeArme;
import util.Camp;

/**
 * Types de personnages secondaires prédéfinis (paysan, ninja, archer, mage, chevalier),
 * avec leur arme et leur emoji.
 */

public enum TypePersonnageSecondaire {
    PAYSAN("Paysan",  TypeArme.GROS_GOURDIN, "🧑"),
    NINJA("Ninja",  TypeArme.DAGUE, "🥷"),
    ARCHER("Archer",  TypeArme.ARC, "🧝"),
    MAGE("Mage",  TypeArme.BATON_MAGIQUE, "🧙"),
    CHEVALIER("Chevalier",  TypeArme.LAME_ROUILLEE, "💂");

    private final String nom;
    private final TypeArme arme;
    private final String emoji;

    TypePersonnageSecondaire(String nom, TypeArme arme, String emoji) {
        this.emoji = emoji;
        this.nom = nom;
        this.arme = arme;
    }

    public String getNom() { return nom; }
    
    public TypeArme getArme() { return arme; }
    public String getEmoji() { return emoji; }

    public PersonnageSecondaire creer(Camp camp) {
        return new PersonnageSecondaire(this, camp);
    }
}
