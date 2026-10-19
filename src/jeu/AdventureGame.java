package jeu;

import combat.EtatCombat;
import combat.ResultatCombat;
import combat.StrategieCombat;
import java.util.ArrayList;
import java.util.List;
import objet.Nourriture;
import objet.Objet;
import personnage.Joueur;
import personnage.Monstre;
import personnage.PersonnageSecondaire;
import salle.Maison;
import salle.Porte;
import salle.Position;
import salle.Salle;
import util.Configuration;
import util.Direction;
import util.EtatJeu;

/**
 * coordonne les pricipales actions d'une partie du jeu d'aventure
 * 
 * <p>cette class contient la maison,joueur,la strategie de joueur
 * et l'etat de la partie. Elle verifie les conditions necessaires avant 
 * les deplacements , combats,recrutements et interactions avec les objets.</p>
 * 
 * <p> Un combat reste associé au meme monstre tant qu'il n'est pas
 * terminé ou que le joueur n'a pas fui.</p> 
 */


public class AdventureGame{
    private Maison maison;
    private Joueur joueur;
    private Configuration configuration;
    private StrategieCombat strategieCombat;
    private EtatJeu etat;
    private Monstre monstreEnCombat;

    /**
     * Initialise une partie en cours, sans combat actif.
     *
     * @param maison maison dans laquelle se déroule l'aventure
     * @param joueur personnage principal déjà créé
     * @param configuration paramètres de configuration de la partie
     * @param strategieCombat stratégie utilisée lors des affrontements
     */
    public AdventureGame(Maison maison , Joueur joueur,
                         Configuration configuration, StrategieCombat strategieCombat){
        this.maison=maison;
        this.joueur=joueur;
        this.configuration=configuration;
        this.strategieCombat=strategieCombat;
        this.etat=EtatJeu.EN_COURS;
        this.monstreEnCombat=null;
    }

    /**@return le personnage principal de la partie */
    public Joueur getJoueur() {
            return joueur;
    }

    /** @return le monstre que le joueur combat actuellement, ou {@code null} hors combat */
    public Monstre getMonstreEnCombat(){
            
            return this.monstreEnCombat;
    }

    /**
     * Remet l'état de la partie à {EtatJeu#EN_COURS} et annule
     * le combat actif. Cette méthode ne recrée ni le joueur ni la maison.
     */
    public void commencer(){
          this.etat = EtatJeu.EN_COURS;
          this.monstreEnCombat=null;
          this.joueur.setPosition(maison.getPositionDepart());

    }
    /**
        * Tente de déplacer le joueur dans la direction donnée.
        *
        * <p>Le déplacement est interdit si la partie n'est plus en cours
        * ou si un combat est actif. Après un déplacement réussi, les
        * conditions de victoire sont vérifiées.</p>
        *
        * @param d direction demandée
        * @return {@code true} si le déplacement a réussi, {@code false} sinon
        */
    public boolean deplacer(Direction d){
        if(this.etat != EtatJeu.EN_COURS) return false;
        if(this.monstreEnCombat!=null) return false;
        boolean success = this.joueur.seDeplacer(d);
        if (success) verifierVictoire();
    
        return success;
    }

    /**
        * Tente de ramasser un objet présent dans la salle actuelle.
        *
        * <p>L'objet doit être non nul, appartenir à la salle et être à
        * une distance maximale de une case du joueur. Le jeu doit être
        * en cours et aucun combat ne doit être actif. Le sac et le joueur
        * décident ensuite si le ramassage est possible.</p>
        *
        * @param o objet à ramasser
        * @return {@code true} si l'objet a été ramassé, {@code false} sinon
        */
    public boolean ramasser(Objet o) {
        if (etat != EtatJeu.EN_COURS || o == null || this.monstreEnCombat!=null) {
            return false;
        }

        Salle salle = joueur.getSalleActuelle();

        if (salle==null || !salle.getObjets().contains(o)) {
            return false;
        }

        Position p_j=joueur.getPosition();
        Position p_o=o.getPosition();

        if(p_j==null||p_o==null||p_j.distance(p_o)>1){
            return false;
        }
        if (!(joueur.ramasserObjet(o))) {
            return false;
        }
        verifierVictoire();
        return true;
    }

    /**
        * Exécute une étape de combat contre un monstre de la salle.
        *
        * <p>Au premier appel, le monstre doit être vivant et situé à
        * exactement une case du joueur. Les appels suivants peuvent
        * poursuivre le même combat. Le monstre actif est libéré en cas
        * de victoire ou de défaite du combat, puis l'état du jeu est vérifié.</p>
        *
        * @param m monstre à attaquer ou combat à poursuivre
        * @return résultat de cette étape de combat (victoire, défaite ou en cours)
        * @throws IllegalArgumentException si le monstre est nul, absent de la
        *         salle ou déjà mort au début de l'affrontement
        * @throws IllegalStateException si la partie est terminée, si un autre
        *         combat est actif ou si le monstre est trop éloigné au départ
        */
    public ResultatCombat combattre(Monstre m){
            if(etat!=EtatJeu.EN_COURS){
                throw new IllegalStateException("JEU EST TERMINE!!");

            }
             if (monstreEnCombat != null && monstreEnCombat != m) {
                    throw new IllegalStateException("Vous êtes déjà en combat contre un autre monstre !");
            }

            boolean combatDejaCommence = (monstreEnCombat == m);
            if(m==null){
                 throw new IllegalArgumentException("Monstre invalide");
            }

            if(!combatDejaCommence){
                Salle salle = joueur.getSalleActuelle();
                if (!salle.getMonstres().contains(m)
                    || !m.estVivant()) {
                throw new IllegalArgumentException("Monstre invalide");
                }

                Position p_j=this.joueur.getPosition();
                Position p_m=m.getPosition();

                if(p_j.distance(p_m)!=1 ){
                    throw new  IllegalStateException("attaque refusée");
                }

            
                monstreEnCombat = m;
             

            }


            //récupérer le résultat de la phase de combat
            ResultatCombat res = strategieCombat.combattre(this.joueur,m,this.joueur.getGroupe());
            EtatCombat etatCombat = res.getEtatCombat();
            if(!m.estVivant()){
                joueur.getSalleActuelle().retirerMonstre(m);
            }

            //appliquer le résultat de la phase de combat au groupe du Joueur et au joueur
             this.getJoueur().getGroupe().removeIf(p->!p.estVivant());
            

            //mettre à jour les informations de la salle dûe au combat
            if(etatCombat==EtatCombat.VICTOIRE || etatCombat==EtatCombat.DEFAITE) {
                this.monstreEnCombat=null;

            } 
            verifierVictoire();
            return res;
        
    }

    public boolean recruter(PersonnageSecondaire p){
        
        if(this.etat!=EtatJeu.EN_COURS || p==null || !p.estVivant() || this.monstreEnCombat!=null) return false;
        Salle salle=this.joueur.getSalleActuelle();
        if(salle==null || !salle.getPersonnages().contains(p)
        || this.joueur.getGroupe().contains(p)) return false;
        
        Position p_j=this.joueur.getPosition();
        Position p_p=p.getPosition();
        if(p_p==null || p_j==null || p_j.distance(p_p)!=1) return false;
         

        if(!salle.retirerPersonnage(p))return false;
        this.joueur.ajouterCompagnon(p);

        if(!this.joueur.getGroupe().contains(p)){
            return false;
        }
        
        

        return true;
    }

    public void consommer(Nourriture n){
            if(this.etat!=EtatJeu.EN_COURS){
                throw new IllegalStateException("JEU EST TERMINE!!");
            }
            // cette vérification est faite dans la classe Sac déjà
            if( monstreEnCombat!=null){
                throw new IllegalStateException("Le joueur est en attaque , il ne peut pas consommer");
            }
            if(n==null || !joueur.getSac().contient(n)){
                return;
            }

            joueur.consommer(n);
    }
    public boolean ouvrirPorte(Direction d){
         if(etat!=EtatJeu.EN_COURS || monstreEnCombat!=null){
                return false;
            }

            Porte porte=joueur.getSalleActuelle().getPorte(d,joueur.getPosition());

            if(porte==null){
                return false;
            }

            Position p_p=porte.getPosition(joueur.getSalleActuelle());
            Position p_j=this.joueur.getPosition();

            if(p_p.distance(p_j)>1){
                return false;
            }

            if(!porte.estVerrouillee()){
                return true;
            }

            return joueur.utiliserCle(porte);

    }

    /**
        * Vérifie et met à jour l'état de la partie.
        *
        * <p>La mort du joueur entraîne une défaite. Pour gagner, le joueur
        * doit être vivant, posséder le trésor et atteindre la position de
        * sortie de la maison. Un état final déjà établi est conservé.</p>
        *
        * @return {@code true} uniquement si la partie est en victoire
        */
    public boolean verifierVictoire() {
            if (etat == EtatJeu.VICTOIRE) return true;

            if (etat == EtatJeu.DEFAITE) return false;

            if (!joueur.estVivant()) {
                etat = EtatJeu.DEFAITE;
                return false;
            }
            // il faut que le joueur atteint la porte de sortie et sortir pour quil gagne 
            if (joueur.possedeTresor() && maison.estSortie(joueur.getSalleActuelle()) && joueur.getPosition().equals(maison.getPositionSortie()))  {
                etat = EtatJeu.VICTOIRE;
                return true;
            }
            return false;
    }

    /**
         * Tente de quitter un combat en se déplaçant.
         *
         * <p>La fuite demande un combat actif, une partie en cours et une
         * direction cardinale. L'intention du code est d'éloigner le joueur
         * du monstre avant d'annuler le combat. 
         * @param d direction de fuite demandée
         * @return {@code true} si la fuite est effectuée ; {@code false} sinon
         */
    public boolean fuir(Direction d){
            if(this.etat!=EtatJeu.EN_COURS || this.monstreEnCombat==null){
                return false;
            }

            if (d==null || (d!=Direction.NORD && d!=Direction.SUD && d!=Direction.EST && d!=Direction.OUEST)) {
                return false;
                
            }

            Position positionActuelle=this.joueur.getPosition();

            Position nouvellePosition=positionActuelle.deplacer(d);

            if(monstreEnCombat.estVivant()){

                Position positionMonstre=monstreEnCombat.getPosition();

                int ancienneDistance=positionActuelle.distance(positionMonstre);
                int nouvelleDistance=nouvellePosition.distance(positionMonstre);
                if(nouvelleDistance<=ancienneDistance){
                    return false;
                }
            }

                if(!joueur.seDeplacer(d)){
                    return false;
                }

                monstreEnCombat=null;
                verifierVictoire();
                return true;
    }

    /**
     * Indique si la partie a atteint un état final
     * @return {@code true} si la partie est gagnée ou perdu
     */
    public boolean estTermine(){
            return etat == EtatJeu.VICTOIRE || etat == EtatJeu.DEFAITE;
    }

    /**
     * Retourne la liste des objets directement autour du joueur
     * @return {@code List<Objet>}
     */
    public List<Objet> getObjetAlentours() {
        List<Objet> objetsAutour =new ArrayList<>();
        for (Objet obj : this.getJoueur().getSalleActuelle().getObjets()) {
            int distance_x = Math.abs(obj.getPosition().get_x() - this.joueur.getPosition().get_x());
            int distance_y = Math.abs(obj.getPosition().get_y() - this.joueur.getPosition().get_y());
            if ((distance_y + distance_x) <= 1) {
                objetsAutour.add(obj);
            }
        }
        return objetsAutour;
    }

    /**
     * Retourne la liste des Monstres directement autour du joueur
     * @return {@code List<Monstre>}
     */
    public List<Monstre> getMonstresAlentours() {
        List<Monstre> monstresAutour = new ArrayList<>();
        for (Monstre monstre : this.getJoueur().getSalleActuelle().getMonstres()) {
            int distance_x = Math.abs(monstre.getPosition().get_x() - this.joueur.getPosition().get_x());
            int distance_y = Math.abs(monstre.getPosition().get_y() - this.joueur.getPosition().get_y());
            if ((distance_y + distance_x) <= 1) {
                monstresAutour.add(monstre);
            }
        }
        return monstresAutour;
    }

    /**
     * Retourne la liste des Personnages secondaires directement autour du joueur
     * @return {@code List<PersonnageSecondaire>}
     */
    public List<PersonnageSecondaire> getPersonnagesSecondairesAlentours() {
        List<PersonnageSecondaire> personnageSecondairesAutour = new ArrayList<>();
        for (PersonnageSecondaire perso : this.getJoueur().getSalleActuelle().getPersonnages()) {
            int distance_x = Math.abs(perso.getPosition().get_x() - this.joueur.getPosition().get_x());
            int distance_y = Math.abs(perso.getPosition().get_y() - this.joueur.getPosition().get_y());
            if ((distance_y + distance_x) <= 1) {
                personnageSecondairesAutour.add(perso);
            }
        }
        return personnageSecondairesAutour;
    }

    /**
     * Retourne la liste des portes directement autour du joueur
     * @return {@code List<Portes>}
     */
    public List<Porte> getPorteAlentours() {
        List<Porte> porteAutour = new ArrayList<>();
        for (Porte porte : this.getJoueur().getSalleActuelle().getPortes().values()) {
            int distance_x = Math.abs(porte.getPosition().get_x() - this.joueur.getPosition().get_x());
            int distance_y = Math.abs(porte.getPosition().get_y() - this.joueur.getPosition().get_y());
            if ((distance_y + distance_x) <= 1) {
                porteAutour.add(porte);
            }
        }
        return porteAutour;
    }





}