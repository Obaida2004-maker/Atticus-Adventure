package personnage;

import objet.TypeArme;
import salle.Position;

public enum TypeMonstre {
    GOBELIN("Gobelin", 6, TypeArme.POIGNARD_GOBELIN, 1, "👺"),
    SQUELETTE("Squelette", 8, TypeArme.LAME_ROUILLEE, 2, "💀"),
    LOUP_GAROU("Loup-garou", 14, TypeArme.GRIFFES, 3, "🐺"),
    VAMPIRE("Vampire", 16, TypeArme.CROCS, 3, "🧛"),
    TROLL("Troll", 20, TypeArme.GROS_GOURDIN, 2, "👹"),
    DRAGON("Dragon", 24, TypeArme.SOUFFLE_DE_FEU, 4, "🐉");

    private final String nom;
    private final int pointsVie;
    private final TypeArme arme;
    private final int agressivite;
    private final String emoji;

    TypeMonstre(String nom, int pointsVie, TypeArme arme, int agressivite, String emoji) {
        this.emoji = emoji;
        this.nom = nom;
        this.pointsVie = pointsVie;
        this.arme = arme;
        this.agressivite = agressivite;
    }

    public String getNom() { return nom; }
    public int getPointsVie() { return pointsVie; }
    public TypeArme getArme() { return arme; }
    public int getAgressivite() { return agressivite; }
    public String getEmoji() { return emoji; }

    public Monstre creer(Position p) {
        Monstre m = new Monstre(this);
        m.setPosition(p);
        return m;
    }
} 