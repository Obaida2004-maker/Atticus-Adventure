import Objet.Objet.Objet;
import java.util.Random


public class Arme extends Objet {
    private int degats;
    private double precision;
    private Random r = new Random();

    public Arme() {
        super.id = id;
        super.nom = nom;
        super.description = description;
    }


    public int calculerDegats() {
        return degats
    }

    public boolean touche() {
        return r.nextDouble() < precision;
    }



}