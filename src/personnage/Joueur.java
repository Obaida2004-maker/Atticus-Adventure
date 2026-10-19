package personnage;

import inventaire.Sac;
import java.util.ArrayList;
import java.util.List;
import objet.*;
import salle.Porte;
import salle.Position;
import salle.Salle;
import salle.TypeCase;
import util.Configuration;
import util.Direction;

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
            if (o == null || salleActuelle == null) {
                return false;
            }
            if(!sac.ajouter(o))return false;
            
            if(!salleActuelle.retirerObjet(o)){
                sac.retirer(o);
                return false;
            }
            if(o instanceof Tresor){
                this.possedeTresor=true;
            }
            return true;
        } else {
            return false;
        }
    }

    public boolean deposerObjet(Objet o) {
        if(o==null || getPosition()==null || salleActuelle==null)return false;
        if (sac.retirer(o)) {
            salleActuelle.ajouterObjet(o,getPosition());
            if(o instanceof Tresor){
                this.possedeTresor=false;
            }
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
        Porte porteTrouvee=null;

        for(Porte porte : salleActuelle.getPortes(d)){
            if(nouvelle.equals(porte.getPosition(salleActuelle))){
                porteTrouvee=porte;
                break;
            }
        }

        if(porteTrouvee!=null){
            if(porteTrouvee.estVerrouillee()){
                return false;
            }else{
                Salle destination=porteTrouvee.autreCote(salleActuelle);
                if(destination==null){
                    return false;
                }

                Position arrivee=porteTrouvee.getPosition(destination).deplacer(d);
                if (destination.getTypeCase(
                    arrivee.get_x(),
                    arrivee.get_y()) == TypeCase.MUR) {
                    return false;
                }

                salleActuelle=destination;
                setPosition(arrivee);
                return true;
            }
            
        }
            //gérer les collisions avec les murs
           if (salleActuelle.getTypeCase(
                nouvelle.get_x(),
                nouvelle.get_y()) == TypeCase.MUR) {return false;}

           //gérer les collisions avec les PersonnagesSecondaires
           for (Personnage perso : this.getSalleActuelle().getPersonnages()) {
               Position pos = perso.getPosition();
               if (pos.get_x() == nouvelle.get_x() && pos.get_y()==nouvelle.get_y()) {
                   return false;
               }
           }

        //gérer les collisions avec les Monstres
        for (Monstre monstre : this.getSalleActuelle().getMonstres()) {
            Position pos = monstre.getPosition();
            if (pos.get_x() == nouvelle.get_x() && pos.get_y()==nouvelle.get_y()) {
                return false;
            }
        }


        setPosition(nouvelle);
        return true;
    }

    public void ajouterCompagnon(PersonnageSecondaire p) {
        if(p==null||!p.estVivant()||groupe.contains(p))return;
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