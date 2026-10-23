package personnage;

import objet.TypeArme;
import salle.Position;

/**
 * Types de monstres prédéfinis (gobelin, squelette, loup-garou, vampire, troll, dragon),
 * avec leur arme, leur agressivité et leur emoji.
 */

public enum TypeMonstre {
    GOBELIN("Gobelin",  TypeArme.POIGNARD_GOBELIN, 1, "👺"),
    SQUELETTE("Squelette",  TypeArme.LAME_ROUILLEE, 2, "💀"),
    LOUP_GAROU("Loup-garou",  TypeArme.GRIFFES, 3, "🐺"),
    VAMPIRE("Vampire",  TypeArme.CROCS, 3, "🧛"),
    TROLL("Troll",  TypeArme.GROS_GOURDIN, 2, "👹"),
    DRAGON("Dragon",  TypeArme.SOUFFLE_DE_FEU, 4, "🐉");

    private final String nom;
   
    private final TypeArme arme;
    private final int agressivite;
    private final String emoji;

    TypeMonstre(String nom,  TypeArme arme, int agressivite, String emoji) {
        this.emoji = emoji;
        this.nom = nom;
        
        this.arme = arme;
        this.agressivite = agressivite;
    }

    public String getNom() { return nom; }
   
    public TypeArme getArme() { return arme; }
    public int getAgressivite() { return agressivite; }
    public String getEmoji() { return emoji; }

    public Monstre creer(Position p) {
        Monstre m = new Monstre(this);
        m.setPosition(p);
        return m;
    }
} 