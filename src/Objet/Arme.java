import Objet.Objet.Objet;
import java.util.Random;
import Configuration.*;


public class Arme extends Objet {
    private int degats;
    private double precision;
    private Random r;

    public Arme(String id, String nom, String description, int degats, double precision) {
        super(id, nom, description);
        this.degats = degats;
        this.precision = precision;
        this.r =  = new Random();
    }

    public ArmeHand(String id) {
        super(id, "Poings", "A mains nu")
        this.degats = Configuration.degatsSansArme;
        this.precision = Configuration.probabiliteTouche;
        this.r = new Random();
    }


    public int calculerDegats() {
        return degats
    }

    public boolean touche() {
        return r.nextDouble() < precision;
    }



}