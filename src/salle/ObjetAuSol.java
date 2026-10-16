package salle;

import objet.Objet;

public class ObjetAuSol {
    private final Objet objet;
    private final Position position;

    public ObjetAuSol(Objet objet, Position position) {
        this.objet = objet;
        this.position = position;
    }

    public Objet getObjet() {
        return objet;
    }

    public Position getPosition() {
        return position;
    }
}