import Personnage.Personnage.*;
import Personnage.PersonnageSecondaire.*;
import Salle.Sac.*;
import Salle.Salle.*;
import Enum.Direction.*;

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

    public boolean ramasserObjet(Objet o) {
        if (salleActuelle.getObjets().contains(o) && !sac.estPlein()) {
            sac.ajouter(o);
            salleActuelle.retirerObjet(o);
            return true;
        } else {
            return false;
        }
    }

    public boolean deposerObjet(Objet o) {
        if (retirer(o)) {
            salleActuelle.ajouterObjet(o);
            return true;
        } else {
            return false;
        }
    }

    // ça serait mieux si c'était un booléen aussi nn ?
    public void consommer(Nourriture n) {
        n.consommer(this);
        this.sac.retirer(n);
    }

    public boolean utiliserCle(Porte p) {
        for (Objet o : sac.getObjets()) {
            if (o instanceof Cle && o.ouvre(p)) {
                sac.retirer(o);
                p.ouvrir();
                return true;
            } else {
                return false;
            }
        }
    }

    //je ne peux pas l'implémenter pour l'instant, il me faut l'information des positions des murs dans la salle
    // (pas implémenter dans salle) + il me faut un moyen d'enregistrer la position du joueur.
    public boolean seDeplacer(Direction d) {
        return 0;
    }

    public void ajouterCompagnon(PersonnageSecondaire p) {
        groupe.add(p);
    }

    public boolean possedeTresor() {
        return possedeTresor;
    }









}