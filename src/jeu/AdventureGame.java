package jeu;

import combat.ResultatCombat;
import combat.StrategieCombat;
import combat.EtatCombat;
import objet.Nourriture;
import objet.Objet;
import personnage.Joueur;
import personnage.Monstre;
import personnage.PersonnageSecondaire;
import salle.Maison;
import salle.Porte;
import salle.Salle;
import salle.Position;
import util.Configuration;
import util.Direction;
import util.EtatJeu;

public class AdventureGame{
    private Maison maison;
    private Joueur joueur;
    private Configuration configuration;
    private StrategieCombat strategieCombat;
    private EtatJeu etat;
    private Monstre monstreEnCombat;

    
    public AdventureGame(Maison maison , Joueur joueur,
                         Configuration configuration, StrategieCombat strategieCombat){
        this.maison=maison;
        this.joueur=joueur;
        this.configuration=configuration;
        this.strategieCombat=strategieCombat;
        this.etat=EtatJeu.EN_COURS;
        this.monstreEnCombat=null;
       }
       public Joueur getJoueur() {
            return joueur;
        }
        
        public Monstre getMonstreEnCombat(){
            return this.monstreEnCombat;
        }

       public void commencer(){
          this.etat = EtatJeu.EN_COURS;
          // salle de depart initialisé dans la classe joueur 
          this.monstreEnCombat=null;
       }

       public boolean deplacer(Direction d){
        if(this.etat != EtatJeu.EN_COURS) return false;
        if(this.monstreEnCombat!=null) return false;
        boolean success = this.joueur.seDeplacer(d);
        if (success) verifierVictoire();
    
        return success;
       }

       public boolean ramasser(Objet o) {

            if (etat != EtatJeu.EN_COURS || o == null || this.monstreEnCombat!=null) {
                return false;
            }

            Salle salle = joueur.getSalleActuelle();

            if (!salle.getObjets().contains(o)) {
                return false;
            }

            Position p_j=joueur.getPosition();
            Position p_o=o.getPosition();

            if(p_j.distance(p_o)>1){
                return false;
            }

            if (!(joueur.ramasserObjet(o))) {
                return false;
            }
            verifierVictoire();

            return true;
        }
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

            
            ResultatCombat res = strategieCombat.combattre(this.joueur,m,this.joueur.getGroupe());
            EtatCombat etatCombat=res.getEtatCombat();

            if(etatCombat==EtatCombat.VICTOIRE||etatCombat==EtatCombat.DEFAITE) this.monstreEnCombat=null;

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
         

        this.joueur.ajouterCompagnon(p);

        if(!this.joueur.getGroupe().contains(p)){
            return false;
        }
        
        salle.retirerPersonnage(p);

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
         if(etat!=EtatJeu.EN_COURS){
                return false;
            }

            Porte porte=joueur.getSalleActuelle().getPorte(d);

            if(porte==null){
                return false;
            }

            Position p_p=porte.getPosition();
            Position p_j=this.joueur.getPosition();

            if(p_p.distance(p_j)>1){
                return false;
            }

            if(!porte.estVerrouillee()){
                return true;
            }

            return joueur.utiliserCle(porte);

       }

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

                if(nouvellePosition<=ancienneDistance){
                    return false;
                }
            }

                if(!joueur.seDeplacer(d)){
                    return false;
                }

                monstreEnCombat=null;

                return true;
        }

       public boolean estTermine(){
            return etat == EtatJeu.VICTOIRE || etat == EtatJeu.DEFAITE;
        }
        



}