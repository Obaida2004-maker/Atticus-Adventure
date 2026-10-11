import Objet.Objet.*;

public class Cle extends Objet {

    public Cle(String id, String nom, String description) {
        super.id = id;
        super.nom = nom;
        super.description = description;
    }

    boolean public ouvre(Porte p) {
        return p.cleRequise == super.getId();
    }


}