package objet;

import java.util.Random;
import objet.*;
import util.Configuration;


public class Arme extends Objet {
    private int degats;
    private double precision;
    private Random r;

    public Arme(String id, String nom, String description, int degats, double precision, int x_pos, int y_pos) {
        super(id, nom, description, x_pos, y_pos);
        this.degats = degats;
        this.precision = precision;
        this.r = new Random();
    }

    public Arme(String id) {
        super(id, "Poings", "A mains nu", 0, 0);
        this.degats = Configuration.getDegatsSansArme();
        this.precision = Configuration.getProbabiliteTouche();
        this.r = new Random();
    }


    public int calculerDegats() {
        return degats;
    }

    public boolean touche() {
        return r.nextDouble() < precision;
    }



}