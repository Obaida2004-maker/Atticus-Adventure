package objet;

import salle.Position;

public abstract class Objet {
    private final String id;
    private final String nom;
    private final String description;
    private Position pos;

    public Objet(String id, String nom, String description, int x_pos, int y_pos) {
        this.id = id;
        this.nom = nom;
        this.description = description;
        this.pos =  new Position(x_pos,y_pos);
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