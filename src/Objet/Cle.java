import Objet.Objet.*;

public class Cle extends Objet {

    //id de la clé est déja contenue dans Objet, pas besoin dans définir une autre

    public Cle(String id, String nom, String description) {
        super(id, nom, description)
    }

    boolean public ouvre(Porte p) {
        return p.cleRequise == super.getId();
    }


}