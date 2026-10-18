package personnage;

import inventaire.Sac;
import java.util.ArrayList;
import java.util.List;
import objet.Arme;
import objet.Cle;
import objet.Nourriture;
import objet.Objet;
import salle.Porte;
import salle.Salle;
import util.Configuration;
import util.Direction;
import salle.Position;
import salle.TypeCase;

public class Joueur extends Personnage {
    private Sac sac;
    private Salle salleActuelle;
    private boolean possedeTresor;
    private List<PersonnageSecondaire> groupe;

    public Joueur(Salle salleDepart) {
        super("Joueur", Configuration.getPvJoueur(), new Arme());
        Arme hands = new Arme();
        this.sac = new Sac(hands);
        this.salleActuelle = salleDepart;
        this.possedeTresor = false;
        this.groupe = new ArrayList<>();
        setPosition(new Position(0, 0));
    }

    public  List<PersonnageSecondaire> getGroupe(){
        return this.groupe;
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
        if (sac.retirer(o)) {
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

    public boolean consommer(String nomNourriture) {
        for (Objet obj : sac.getObjets()) {
            if (nomNourriture.equals(obj.getNom())&& (obj instanceof Nourriture)) {
                this.consommer((Nourriture) obj);
                return true;
            }
        }
        return false;
    }

    public boolean utiliserCle(Porte p) {
        for (Objet o : sac.getObjets()) {
            if (o instanceof Cle && ((Cle) o).ouvre(p)) {
                sac.retirer(o);
                p.ouvrir();
                //ajouter le changement de salleActuelle
                return true;
            }
        }
        return false;
    }
    //je ne peux pas l'implémenter pour l'instant, il me faut l'information des positions des murs dans la salle
    // (pas implémenter dans salle) + il me faut un moyen d'enregistrer la position du joueur.
    public boolean seDeplacer(Direction d) {
        Position actuelle = getPosition();
        Position nouvelle = actuelle.deplacer(d);
        if (salleActuelle.getTypeCase(
                nouvelle.get_x(),
                nouvelle.get_y()) == TypeCase.MUR) {
            return false;
        }
        setPosition(nouvelle);
        return true;
    }

    public void ajouterCompagnon(PersonnageSecondaire p) {
        groupe.add(p);
    }

    public boolean possedeTresor() { return possedeTresor; }

    public Salle getSalleActuelle() {
        return salleActuelle;
    }

    public Sac getSac(){
        return this.sac;
    }

    public boolean equiper(String nomArme) {
        for (Arme arme : sac.getArmes()) {
            if (nomArme.equals(arme.getNom())) {
                super.setArmeEquipee(arme);
                return true;
            }
        }
        return false;
    }


}