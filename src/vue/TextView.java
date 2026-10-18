package vue;

import combat.ResultatCombat;
import java.util.List;
import java.util.Scanner;
import objet.Objet;
import personnage.*;
import salle.*;
import util.Configuration;


/**
 * Vue textuelle du jeu d'aventure, utilisant la console.
 * <p>Elle affiche les informations d'une salle, du joueur et des combats,
 * et récupère les commandes saisies sur l'entrée standard. Elle ne décide
 * pas si les actions demandées sont autorisées.</p>
 */
public class TextView implements Gameview{
    private Scanner scanner;
     public TextView() {
        this.scanner = new Scanner(System.in);
    }
    @Override
     /**
     * Affiche un message sur la console.
     *
     * @param message message à afficher
     */
    public void afficherMessage(String message){
        System.out.println(message);
    }
    @Override
    /**
     * Affiche le nom, la description, les objets et les monstres d'une salle.
     *
     * @param s salle à décrire
     * @param j joueur courant (non utilisé par cet affichage)
     */
    public void afficherSalle(Salle s,Joueur j) {
        System.out.println("===== SALLE =====");
        afficherCarte(s,j);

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
    /**
     * Affiche l'état du joueur : nom, position, points de vie, compagnons,
     * arme équipée et possession du trésor.
     *
     * @param j joueur dont l'état doit être affiché
     */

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
        System.out.println("Sac : ");
        for (Objet elem : j.getSac().getObjets()) {
            System.out.println("-"+elem.getNom());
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
     /**
     * Affiche un bilan simplifié du combat et le nombre d'ennemis tués.
     *
     * <p>Dans l'implémentation actuelle, tout résultat autre qu'une victoire
     * est affiché comme un combat perdu, y compris un combat encore en cours.</p>
     *
     * @param r résultat de l'étape de combat
     */
    public void afficherCombat(ResultatCombat r){
         if (r.estVictoire()) {
            System.out.println("Combat gagné !");
        } else {
            System.out.println("Combat perdu !");
        }

        System.out.println(
            "Ennemis tués : " + r.getEnnemiTue()
        );
    }
    @Override
    /**
     * Invite l'utilisateur à saisir une commande sur la console.
     *
     * @return ligne saisie, sans espaces en début ni en fin
     */
    public String lireCommande(){
        System.out.print("> ");
        return scanner.nextLine().trim();
    }
     /**
     * Affiche une représentation de la salle case par case.
     *
     * <p>Les symboles sont {@code J} (joueur), {@code M} (monstre),
     * {@code O} (objet), {@code #} (mur) et {@code .} (autre case).
     * Lorsque plusieurs éléments occupent une même case, l'ordre de test
     * dans la méthode détermine le symbole affiché.</p>
     *
     * @param s salle dont la carte doit être affichée
     * @param j joueur dont la position doit apparaître sur la carte
     */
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

    @Override
    public void afficherSac(Joueur j) {
        if (j.getSac().getObjets().isEmpty()) {
            this.afficherMessage("Votre sac est vide !");
            return;
        }

        this.afficherMessage("====== INVENTAIRE ======");

        for (Objet objet : j.getSac().getObjets()) {
            this.afficherMessage("- " + objet.getNom());
        }

        this.afficherMessage("========================");
    }
}
