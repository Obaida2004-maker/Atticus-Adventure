package objet;

public abstract class Objet {
    private final String id;
    private final String nom;
    private final String description;

    public Objet(String id, String nom, String description) {
        this.id = id;
        this.nom = nom;
        this.description = description;
    }

    public String getId() {
        return this.id;
    }

    public String getDescription() {
        return description;
    }

    public String getNom() {
        return nom;
    }
}