package salle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Maison {
    private String nom;
    private List<Salle> salles = new ArrayList<>();
    private Salle salleDepart;
    private Position positionDepart;
    private Salle salleSortie;
    private Position positionSortie;

    public Maison(String nom) {
        this.nom = nom;
    }

    public void ajouterSalle(Salle s) {
        if (s != null && !salles.contains(s)) {
            salles.add(s);
        }
    }

    public Salle getSalle(String id) {
        for (Salle s : salles) {
            if (s.getId().equals(id)) {
                return s;
            }
        }
        return null;
    }

    public List<Salle> getSalles() {
        return Collections.unmodifiableList(salles);
    }

    public void definirDepart(Salle s, Position p) {
        this.salleDepart = s;
        this.positionDepart = p;
    }

    public void definirSortie(Salle s, Position p) {
        this.salleSortie = s;
        this.positionSortie = p;
    }

    public Salle getSalleDepart() {
        return salleDepart;
    }

    public Position getPositionDepart() {
        return positionDepart;
    }

    public Salle getSalleSortie() {
        return salleSortie;
    }

    public Position getPositionSortie() {
        return positionSortie;
    }

    public boolean estSortie(Salle s) {
        return s != null && s == salleSortie;
    }

    public String getNom() {
        return nom;
    }
}