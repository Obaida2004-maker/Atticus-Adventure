package controleur;

import combat.ResultatCombat;
import java.util.ArrayList;
import java.util.List;
import jeu.AdventureGame;
import objet.*;
import personnage.Joueur;
import personnage.Monstre;
import personnage.PersonnageSecondaire;
import salle.Salle;
import util.Direction;
import vue.Gameview;

public class GameController {

    private AdventureGame model;
    private Gameview view;

    public GameController(AdventureGame model, Gameview view) {
        this.model = model;
        this.view = view;
    }

    public void demarrer() {
        model.commencer();

        view.afficherMessage("Bienvenue dans notre jeu d'aventure !");

        afficherSituation();

        while (!model.estTermine()) {
            String cmd = view.lireCommande();
            if (cmd == null) {
                // fin de l'entrée (Ctrl+D) : on arrête au lieu de boucler indéfiniment
                view.afficherMessage("Fin de la saisie, partie interrompue.");
                return;
            }
            traiterCommande(cmd);
        }

        view.afficherMessage("Fin du jeu !");
    }

    private void afficherSituation() {
        Joueur joueur = model.getJoueur();

        view.afficherCarte(joueur.getSalleActuelle(), joueur);
    }

    public void traiterCommande(String cmd) {

        if (cmd == null || cmd.trim().isEmpty()) {
            view.afficherMessage("Veuillez entrer une commande.");
            return;
        }

        String commande = cmd.trim().toLowerCase();

        if (commande.equals("z")
                || commande.equals("s")
                || commande.equals("q")
                || commande.equals("d")
                || commande.equals("monter")
                || commande.equals("descendre")) {

            traiterDeplacement(commande);

        } else if (commande.startsWith("ramasser ")) {

            traiterRamassage(commande);

        } else if (commande.equals("attaquer") || commande.startsWith("attaquer ")) {

            traiterCombat(commande);

        } else if (commande.equals("inventaire")) {

            traiterInventaire();

        } else if (commande.equals("regarder")) {

            Joueur joueur = model.getJoueur();

            view.afficherSalle(
                joueur.getSalleActuelle(),
                joueur
            );

        } else if (commande.equals("statut")) {

            view.afficherJoueur(model.getJoueur());

        }else if(commande.equals("recruter") || commande.startsWith("recruter ") ){

            traiterRecrutement(commande);

        } else if (commande.equals("ouvrir")
        || commande.startsWith("ouvrir ")) {

            traiterOuverture(commande);

        } else if(commande.equals("fuir") || commande.startsWith("fuir ") ){

            traiterFuite(commande);

        }  else if (commande.equals("consommer")|| commande.startsWith("consommer ")) {

            traiterConsommer(commande);
        }else if (commande.equals("deposer")
         || commande.startsWith("deposer ")) {

            traiterDeposer(commande);
        }  else if (commande.startsWith("equiper ")) {

            traiterequiper(commande);
        }else if (commande.equals("quitter")) {

            view.afficherMessage("FIn du jeu !!");
            System.exit(0);
        }else {

            view.afficherMessage("Commande inconnue !");
        }
        
    }

   private void traiterequiper(String cmd) {

        String[] mots = cmd.trim().split("\\s+", 2);

        if (mots.length < 2 || mots[1].trim().isEmpty()) {
            view.afficherMessage("Utilisation : equiper <nom_arme>");
            return;
        }

        String nomArme = mots[1].trim();

        for (Objet o : model.getJoueur().getSac().getObjets()) {

            if (o.getNom().equalsIgnoreCase(nomArme)) {

                if (!(o instanceof Arme)) {
                    view.afficherMessage("Cet objet n'est pas une arme !");
                    return;
                }

                model.getJoueur().equiper(o.getNom());
                view.afficherCarte(
                model.getJoueur().getSalleActuelle(),
                model.getJoueur()
                 );

                view.afficherMessage("Arme equipee : " + o.getNom());
                return;
            }
        }

        view.afficherMessage("Impossible, arme introuvable !");
    }
    private void traiterRecrutement(String cmd){
        String[] mots = cmd.trim().split("\\s+", 2);

        if (mots.length < 2 || mots[1].isEmpty()) {
            view.afficherMessage("Utilisation : recruter <nom>");
            return;
        }

        String nomRecherche = mots[1];

        Salle salle = model.getJoueur().getSalleActuelle();

        
        for (PersonnageSecondaire p : model.getPersonnagesSecondairesAlentours()) {

            if (nomRecherche.equalsIgnoreCase(p.getNom())) {

                boolean reussi = model.recruter(p);

                if (reussi) {

                    view.afficherMessage(
                        p.getNom() + " a rejoint votre groupe !"
                    );

                   
                    view.afficherSalle(
                        salle,
                        model.getJoueur()
                    );

                } else {

                    view.afficherMessage(
                        "Recrutement impossible ! "
                        + "Vérifiez votre distance avec le personnage."
                    );
                }

                return;
            }
    }

    view.afficherMessage(
        "Personnage introuvable dans cette salle !"
    );

    }

     
    private void traiterDeposer(String cmd) {

        String[] mots = cmd.trim().split("\\s+", 2);

        if (mots.length < 2 || mots[1].trim().isEmpty()) {
            view.afficherMessage("Utilisation : deposer <nom_objet>");
            return;
        }

        String nomRecherche = mots[1].trim();
        Objet objetTrouve = null;

        // Rechercher l'objet dans le sac
        for (Objet o : model.getJoueur().getSac().getObjets()) {
            if (o.getNom().equalsIgnoreCase(nomRecherche)) {
                objetTrouve = o;
                break;
            }
        }

        if (objetTrouve == null) {
            view.afficherMessage("Objet introuvable dans le sac !");
            return;
        }

        // Le modèle vérifie si le dépôt est autorisé
        boolean reussi = model.deposer(objetTrouve);

        if (!reussi) {
            view.afficherMessage("Dépôt impossible !");
            return;
        }

        view.afficherMessage("Objet déposé : " + objetTrouve.getNom());

        view.afficherSalle(
            model.getJoueur().getSalleActuelle(),
            model.getJoueur()
        );

        view.afficherSac(model.getJoueur());
    }

    
    private void traiterConsommer(String cmd) {
        String[] mots = cmd.trim().split("\\s+", 2);

        if (mots.length < 2 || mots[1].trim().isEmpty()) {
            view.afficherMessage("Utilisation : consommer <nom_objet>");
            return;
        }
        Nourriture nourriture = null;

        for (Objet o : model.getJoueur().getSac().getObjets()) {

            if (o instanceof Nourriture) {
                Nourriture ob=(Nourriture) o;
                if(ob.getNom().equalsIgnoreCase(mots[1])) {
                nourriture = ob;
                break;
                }
            }
        }

        if (nourriture == null) {
            view.afficherMessage("Vous n'avez pas de nourriture !");
            return;
        }

        try {
            model.consommer(nourriture);

            view.afficherMessage("Nourriture consommée !");
        } catch (IllegalStateException e) {
            view.afficherMessage(e.getMessage());
        }
    }


    private void traiterDeplacement(String cmd) {

        Direction direction;

            switch (cmd) {
                case "z":
                    direction = Direction.NORD;
                    break;
                case "q":
                    direction = Direction.OUEST;
                    break;
                case "s":
                    direction = Direction.SUD;
                    break;
                case "d":
                    direction = Direction.EST;
                    break;
                case "monter":
                     direction=Direction.HAUT;
                     break;
                case "descendre":
                     direction=Direction.BAS;
                     break;
                default:
                    view.afficherMessage("Direction invalide !");
                    return;
            }

        boolean reussi = model.deplacer(direction);

        if (reussi) {
            view.afficherMessage("Déplacement réussi !");

            
            view.afficherCarte(
                model.getJoueur().getSalleActuelle(),
                model.getJoueur()
            );
           

        } else {
            view.afficherMessage("Déplacement impossible !");
        }
    }

    private void traiterFuite(String cmd){
        String[] mots = cmd.trim().split("\\s+", 2);

        if (mots.length < 2 || mots[1].isEmpty()) {
            view.afficherMessage("Utilisation : fuir <direction>");
            return;
        }
        Direction direction;

        try {
            direction = Direction.valueOf(mots[1].toUpperCase());

        } catch (IllegalArgumentException e) {
            view.afficherMessage("Direction invalide !");
            return;
        }

       boolean reussi= this.model.fuir(direction);

       if (reussi) {
            view.afficherMessage("Fuite réussie! Vous avez quitté le combat.");

            view.afficherCarte(
                    model.getJoueur().getSalleActuelle(),
                    model.getJoueur()
                );

       }else{
            view.afficherMessage("Fuite impossible ! Vérifiez qu'un combat est en cours et que le déplacement est possible.");
       }

    }

    private void traiterRamassage(String cmd) {

        String[] mots = cmd.trim().split("\\s+", 2);

        if (mots.length < 2 || mots[1].isEmpty()) {
            view.afficherMessage("Utilisation : ramasser <nom>");
            return;
        }

        String nomRecherche = mots[1];

        Salle salle = model.getJoueur().getSalleActuelle();

        for (Objet element : model.getObjetAlentours()) {

            

            if (nomRecherche.equalsIgnoreCase(element.getNom())) {

                boolean reussi = model.ramasser(element);

                if (reussi) {
                    view.afficherMessage(
                        "Objet ramassé : " + element.getNom()
                    );

                    view.afficherCarte(
                        salle,
                        model.getJoueur()
                    );

                } else {
                    view.afficherMessage(
                        "Impossible de ramasser : " + element.getNom()
                    );
                }

                return;
            }
        }

        view.afficherMessage("Cet objet n'est pas à côté de vous !");
    }


    private void traiterCombat(String cmd) {

        String[] mots = cmd.trim().split("\\s+", 2);

        String nomRecherche = "";

        if (mots.length == 2) {
            nomRecherche = mots[1].trim();
        }

        Monstre monstre = model.getMonstreEnCombat();

        if (monstre != null) {

            // Combat déjà en cours
            if (!nomRecherche.isEmpty()
                    && !nomRecherche.equalsIgnoreCase(monstre.getNom())) {

                view.afficherMessage(
                    "Vous etes deja en combat contre " + monstre.getNom()
                );
                return;
            }

        } else {

            // Nouveau combat
            if (nomRecherche.isEmpty()) {
                view.afficherMessage("Utilisation : attaquer <nom>");
                return;
            }

            Salle salle = model.getJoueur().getSalleActuelle();

            for (Monstre m : salle.getMonstres()) {

                if (nomRecherche.equalsIgnoreCase(m.getNom())) {
                    monstre = m;
                    break;
                }
            }

            if (monstre == null) {
                view.afficherMessage("Monstre introuvable dans cette salle !");
                return;
            }

            // Vérification uniquement pour un nouveau combat
            if (!monstre.estVivant()) {
                view.afficherMessage("Ce monstre est deja mort !");
                return;
            }
        }

        try {
            ResultatCombat resultat = model.combattre(monstre);

            view.afficherCombat(resultat);
            if(monstre.estVivant()){
                view.afficherMessage("Points de vies du monstre : " + monstre.getPointsVie());
            }else{
                view.afficherMessage("Le monstre est mort !");
            }

            signalerTraitres(monstre);

            view.afficherJoueur(model.getJoueur());
            view.afficherCarte(
                model.getJoueur().getSalleActuelle(),
                model.getJoueur()
            );

        } catch (IllegalArgumentException | IllegalStateException e) {
            view.afficherMessage(e.getMessage());
        }
    }

    /**
     * Si le combat continue alors que le monstre est mort, c'est que des traîtres
     * (personnages secondaires ennemis révélés) du groupe attaquent encore le joueur :
     * on le dit, sinon le joueur ne comprend pas pourquoi il ne peut plus se déplacer.
     */
    private void signalerTraitres(Monstre monstre) {
        if (model.getMonstreEnCombat() == null) {
            return;
        }
        List<String> noms = new ArrayList<>();
        for (PersonnageSecondaire p : model.getJoueur().getGroupe()) {
            if (p.estVivant() && p.estRevele() && !p.estAllie()) {
                noms.add(p.getNom());
            }
        }
        if (!noms.isEmpty() && !monstre.estVivant()) {
            view.afficherMessage("Des traîtres de votre groupe vous attaquent : " + String.join(", ", noms)
                    + ". Tapez \"attaquer\" pour les combattre.");
        } else if (!noms.isEmpty()) {
            view.afficherMessage("Traîtres révélés dans votre groupe : " + String.join(", ", noms) + ".");
        }
    }

    private void traiterInventaire() {
        view.afficherSac(this.model.getJoueur());
    }

    private void traiterOuverture(String cmd) {
        Direction direction;

        try {
            
            String[] mots = cmd.trim().split("\\s+", 2);

            if (mots.length < 2 || mots[1].trim().isEmpty()) {
                view.afficherMessage("Utilisation : ouvrir <direction>");
                return;
            }

            direction = Direction.valueOf(mots[1].trim().toUpperCase());


        } catch (IllegalArgumentException e) {
            view.afficherMessage("Direction invalide !");
            return;
        }

        boolean reussi = model.ouvrirPorte(direction);

        if (reussi) {
            view.afficherMessage("Porte ouverte ou déverrouillée avec succès !");

            Joueur joueur = model.getJoueur();

            view.afficherCarte(
                joueur.getSalleActuelle(),
                joueur
            );

        } else {
            view.afficherMessage("Impossible d'ouvrir cette porte !");
        }
    }
}