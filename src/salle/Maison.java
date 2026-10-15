package salle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Maison {
    private String nom;
    private List<Salle> salles;
    private Salle salleDepart;
    private Salle salleSortie;

    public Maison(String nom) {
        this.nom = nom;
    }

    public void ajouterSalle(Salle s) {
        if (s!= null && !salles.contains(s)) {
            salles.add(s);
        }
    }

    public Salle getSalle(String id) {
        for (Salle s : salles) {
            if (s.getId() == id) {
                return s;
            }
        }
        return null;
    }

    public List<Salle> getSalles() {
        return Collections.unmodifiableList(salles);
    }

    public Salle getsalleDepart() {
        return salleDepart;
    }

    public Salle getsalleSortie() {
        return salleSortie;
    }

    public boolean estSortie(Salle s) {
        if (s==salleSortie) {
            return true;
        }
        return false;
    }
}