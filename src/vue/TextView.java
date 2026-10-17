package vue;

import combat.ResultatCombat;
import java.util.List;
import java.util.Scanner;
import objet.Objet;
import personnage.*;
import salle.*;
import util.Configuration;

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
    public void afficherSalle(Salle s,Joueur j) {
        System.out.println("===== SALLE =====");

        System.out.println("Nom : " + s.getNom());
        System.out.println("Description : " + s.getDescription());

        System.out.println("--- Objets ---");

        if (s.getObjetsAuSol().isEmpty()) {
            System.out.println("Aucun objet");
        } else {
            for (ObjetAuSol element : s.getObjetsAuSol()) {
                Objet objet = element.getObjet();
                Position position = element.getPosition();

                System.out.println(
                    "- " + objet.getNom()
                    + " : (" + position.get_x()
                    + ", " + position.get_y() + ")"
                );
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
        Position p = j.getPosition();

        System.out.println(
            "Position : (" + p.get_x()
            + ", " + p.get_y() + ")"
        );

        System.out.println("PV : " + j.getPointsVie() + "/" + Configuration.getPvJoueur());
        List<PersonnageSecondaire> groupe = j.getGroupe();
        System.out.println("Personnage secondaire : ");
        for(PersonnageSecondaire g:groupe){
            System.out.println("- "+g.getNom());
        }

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
    
    private void afficherCarte(Salle s, Joueur j) {

        System.out.println("===== CARTE =====");

        for (int y = 0; y < s.getHauteur(); y++) {

            for (int x = 0; x < s.getLargeur(); x++) {

                Position p = new Position(x, y);

                if (j.getPosition().equals(p)) {
                    System.out.print("J");
                }
                else if (s.getMonstre(p) != null) {
                    System.out.print("M");
                }
                else if (s.getObjet(p) != null) {
                    System.out.print("O");
                }
                else if (s.getTypeCase(x, y) == TypeCase.MUR) {
                    System.out.print("#");
                }
                else {
                    System.out.print(".");
                }
            }

            System.out.println();
        }

        System.out.println("=================");
    }

    }   
