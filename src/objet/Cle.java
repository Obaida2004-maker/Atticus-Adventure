package objet;

import salle.Porte;
import salle.Position;

public class Cle extends Objet {

    //id de la clé est déja contenue dans Objet, pas besoin dans définir une autre

    public Cle(String nom, String description, Position pos) {
        super(nom, description, pos);
    }

    public boolean ouvre(Porte p) {
        return p.deverouiller(this);
    }


}