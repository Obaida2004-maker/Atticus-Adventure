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

/**
 * Personnage contrôlé par le joueur.
 *
 * <p>Il se déplace de salle en salle, ramasse et dépose des objets dans son sac,
 * équipe des armes, se soigne, ouvre des portes avec des clés et recrute des
 * personnages secondaires dans son groupe.</p>
 */

public class Joueur extends Personnage {
    final private Sac sac;
    private Salle salleActuelle;
    private boolean possedeTresor;
    final private List<PersonnageSecondaire> groupe;

    public Joueur(Salle salleDepart) {
        super("Joueur", Configuration.getPvJoueur(), new Arme());
        this.sac = new Sac();
        this.salleActuelle = salleDepart;
        this.possedeTresor = false;
        this.groupe = new ArrayList<>();
        setPosition(new Position(0, 0));
    }

    /**
     * Renvoie la liste des PersonnagesSecondaires avec le joueur
     * @return {@code List<PersonnageSecondaire>}
     */
    public List<PersonnageSecondaire> getGroupe(){ return new ArrayList<>(groupe);}

    /**
     * récupère un objet et l'ajoute au sac du joueur, renvoie un bool indiquant si l'action à pu être réalisée
     * @param o {@code Objet}
     * @return boolean
     */
    public boolean ramasserObjet(Objet o) {

        if (o == null || salleActuelle == null) {
            return false;
        }

        if (!salleActuelle.getObjets().contains(o) || sac.estPlein()) {
            return false;
        }

        if (!sac.ajouter(o)) {
            return false;
        }

        if (!salleActuelle.retirerObjet(o)) {
            sac.retirer(o);
            return false;
        }

        if (o instanceof Tresor) {
            this.possedeTresor = true;
        }

        return true;
    }

    public void enleverGroupe(PersonnageSecondaire p) {
        this.groupe.remove(p);
    }

    /**
     * Consomme la nourriture fournie
     * @param n {@code Nourriture}
     */
    public void consommer(Nourriture n) {
        n.consommer(this);
        this.sac.retirer(n);
    }

    /**
     * Consomme la nourriture fournie à partir de son nom
     * @param nomNourriture {@code String}
     */
    public boolean consommer(String nomNourriture) {
        for (Objet obj : sac.getObjets()) {
            if (nomNourriture.equals(obj.getNom())&& (obj instanceof Nourriture)) {
                this.consommer((Nourriture) obj);
                return true;
            }
        }
        return false;
    }

    /**
     * Vérifie si le joueur possède la clé pour la porte p et l'utilise dans ce cas, sinon renvoie faux
     * @param p {@code Porte}
     * @return {@code boolean}
     */
    public boolean utiliserCle(Porte p) {
        for (Objet o : sac.getObjets()) {
            if (o instanceof Cle && ((Cle) o).ouvre(p)) {
                sac.retirer(o);
                p.ouvrir();
                return true;
            }
        }
        return false;
    }

    /**
     * Vérifie si le joueur peut bien se déplacer dans la direction d, il le fait se déplacer et renvoie true dans ce cas.
     * Renvoie false sinon
     * @param d {@code Direction}
     * @return {@code boolean}
     */
    public boolean seDeplacer(Direction d) {
        Position actuelle = getPosition();
        if(d==Direction.HAUT || d==Direction.BAS){
            for(Porte porte : salleActuelle.getPortes(d)){
                Position depart =porte.getPosition(salleActuelle);

                if(depart==null || !actuelle.equals(depart)){
                    continue;
                }
                if(porte.estVerrouillee())return false;
                Salle destination =porte.autreCote(salleActuelle);

                if(destination==null)return false;

                Position arrivee =porte.getPosition(destination);

                if(arrivee==null || destination.getTypeCase(arrivee.get_x(), arrivee.get_y())==TypeCase.MUR){
                    return false;
                }
                if (destination.getMonstre(arrivee) != null) {
                     return false;
                }

                // Collision avec un personnage secondaire
                for (PersonnageSecondaire perso :
                        destination.getPersonnages()) {

                    if (arrivee.equals(perso.getPosition())) {
                        return false;
                    }
                }

                // Changer d'étage
                salleActuelle = destination;
                setPosition(arrivee);
                return true;
            }

                return false;
            }
        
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

                if(destination.getMonstre(arrivee)!=null){
                    return false;
                }

                for(PersonnageSecondaire perso: destination.getPersonnages()){
                    if(arrivee.equals(perso.getPosition())){
                        return false;
                    }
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

    /**
     * Ajoute un personnage secondaire au groupe
     * @param p {@code PersonnageSecondaire}
     */
    public void ajouterCompagnon(PersonnageSecondaire p) {
        if(p==null||!p.estVivant()||groupe.contains(p)) return;
        groupe.add(p);
    }

    /**
     * Vérifie si le joueur possède le trésor
     * @return {@code boolean}
     */
    public boolean possedeTresor() { return possedeTresor; }

    /**
     * Renvoie la salle actuelle dans laquelle se situe le joueur
     * @return {@code Salle}
     */
    public Salle getSalleActuelle() {
        return salleActuelle;
    }

    /**
     * Renvoie le sac du joueur
     * @return {@code Sac}
     */
    public Sac getSac(){
        return this.sac;
    }

    /**
     * Fais équiper une arme de son sac à dos au joueur, vérifie qu'il possède bien cette arme
     * @param nomArme {@code String}
     * @return {@code boolean}
     */
    public boolean equiper(String nomArme) {
        for (Arme arme : sac.getArmes()) {
            if (nomArme.equals(arme.getNom())) {
                super.setArmeEquipee(arme);
                return true;
            }
        }
        return false;
    }
    /**
     * Dépose un objet du sac dans la salle actuelle.
     * @param o Objet à déposer
     * @return true si l'objet a été déposé, false sinon
     */
    public boolean deposerObjet(Objet o) {
        if (o == null || salleActuelle == null) {
            return false;
        }

        if (!sac.getObjets().contains(o)) {
            return false;
        }

        if (!sac.retirer(o)) {
            return false;
        }
        if (o == this.getArmeEquipee()) {
            this.setArmeEquipee(new Arme());
        }

        salleActuelle.ajouterObjet(o, this.getPosition());

        if (o instanceof Tresor) {
            this.possedeTresor = false;
        }

        return true;
    }

}