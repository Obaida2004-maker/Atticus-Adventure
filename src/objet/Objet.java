package objet;

import salle.Position;

public abstract class Objet {
    private final String id;
    private final String nom;
    private final String description;
    private Position pos;
    private static int N;

    public Objet(String nom, String description, Position pos) {
        this.id = String.valueOf(N);
        Objet.N+=1;
        this.nom = nom;
        this.description = description;
        this.pos =  pos;
    }
    public void setPosition(Position p) {
        this.pos = p;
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

    public Position getPosition() {
        return this.pos;
    }
}