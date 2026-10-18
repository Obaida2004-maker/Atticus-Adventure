import chargement.CarteInvalideException;
import chargement.ChargeurMaisonTexte;
import combat.CombatTourParTour;
import combat.StrategieCombat;
import jeu.AdventureGame;
import org.w3c.dom.Text;
import personnage.Joueur;
import salle.Maison;
import salle.Salle;
import util.Configuration;
import util.Direction;
import util.EtatVue;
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


        EtatVue etatVue = EtatVue.SALLE;
        while (!adventureGame.estTermine()) {
            String requete = view.lireCommande();
            String premierMembre = requete.split("")[0];
            //s'assure qu'il y a bien qu'un seul espace dans chaque commande
            String secondMembre = requete.split("")[1];

            if (etatVue == EtatVue.SAC) {
                view.afficherSac(adventureGame.getJoueur());
                switch (premierMembre) {
                    case "fermer":
                        etatVue = EtatVue.SALLE;
                    case "équiper":
                        if (!adventureGame.getJoueur().equiper(secondMembre)) {
                            view.afficherMessage("Arme non possédée");
                    }
                    case "consommer":
                        if (!adventureGame.getJoueur().consommer(secondMembre)) {
                            view.afficherMessage("Nourriture non possédée");
                        };
                }
            } else if (etatVue == EtatVue.COMBAT) {

            } else {
                view.afficherSalle(adventureGame.getJoueur().getSalleActuelle(), adventureGame.getJoueur());
                switch (requete) {
                    case "q":
                        adventureGame.deplacer(Direction.EST);
                    case "z":
                        adventureGame.deplacer(Direction.NORD);
                    case "d":
                        adventureGame.deplacer(Direction.OUEST);
                    case "s":
                        adventureGame.deplacer(Direction.SUD);
                    case "sac":
                        etatVue = EtatVue.SALLE;
                    case "recruter":
                    default:
                        break;
                }
            }
        if (adventureGame.verifierVictoire()) {
            view.afficherMessage("Vous avez gagné !");
        } else {
            view.afficherMessage("Vous avez perdu !");
        }
    }





    }
}