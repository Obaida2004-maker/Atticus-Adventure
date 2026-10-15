package objet;

import salle.Porte;

public class Cle extends Objet {

    //id de la clé est déja contenue dans Objet, pas besoin dans définir une autre

    public Cle(String id, String nom, String description) {
        super(id, nom, description);
    }

    public boolean ouvre(Porte p) {
        return p.deverouiller(this);
    }


}