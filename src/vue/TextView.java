package vue;

import combat.ResultatCombat;
import objet.Objet;
import personnage.Joueur;
import personnage.Monstre;
import salle.Salle;

import java.util.Scanner;

public class TextView implements Gameview{
    private Scanner scanner;
     public TextView() {
        this.scanner = new Scanner(System.in);
    }
    @Override
    public void afficherMessage(String message){
        System.out.println(message);
    }
    @Override
    public void afficherSalle(Salle s) {
        System.out.println("===== SALLE =====");

        System.out.println("Nom : " + s.getNom());
        System.out.println("Description : " + s.getDescription());

        System.out.println("--- Objets ---");

        if (s.getObjets().isEmpty()) {
            System.out.println("Aucun objet");
        } else {
            for (Objet o : s.getObjets()) {
                System.out.println("- " + o.getNom());
            }
        }

        System.out.println("--- Monstres ---");

        if (s.getMonstres().isEmpty()) {
            System.out.println("Aucun monstre");
        } else {
            for (Monstre m : s.getMonstres()) {
                System.out.println("- " + m.getNom());
            }
        }

        System.out.println("=================");
    }
    @Override
    public void afficherJoueur(Joueur j){
        System.out.println("====== Joueur ======");
        System.out.println("NOM : "+ j.getNom());
        //pour les points de vies max, il vaut mieux les recups dans la class static configuration
        System.out.println("PV : " + j.getPointsVie() + "/" + j.getPointsVieMax());
        if(j.getArmeEquipee()!=null){
            System.out.println("Arme : "+j.getArmeEquipee().getNom());
        }else{
            System.out.println("Arme : aucune");
        }
        System.out.println("Trésor : " + (j.possedeTresor() ? "Oui" : "Non"));

        System.out.println("==================");
    }
    @Override
    public void afficherCombat(ResultatCombat r){
         if (r.estVictoire()) {
            System.out.println("Combat gagné !");
        } else {
            System.out.println("Combat perdu !");
        }

        System.out.println(
            "Ennemis tués : " + r.getEnnemisTues()
        );
    }
    @Override
    public String lireCommande(){
        System.out.print("> ");
        return scanner.nextLine().trim();
    }

}   
