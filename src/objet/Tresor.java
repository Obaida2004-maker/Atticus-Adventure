package objet;

import salle.Position;

/**
 * Trésor de la maison : le joueur doit le récupérer puis atteindre la sortie pour gagner.
 */

public class Tresor extends Objet {

    public Tresor(String nom, String description, Position pos) {
        super(nom, description, pos);
    }
}