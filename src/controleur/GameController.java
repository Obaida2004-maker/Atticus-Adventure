
package controleur;

import combat.ResultatCombat;
import inventaire.Sac;
import jeu.AdventureGame;
import objet.Objet;
import personnage.Joueur;
import personnage.Monstre;
import salle.ObjetAuSol;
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
            traiterCommande(view.lireCommande());
        }

        view.afficherMessage("Fin du jeu !");
    }

    private void afficherSituation() {
        Joueur joueur = model.getJoueur();

        view.afficherSalle(joueur.getSalleActuelle(), joueur);
        view.afficherJoueur(joueur);
    }

    public void traiterCommande(String cmd) {

        if (cmd == null || cmd.trim().isEmpty()) {
            view.afficherMessage("Veuillez entrer une commande.");
            return;
        }

        String commande = cmd.trim().toLowerCase();

        if (commande.equals("nord")
                || commande.equals("sud")
                || commande.equals("est")
                || commande.equals("ouest")) {

            traiterDeplacement(commande);

        } else if (commande.startsWith("ramasser ")) {

            traiterRamassage(commande);

        } else if (commande.startsWith("attaquer ")) {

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

        } else {

            view.afficherMessage("Commande inconnue !");
        }
    }

    private void traiterDeplacement(String cmd) {

        Direction direction;

        try {
            direction = Direction.valueOf(cmd.toUpperCase());

        } catch (IllegalArgumentException e) {
            view.afficherMessage("Direction invalide !");
            return;
        }

        boolean reussi = model.deplacer(direction);

        if (reussi) {
            view.afficherMessage("Déplacement réussi !");

            Joueur joueur = model.getJoueur();

            view.afficherSalle(
                joueur.getSalleActuelle(),
                joueur
            );

        } else {
            view.afficherMessage("Déplacement impossible !");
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

        for (ObjetAuSol element : salle.getObjetsAuSol()) {

            Objet objet = element.getObjet();

            if (nomRecherche.equalsIgnoreCase(objet.getNom())) {

                boolean reussi = model.ramasser(element);

                if (reussi) {
                    view.afficherMessage(
                        "Objet ramassé : " + objet.getNom()
                    );

                    view.afficherSalle(
                        salle,
                        model.getJoueur()
                    );

                } else {
                    view.afficherMessage(
                        "Impossible de ramasser : " + objet.getNom()
                    );
                }

                return;
            }
        }

        view.afficherMessage("Objet introuvable dans la salle !");
    }

    private void traiterCombat(String cmd) {

        String[] mots = cmd.trim().split("\\s+", 2);

        if (mots.length < 2 || mots[1].isEmpty()) {
            view.afficherMessage("Utilisation : attaquer <nom>");
            return;
        }

        String nomRecherche = mots[1];

        Salle salle = model.getJoueur().getSalleActuelle();

        for (Monstre monstre : salle.getMonstres()) {

            if (nomRecherche.equalsIgnoreCase(monstre.getNom())) {

                if (!monstre.estVivant()) {
                    view.afficherMessage(
                        "Ce monstre est déjà mort !"
                    );
                    return;
                }

                ResultatCombat resultat = model.combattre(monstre);

                view.afficherCombat(resultat);

                view.afficherSalle(
                    model.getJoueur().getSalleActuelle(),
                    model.getJoueur()
                );

                view.afficherJoueur(model.getJoueur());

                return;
            }
        }

        view.afficherMessage(
            "Monstre introuvable dans cette salle !"
        );
    }

    private void traiterInventaire() {

        Sac sac = model.getJoueur().getSac();

        if (sac.getObjets().isEmpty()) {
            view.afficherMessage("Votre sac est vide !");
            return;
        }

        view.afficherMessage("====== INVENTAIRE ======");

        for (Objet objet : sac.getObjets()) {
            view.afficherMessage("- " + objet.getNom());
        }

        view.afficherMessage("========================");
    }
}
