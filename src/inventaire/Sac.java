package inventaire;
import objet.*;
import util.Configuration;

import java.util.ArrayList;
import java.util.List;

public class Sac {
    private final int capacite;
    private List<Objet> objets;

    public Sac(Arme hands) {
        this.capacite = Configuration.getCapaciteSac();
        this.objets = new ArrayList<Objet>();
        objets.add(hands);
    }

    public boolean ajouter(Objet o) {
        if (this.estPlein()) {
            return false;
        } else {
            this.objets.add(o);
            return true;
        }
    }

    public boolean retirer(Objet o) {
        try {
            this.objets.remove(o);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean estPlein() {
        return objets.size() >= capacite;
    }

    public boolean contient(Objet o) {
        return objets.contains(o);
    }

    public List<Objet> getObjets() {
        return objets;
    }

    public List<Objet> getArmes() {
        List<Objet> listObjets = this.getObjets();
        for (Objet o : listObjets) {
            if (!(o instanceof Arme)) {
                listObjets.remove(o);
            }
        }
        return listObjets;
    }
}