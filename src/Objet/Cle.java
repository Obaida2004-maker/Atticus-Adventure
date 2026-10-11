import Objet.Objet.*;

public class Cle extends Objet {

    public Cle(String id, String nom, String description) {
        super(id, nom, description)
    }

    boolean public ouvre(Porte p) {
        return p.cleRequise == super.getId();
    }


}