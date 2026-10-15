package salle;

import objet.Cle;

public class Porte {
    private boolean verrouille;
    private String cleRequise;
    private Salle salleA;
    private Salle salleB;

    public Porte(Salle salleA, Salle salleB, String cleRequise) {
        this.verrouille = (cleRequise != null);
        this.cleRequise = cleRequise;
        this.salleA = salleA;
        this.salleB =salleB;
    }

    public Porte(Salle salleA, Salle salleB) { //par défaut
        this(salleA, salleB, null);
    }

    public void ouvrir() {
        if (cleRequise == null) {
            verrouille = false;
        }
    }

    public boolean deverouiller(Cle c) {
        if (cleRequise != null && cleRequise.equals(c.getId()) && verrouille == true ) {
            verrouille = false;
            return true;
        }
        return false;
    }

    public void verrouiller(Cle c) {
        verrouille = true;
    }

    public boolean estVerrouillee() {
        return verrouille; 
    }

    public Salle autreCote(Salle s) {
        if (s==salleA) {
            return salleB;
        }
        if (s==salleB) {
            return salleA;
        }
        return null;
    }
}