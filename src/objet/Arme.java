package objet;

import java.util.Random;
import salle.Position;
import util.Configuration;

/**
 * Arme utilisable par un personnage.
 *
 * <p>Chaque attaque touche avec une probabilité égale à la précision de l'arme,
 * et inflige alors ses dégâts.</p>
 */

public class Arme extends Objet {
    final private int degats;
    final private double precision;
    final private Random r;
    final private TypeArme type;

    public Arme(String nom, String description, Position pos, int degats, double precision) {
        super(nom, description, pos);
        this.degats = degats;
        this.precision = precision;
        this.r = new Random();
        this.type = null;
    }

    public Arme(TypeArme type, Position pos) {
        super(type.getNom(), type.getDescription(), pos);
        this.degats = type.getDegats();
        this.precision = type.getPrecision();
        this.r = new Random();
        this.type = type;
    }

    public TypeArme getType() {
        return type;
    }

    /**
     * Constructeur pour l'arme de base
     */
    public Arme() {
        super("Poings", "A mains nu", new Position(0,0));
        this.degats = Configuration.getDegatsSansArme();
        this.precision = Configuration.getProbabiliteTouche();
        this.r = new Random();
        this.type = null;
    }

    /**
     * Renvoi les degats infligés par l'arme
     * @return {@code int}
     */
    public int calculerDegats() {
        if (touche()) {
            return degats;
        } else {
            return 0;
        }
    }

    /**
     * Vérifie si l'arme a bien touché le joueur, selon sa précision
     * @return {@code boolean}
     */
    public boolean touche() {
        return r.nextDouble() < precision;
    }



}