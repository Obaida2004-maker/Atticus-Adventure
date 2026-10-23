package objet;

import salle.Position;

/**
 * Types de nourriture prédéfinis, pour le joueur
 * avec leurs points de soin et leur emoji.
 */

public enum TypeNourriture {
    POMME("Pomme", "Une pomme croquante.", 3, "🍎"),
    PAIN("Pain", "Un morceau de pain rassis.", 5, "🍞"),
    FROMAGE("Fromage", "Un fromage bien fait.", 6, "🧀"),
    GIGOT("Gigot", "Un gigot rôti encore chaud.", 10, "🍗"),
    POTION("Potion", "Une potion de soin rougeâtre.", 15, "🧪");

    private final String nom;
    private final String description;
    private final int pointsSoin;
    private final String emoji;

    TypeNourriture(String nom, String description, int pointsSoin, String emoji) {
        this.emoji = emoji;
        this.nom = nom;
        this.description = description;
        this.pointsSoin = pointsSoin;
    }

    public String getNom() { return nom; }
    public String getDescription() { return description; }
    public int getPointsSoin() { return pointsSoin; }
    public String getEmoji() { return emoji; }

    public Nourriture creer(Position p) {
        return new Nourriture(this, p);
    }
}
