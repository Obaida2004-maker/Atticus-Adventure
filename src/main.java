import chargement.CarteInvalideException;
import chargement.ChargeurMaisonTexte;
import combat.CombatTourParTour;
import combat.EtatCombat;
import combat.ResultatCombat;
import combat.StrategieCombat;
import controleur.GameController;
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
import java.lang.reflect.Array;
import java.util.HashMap;
import java.util.List;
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

        //Demander à l'utilisateur de sélectionner une maison & chargement de la séléction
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

        //création des différents Object java pour la méthode démarrer du controller
        Joueur joueur = new Joueur(maison.getSalleDepart());
        CombatTourParTour strategieCombat = new CombatTourParTour();
        AdventureGame adventureGame = new AdventureGame(maison, joueur, config, strategieCombat);

        GameController controller = new GameController(adventureGame, view);
        controller.demarrer();

        //boucle de jeu
        while (!adventureGame.estTermine()) {
            String cmd = view.lireCommande();
            controller.traiterCommande(cmd);
        }

//        EtatVue etatVue = EtatVue.SALLE;
//        while (!adventureGame.estTermine()) {
//            String requete = view.lireCommande();
//            String[] requeteDecoupe = requete.split("");
//            String premierMembre = requeteDecoupe[0];
//            StringBuilder secondMembre = new StringBuilder();
//            for (int i = 1; i<requeteDecoupe.length; i++ ) {
//                secondMembre.append(" ").append(requeteDecoupe[i]);
//            }
//
//            if (etatVue == EtatVue.SAC) {
//                view.afficherSac(adventureGame.getJoueur());
//                switch (premierMembre) {
//                    case "fermer":
//                        if (adventureGame.getMonstreEnCombat() == null) {
//                            etatVue = EtatVue.SALLE;
//                        } else {
//                            etatVue = EtatVue.COMBAT;
//                        }
//                    case "équiper":
//                        if (!adventureGame.getJoueur().equiper(secondMembre.toString())) {
//                            view.afficherMessage("Arme non possédée");
//                    }
//                    case "consommer":
//                        if (!adventureGame.getJoueur().consommer(secondMembre.toString())) {
//                            view.afficherMessage("Nourriture non possédée");
//                        };
//                }
//            } else if (etatVue == EtatVue.COMBAT) {
//                switch (premierMembre) {
//                    case "sac": etatVue = EtatVue.SAC;
//                    case "attaquer" :
//                        ResultatCombat res = adventureGame.combattre(adventureGame.getMonstreEnCombat());
//                        if (res.getEtatCombat() == EtatCombat.VICTOIRE) {
//                            etatVue = EtatVue.SALLE;
//                        }
//
//
//                }
//            } else {
//                view.afficherSalle(adventureGame.getJoueur().getSalleActuelle(), adventureGame.getJoueur());
//                switch (premierMembre) {
//                    case "q": adventureGame.deplacer(Direction.EST);
//                    case "z": adventureGame.deplacer(Direction.NORD);
//                    case "d": adventureGame.deplacer(Direction.OUEST);
//                    case "s": adventureGame.deplacer(Direction.SUD);
//                    case "sac": etatVue = EtatVue.SAC;
//                    case "attaquer" :
//                        if (!adventureGame.getJoueur().consommer(secondMembre.toString())) {
//                            view.afficherMessage("Nourriture non possédée");
//                        };
//                    case "recruter":
//                    default: break;
//                }
//            }
        //message de fin de jeu
        if (adventureGame.verifierVictoire()) {
            view.afficherMessage("Vous avez gagné !");
        } else {
            view.afficherMessage("Vous avez perdu !");
        }
    }
}