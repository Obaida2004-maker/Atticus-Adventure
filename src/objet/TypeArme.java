package objet;

import salle.Position;

public enum TypeArme {
    DAGUE("Dague", "Une petite lame rapide et précise.", 3, 0.90, "🔪"),
    ARC("Arc", "Un arc de chasse.", 4, 0.85, "🏹"),
    EPEE("Epee", "Une épée bien équilibrée.", 5, 0.80, "⚔️"),
    MASSUE("Massue", "Lourde, mais elle assomme.", 6, 0.70, "🔨"),
    HACHE("Hache", "Une hache de bûcheron : puissante mais lente.", 7, 0.65, "🪓"),
    BATON_MAGIQUE("Baton magique", "Un bâton qui crépite d'énergie.", 4, 0.90, "🪄"),
    POIGNARD_GOBELIN("Poignard de gobelin", "Un poignard crasseux.", 2, 0.65, "🔪"),
    LAME_ROUILLEE("Lame rouillee", "Une vieille lame ébréchée.", 3, 0.65, "🗡"),
    GRIFFES("Griffes", "Des griffes acérées.", 4, 0.70, "🐾"),
    CROCS("Crocs", "Des crocs pointus.", 4, 0.75, "🦷"),
    GROS_GOURDIN("Gros gourdin", "Un tronc d'arbre brandi à deux mains.", 5, 0.60, "🪵"),
    SOUFFLE_DE_FEU("Souffle de feu", "Un torrent de flammes.", 6, 0.70, "🔥");

    private final String nom;
    private final String description;
    private final int degats;
    private final double precision;
    private final String emoji;

    TypeArme(String nom, String description, int degats, double precision, String emoji) {
        this.emoji = emoji;
        this.nom = nom;
        this.description = description;
        this.degats = degats;
        this.precision = precision;
    }

    public String getNom() { return nom; }
    public String getDescription() { return description; }
    public int getDegats() { return degats; }
    public double getPrecision() { return precision; }
    public String getEmoji() { return emoji; }

    public Arme creer(Position p) {
        return new Arme(this, p);
    }

    public Arme creer() {
        return creer(null);
    }
}
