import Personnage.Personnage.*;
import Personnage.PersonnageSecondaire.*;
import Salle.Sac.*;
import Salle.Salle.*;

public class Joueur extends Personnage {
    private Sac sac;
    private Salle salleActuelle;
    private boolean possedeTresor;
    private List<PersonnageSecondaire> groupe;

    public Joueur(String idHands, Salle salleDepart) {
        Arme hands = ArmeHand(idhands);
        super("Joueur", Configuration.getPvJoueur(), hands);
        this.sac = Sac(hands);
        this.salleActuelle = salleDepart;
        this possedeTresor = false;
        this.groupe = [];
    }






}