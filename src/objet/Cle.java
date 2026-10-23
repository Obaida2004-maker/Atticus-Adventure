package objet;

import salle.Porte;
import salle.Position;

/**
 * Clé permettant d'ouvrir une porte verrouillée. Elle est consommée à l'ouverture.
 */

public class Cle extends Objet {
    public Cle(String nom, String description, Position pos) {
        super(nom, description, pos);
    }

    /**
     * Tente d'ouvrir la porte p et renvoi un booléen si cela a fonctionné
     * @param p {@code Porte}
     * @return {@code boolean}
     */
    public boolean ouvre(Porte p) {
        return p.deverouiller(this);
    }


}