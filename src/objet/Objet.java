package objet;

import salle.Position;

/**
 * Objet du jeu, posé dans une salle ou rangé dans le sac.
 *
 * <p>Chaque objet a un identifiant unique, un nom, une description et une position.</p>
 */

public abstract class Objet {
    private final String id;
    private final String nom;
    private final String description;
    private Position pos;
    private static int N;



    public Objet(String nom, String description, Position pos) {
        this.id = String.valueOf(N);
        //utiliser pour donner une id unique à chaque objet
        Objet.N+=1;
        this.nom = nom;
        this.description = description;
        this.pos =  pos;
    }

    /**
     * Modifie la position de l'objet
     * @param p {@code Position}
     */
    public void setPosition(Position p) {
        this.pos = p;
    }

    /**
     * Retourne l'id de l'objet
     * @return {@code String}
     */
    public String getId() {
        return this.id;
    }

    /**
     * Retourne la description de l'objet
     * @return {@code String}
     */
    public String getDescription() {
        return description;
    }

    /**
     * Retourne le nom de l'objet
     * @return {@code String}
     */
    public String getNom() {
        return nom;
    }

    /**
     * Retourne la position de l'objet
     * @return {@code Position}
     */
    public Position getPosition() {
        return this.pos;
    }
}