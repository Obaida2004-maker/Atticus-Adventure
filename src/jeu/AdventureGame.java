package jeu;

import combat.ResultatCombat;
import combat.StrategieCombat;
import objet.Nourriture;
import objet.Objet;
import personnage.Joueur;
import personnage.Monstre;
import salle.Maison;
import salle.Porte;
import salle.Salle;
import util.Configuration;
import util.Direction;
import util.EtatJeu;

public class AdventureGame{
    private Maison maison;
    private Joueur joueur;
    private Configuration configuration;
    private StrategieCombat strategieCombat;
    private EtatJeu etat;
    public AdventureGame(Maison maison , Joueur joueur,
                         Configuration configuration, StrategieCombat strategieCombat){
        this.maison=maison;
        this.joueur=joueur;
        this.configuration=configuration;
        this.strategieCombat=strategieCombat;
        this.etat=EtatJeu.EN_COURS;
       }
       public Joueur getJoueur() {
            return joueur;
        }
       public void commencer(){
          this.etat = EtatJeu.EN_COURS;
          //c'est à l'initialisation de joueur qu'il faut set sa salle de départ, les changements de salle suivant seront gérés dans la classe Joueur directement en fonction des déplacements
          this.joueur.setSalleActuelle(maison.getSalleDepart());
       }

       public boolean deplacer(Direction d){
        if(this.etat != EtatJeu.EN_COURS) return false;
        boolean success = this.joueur.seDeplacer(d);
        if (success) verifierVictoire();
    
        return success;
       }

       public boolean ramasser(Objet o) {

            if (etat != EtatJeu.EN_COURS || o == null) {
                return false;
            }

            Salle salle = joueur.getSalleActuelle();

            if (!salle.getObjets().contains(o)) {
                return false;
            }

            if (!(joueur.ramasserObjet(o))) {
                return false;
            }

            salle.retirerObjet(o);
            verifierVictoire();

            return true;
        }
       public ResultatCombat combattre(Monstre m){
            if(etat!=EtatJeu.EN_COURS){
                throw new IllegalStateException("JEU EST TERMINE!!");

            }
            Salle salle = joueur.getSalleActuelle();

            if (m == null || !salle.getMonstres().contains(m)
                    || !m.estVivant()) {
                throw new IllegalArgumentException("Monstre invalide");
            }

            ResultatCombat res = strategieCombat.combattre(this.joueur,m,this.joueur.getSalleActuelle().getPersonnagesSec());
            verifierVictoire();
            return res;
        
       }
       public void consommer(Nourriture n){
            if(this.etat!=EtatJeu.EN_COURS){
                throw new IllegalStateException("JEU EST TERMINE!!");
            }
            // cette vérification est faite dans la classe Sac déjà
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
            if (joueur.possedeTresor() && maison.estSortie(joueur.getSalleActuelle())) {
                etat = EtatJeu.VICTOIRE;
                return true;
            }
            return false;
        }

       public boolean estTermine(){
            return etat == EtatJeu.VICTOIRE || etat == EtatJeu.DEFAITE;
        }
        



}