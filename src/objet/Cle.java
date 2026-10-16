package objet;

import salle.Porte;

public class Cle extends Objet {

    //id de la clé est déja contenue dans Objet, pas besoin dans définir une autre

    public Cle(String id, String nom, String description, int x_pos, int y_pos) {
        super(id, nom, description, x_pos, y_pos);
    }

    public boolean ouvre(Porte p) {
        return p.deverouiller(this);
    }


}