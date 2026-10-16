import org.w3c.dom.Text;
import vue.Gameview;
import vue.TextView;

import java.io.File;
import java.util.Scanner;

class Main {
    public static void main(String[] args) {

        //initialisation des objets principaux nécessaires
        Gameview view = new TextView();

        //parcourir le dossier contenant les maisons pour réaliser la liste des chemins des maisons.
        File file = new File("maisons.dir");
        File[] cheminsMaisons =  file.listFiles();

        //Lister les maisons disponibles à l'utilisateur
        Scanner saisieUtilisateur = new Scanner(System.in);
        System.out.println("");
        for (File chemin : cheminsMaisons) {
            System.out.println(chemin.getName().split("\\.")[0]);
        }
        System.out.println();
        String numMaison = "";

        //Demander à l'utilisateur de sélectionner une maison
        while (numMaison.isEmpty()) {
            System.out.println("Entrer le numéro de la maison choisie :");
            try {
                numMaison = saisieUtilisateur.next();
            } catch (Exception e) {
                System.out.println("saisie incorrecte");
            }
        }

        // Chargement de la maison

        //création des différents Object java pour la méthode de commencer de adventure game
        //initialisation du perso





    }
}