package combat;

import java.util.ArrayList;
import java.util.List;
import personnage.Joueur;
import personnage.Monstre;
import personnage.Personnage;
import personnage.PersonnageSecondaire;

public class CombatTourParTour implements StrategieCombat {

    private EtatCombat etatCombat;

    private int compter_Enemies_vivant(Monstre m, List<PersonnageSecondaire> groupe){
        int nbr_total=0;
        if(m.estVivant()){
            nbr_total++;
        }

        for(PersonnageSecondaire elem : groupe){
            if(elem.estVivant() && !elem.estAllie()){
                nbr_total++;
            }
        }

        return nbr_total;

    }

    private int compter_Alliees_vivant(List<PersonnageSecondaire> groupe){
        int nbr_total=0;
        for(PersonnageSecondaire elem : groupe){
            if(elem.estVivant() && elem.estAllie()){
                nbr_total++;
            }
        }

        return nbr_total;

    }


    private Personnage choisirEnemies(Monstre m
        , List<PersonnageSecondaire> groupe){
            if(m.estVivant()){
            return m;
        }

        for(PersonnageSecondaire elem : groupe){
            if(elem.estVivant() && !elem.estAllie()){
                return elem;
            }
        }

        return null;

        }

    @Override 
    public  ResultatCombat combattre(   Joueur j, Monstre m
        , List<PersonnageSecondaire> groupe){

            
            
            int ennemisTues=0;
            int alliesMorts=0;
            int degatsSubis=0;

            for (PersonnageSecondaire elem : groupe) {
                if(elem.estVivant() && !elem.estRevele()){
                    elem.revelerCamp();
                }
            }

            

            int nbr_alliee_avant=compter_Alliees_vivant(groupe);
            int nbr_ennemies_avant=compter_Enemies_vivant(m,groupe);

           

           
            if(j.estVivant()&&nbr_ennemies_avant>0){
                Personnage qui_attaquer=choisirEnemies(m,groupe);


                // le joueur attque 
                if(qui_attaquer != null){
                     j.attaquer(qui_attaquer);

                }
               

                // les allier attaque 
                for (PersonnageSecondaire elem : groupe) {
                if (elem.estVivant() && elem.estAllie()) {

                    qui_attaquer = choisirEnemies(m, groupe);

                    if (qui_attaquer != null) {
                        elem.attaquer(qui_attaquer);
                    }
                }
            }

            // Les traîtres attaquent le joueur
            for (PersonnageSecondaire elem : groupe) {
                if (elem.estVivant()
                    && !elem.estAllie()
                    && j.estVivant()) {

                    int pvAvant = j.getPointsVie();

                    elem.attaquer(j);

                    degatsSubis += Math.max(
                        0, pvAvant - j.getPointsVie()
                    );
                }
            }

            if(m.estVivant() &&j.estVivant()){
                List<Personnage> alliees_vivant=new ArrayList<>();

                alliees_vivant.add(j);

                for(PersonnageSecondaire elem : groupe){
                    if(elem.estAllie() && elem.estVivant()){
                        alliees_vivant.add(elem);
                    }
                }

                Personnage p=m.choisirCible(alliees_vivant);

                

                if (p != null) {
                    int pvAvant = j.getPointsVie();

                    m.attaquer(p);

                    if (p == j) {
                        degatsSubis += Math.max(
                            0, pvAvant - j.getPointsVie()
                        );
                    }
                }

            }

            }else{
                throw new IllegalStateException("Combat impossible : joueur mort ou aucun ennemi vivant.");
            }
            

                

        

        boolean joueurVivant=j.estVivant();
        
        if(!joueurVivant){
            this.etatCombat=EtatCombat.DEFAITE;
        }else{
            if(compter_Enemies_vivant(m, groupe)==0){
                this.etatCombat=EtatCombat.VICTOIRE;
            }else{
                this.etatCombat=EtatCombat.EN_COURS;
            }
        }

        ennemisTues= nbr_ennemies_avant - compter_Enemies_vivant(m, groupe);

        alliesMorts=nbr_alliee_avant-compter_Alliees_vivant(groupe);




        return new ResultatCombat(this.etatCombat, joueurVivant, ennemisTues, alliesMorts, degatsSubis);


        }
}
