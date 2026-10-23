package salle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Maison dans laquelle se déroule l'aventure : un ensemble de salles reliées par des portes,
 * avec un point de départ pour le joueur et une sortie.
 */
public class Maison {
    private String nom;
    private List<Salle> salles = new ArrayList<>();
    private Salle salleDepart;
    private Position positionDepart;
    private Salle salleSortie;
    private Position positionSortie;
    private Porte porteSortie;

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

    /**
     * Définit la sortie de la maison et crée la porte de sortie correspondante.
     */
    public void definirSortie(Salle s, Position p) {
        this.salleSortie = s;
        this.positionSortie = p;
        this.porteSortie = (s == null) ? null : new Porte(s, p, null, null, null);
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

    public Porte getPorteSortie() {
        return porteSortie;
    }

    public boolean estSortie(Salle s) {
        return s != null && s == salleSortie;
    }

    public String getNom() {
        return nom;
    }
}