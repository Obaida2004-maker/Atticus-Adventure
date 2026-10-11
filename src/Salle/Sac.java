import Objet.Objet.*;
import Objet.Arme.*;
import Configuration.*;

public class Sac {
    private final int capacite;
    private List<Objet> objets;

    public Sac(Arme hands) {
        this.capacite = Configuration.getCapaciteSac();
        this.objets = [hands];
    }

    public void ajouter(Objet o) {
        if this.estPleins() {
            return false;
        } else {
            this.objets.add(o);
            return true;
        }
    }

    public void retirer(Objet o) {
        try {
            this.objets.remove(o);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean estPlein() {
        return objet.size() >= capacite;
    }

    public boolean contient(Objet o) {
        return objets.contains(o);
    }

    public List<Objet> getObjets() {
        return objets;
    }

    public List<Objet> getArmes() {
        listObjets = this.getObjets();
        for (Objet o : listObjets) {
            if (!o instanceof Arme) {
                listObjets.remove(o);
            }
        }
        return listObjets;
    }
}