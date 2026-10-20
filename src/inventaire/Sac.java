package inventaire;
import objet.*;
import util.Configuration;

import java.util.ArrayList;
import java.util.List;

public class Sac {
    private final int capacite;
    private final List<Objet> objets;

    public Sac(Arme hands) {
        this.capacite = Configuration.getCapaciteSac() + 1; //on ne compte par l'arme de départ Poing, comme un objet prenant de la place dans le sac
        this.objets = new ArrayList<Objet>();
        objets.add(hands);
    }

    /**
     * Méthode pour ajouter un objet au sac, sauf s'il est plein. Renvoi un booléen pour prévenir si l'ajout a fonctionné
     * @param o {@code Objet}
     * @return {@code boolean}
     */
    public boolean ajouter(Objet o) {
        if (this.estPlein()) {
            return false;
        } else {
            this.objets.add(o);
            return true;
        }
    }

    /**
     * Enlève un objet du sac à dos s'il est présent
     * @param o {@code Objet}
     * @return {@code boolean}
     */
    public boolean retirer(Objet o) {
       return objets.remove(o);
    }

    /**
     * Vérifie si le sac à dos est plein
     * @return {@code boolean}
     */
    public boolean estPlein() {
        return objets.size() >= capacite;
    }

    /**
     * Vérifie si le sac à dos contient un certain objet
     * @param o {@code Objet}
     * @return {@code boolean}
     */
    public boolean contient(Objet o) {
        return objets.contains(o);
    }

    /**
     * Renvoi la liste des objets dans le sac à dos
     * @return {@code List<Objet>}
     */
    public List<Objet> getObjets() {
        List<Objet> temp = new ArrayList<>(objets);
        return temp;
    }

    /**
     * Renvoi la liste des armes dans le sac à dos
     * @return {@code List<Arme>}
     */
    public List<Arme> getArmes() {
        List<Arme> listArme = new ArrayList<>();
        for (Objet o : this.getObjets()) {
            if (o instanceof Arme) {
                listArme.add((Arme) o);
            }
        }
        return listArme;
    }
}