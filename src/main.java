import chargement.CarteInvalideException;
import chargement.ChargeurMaisonTexte;
import combat.CombatTourParTour;
import controleur.GameController;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import jeu.AdventureGame;
import personnage.Joueur;
import salle.Maison;
import util.Configuration;
import vue.Gameview;
import vue.TextView;

class Main {
    public static void main(String[] args) {

        //initialisation des objets principaux nécessaires
        Scanner saisieUtilisateur=new Scanner(System.in);
        Gameview view=new TextView(saisieUtilisateur);
        
        Configuration config = new Configuration(20, 10, 10, 5, 2, 0.8);

        //parcourir le dossier contenant les maisons pour réaliser un dictionnaire des chemins des maisons.
        File dir = new File("src/maisons");
        Map<String, String> cheminsMaisons = new HashMap<>();

        File[] fichiers = dir.listFiles();

        if (fichiers == null) {
            System.out.println("Dossier des maisons introuvable.");
            return;
        }

        for (File file : fichiers) {
            if (file.isFile() && file.getName().endsWith(".txt")) {
                cheminsMaisons.put(
                    file.getName().replaceFirst("\\.txt$", ""),
                    file.getAbsolutePath()
                );
            }
        }

        if (cheminsMaisons.isEmpty()) {
            System.out.println("Aucune maison disponible.");
            return;
        }

        //Lister les maisons disponibles à l'utilisateur
       

        System.out.println();
        for (String nom : cheminsMaisons.keySet()) {
            System.out.println(nom);
        }
        System.out.println();

        String nomMaison;

        //Demander à l'utilisateur de sélectionner une maison et chargement de la sélection
        Maison maison = null;

        while (maison == null) {
            System.out.println("Entrer le nom de la maison choisie :");

            if (!saisieUtilisateur.hasNextLine()) {
                // fin de l'entrée (Ctrl+D) pendant le choix de la maison
                return;
            }
            nomMaison = saisieUtilisateur.nextLine().trim();

            if (!cheminsMaisons.containsKey(nomMaison)) {
                System.out.println("Maison introuvable.");
                continue;
            }

            try {
                String chemin = cheminsMaisons.get(nomMaison);

                ChargeurMaisonTexte chargeurMaison =
                    new ChargeurMaisonTexte(chemin);

                maison = chargeurMaison.charger(chemin);

            } catch (CarteInvalideException e) {
                System.out.println(e.getMessage());

            } catch (Exception e) {
                System.out.println("Erreur lors du chargement : " + e.getMessage());
            }
        }
        view.setMaison(maison);
        //création des différents Object java pour la méthode .démarrer() du controller
        Joueur joueur = new Joueur(maison.getSalleDepart());
        CombatTourParTour strategieCombat = new CombatTourParTour();

        AdventureGame adventureGame = new AdventureGame(
            maison, joueur, config, strategieCombat
        );

        GameController controller = new GameController(adventureGame, view);
        controller.demarrer();

        //message de fin de jeu
        if (!adventureGame.estTermine()) {
            view.afficherMessage("Partie interrompue. À bientôt !");
        } else if (adventureGame.verifierVictoire()) {
            view.afficherMessage("Vous avez gagné !");
        } else {
            view.afficherMessage("Vous avez perdu !");
        }
    }
}