import Objet.Objet.*;

public class Tresor extends Objet {
    private int valeur;

    public Cle(String id, String nom, String description, int valeur) {
        this.valeur = valeur;
        super.id = id;
        super.nom = nom;
        super.description = description;
    }

    public int getValeur() {
        return valeur;
    }
}