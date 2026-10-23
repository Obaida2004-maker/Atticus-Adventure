package salle;

import objet.Cle;

/**
 * Porte reliant deux salles (ou deux étages dans le cas d'un escalier).
 *
 * Elle peut être verrouillée et ne s'ouvre alors qu'avec la clé correspondante.
 */

public class Porte {
    private boolean verrouille;
    private String cleRequise;
    private Salle salleA;
    private Salle salleB;
    private Position positionA; // position de la porte vue depuis la salle A
    private Position positionB; // position de la porte vue depuis la salle B


    public Porte(Salle salleA, Position positionA, Salle salleB, Position positionB, String cleRequise) {
        this.verrouille = (cleRequise != null);
        this.cleRequise = cleRequise;
        this.salleA = salleA;
        this.positionA = positionA;
        this.salleB = salleB;
        this.positionB = positionB;
    }

    public Porte(Salle salleA, Salle salleB, String cleRequise) {
        this(salleA, null, salleB, null, cleRequise);
    }

    public Porte(Salle salleA, Salle salleB) { 
        this(salleA, salleB, null);
    }

    public void ouvrir() {
        if (cleRequise == null) {
            verrouille = false;
        }
    }

    public boolean deverouiller(Cle c) {
        if (cleRequise != null && cleRequise.equals(c.getId()) && verrouille) {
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

    /** Position de la porte dans la grille de la salle s (null si s n'est pas reliée à cette porte). */
    public Position getPosition(Salle s) {
        if (s == salleA) {
            return positionA;
        }
        if (s == salleB) {
            return positionB;
        }
        return null;
    }

    /** Position vue depuis la salle A. Préférer getPosition(salle). */
    public Position getPosition() {
        return positionA;
    }

    public String getCleRequise() {
        return cleRequise;
    }
}