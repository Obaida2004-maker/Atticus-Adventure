import chargement.CarteInvalideException;
import chargement.ChargeurMaisonTexte;
import combat.CombatTourParTour;
import combat.StrategieCombat;
import jeu.AdventureGame;
import org.w3c.dom.Text;
import personnage.Joueur;
import salle.Maison;
import util.Configuration;
import vue.Gameview;
import vue.TextView;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

class Main {
    public static void main(String[] args) {

        //initialisation des objets principaux nécessaires
        Gameview view = new TextView();
        Configuration config = new Configuration(20, 10, 10, 5, 2, 0.8);


        //parcourir le dossier contenant les maisons pour réaliser un dictionnaire des chemins des maisons.
        File dir = new File("maisons.dir");
        Map<String, String> cheminsMaisons = new HashMap<>();
        for (File file : dir.listFiles()) {
            cheminsMaisons.put(file.getName().split("\\.")[0], file.getAbsolutePath());
        }

        //Lister les maisons disponibles à l'utilisateur
        Scanner saisieUtilisateur = new Scanner(System.in);
        System.out.println("");
        for (String nom : cheminsMaisons.keySet()) {
            System.out.println(nom);
        }
        System.out.println();
        String nomMaison = "";

        //Demander à l'utilisateur de sélectionner une maison & chargement dès la séléction
        Maison maison = null;
        while (nomMaison.isEmpty() || maison == null) {
            System.out.println("Entrer le nom de la maison choisie :");
            try {
                nomMaison = saisieUtilisateur.next();
                ChargeurMaisonTexte chargeurMaison = new ChargeurMaisonTexte(cheminsMaisons.get(nomMaison));
                maison = chargeurMaison.charger(cheminsMaisons.get(nomMaison));
            } catch (CarteInvalideException e) {
                System.out.println(e.getMessage());
            } catch (Exception e) {
                System.out.println("saisie incorrecte");
            }
        }

        //création des différents Object java pour la méthode de commencer de AdventureGame
        //initialisation du perso
        Joueur joueur = new Joueur(maison.getSalleDepart());
        CombatTourParTour strategieCombat = new CombatTourParTour();
        AdventureGame adventureGame = new AdventureGame(maison, joueur, config, strategieCombat);
        adventureGame.commencer();

        while (!adventureGame.estTermine()) {

        }
        if (adventureGame.verifierVictoire()) {
            view.afficherMessage("Vous avez gagné !");
        } else {
            view.afficherMessage("Vous avez perdu !");
        }





    }
}