package controleur;

import combat.ResultatCombat;
import inventaire.Sac;
import jeu.AdventureGame;
import objet.Objet;
import personnage.Monstre;
import salle.Salle;
import util.Direction;
import vue.Gameview;

public class GameController{
    private AdventureGame model;
    private Gameview view;
    
    public GameController(AdventureGame model, Gameview view) {
        this.model = model;
        this.view = view;
    }

    public void demarrer() {
        model.commencer();
        view.afficherMessage("Bienvenue, a notre jeu d'aventure!!");
        while(!model.estTermine()){
            traiterCommande(view.lireCommande());
        }
        System.out.println("Fin de Jeu");
     }

    public void traiterCommande(String cmd) { 

        String commande = cmd.trim().toLowerCase();

        if (commande.equals("nord")|| commande.equals("sud")
                || commande.equals("est")
                || commande.equals("ouest")) {

            traiterDeplacement(commande);

        } else if (commande.startsWith("ramasser ")) {

            traiterRamassage(commande);

        } else if (commande.startsWith("attaquer ")) {

            traiterCombat(commande);

        } else if (commande.equals("inventaire")) {

            traiterInventaire(commande);

        } else {

            view.afficherMessage("Commande inconnue !");
        }
    }
    

    private void traiterDeplacement(String cmd) { 
        Direction d ;
        try{
            // il faudrait traduire le toUpperCase() en valeur direction
            d = Direction.valueOf(cmd.toUpperCase());
        }catch(IllegalArgumentException e){
            view.afficherMessage("Direction invalide !");
            return;
        }
        boolean est_deplacer = model.deplacer(d);
        if(est_deplacer) {
            view.afficherMessage("deplacement reussit");
        }else{

            view.afficherMessage("deplacement echouer");
        } 
    }

    private void traiterRamassage(String cmd) {
        String commande = cmd.toLowerCase();

        String[] mots =commande.split(" ");

        if(mots.length!=2){
            view.afficherMessage("Utilisation : rammser <nom>");
            return;
        }

        commande=mots[1];

        Salle s = new model.getJoueur().getSalleActuelle();
        for (Objet elem : s.getObjets()) {

            if(commande.equalsIgnoreCase(elem.getNom())){
                boolean reussi=model.ramasser(elem);
                if(reussi){
                    view.afficherMessage("objet ramasser : "+elem.getNom());


                }else{
                view.afficherMessage("Impossible de ramasser cet objet : "+elem.getNom());
                }
                return;

            }

        }

        view.afficherMessage("Objet introuvable dans la salle");

     }

    private void traiterCombat(String cmd) {

        String[] mots = cmd.trim().split("\\s+", 2);

        if (mots.length < 2) {
            view.afficherMessage("Utilisation : attaquer <nom>");
            return;
        }

        String attaquant = mots[1];

        Salle salle = model.getJoueur().getSalleActuelle();

        for (Monstre m : salle.getMonstres()) {

            if (attaquant.equalsIgnoreCase(m.getNom())) {

                if (!m.estVivant()) {
                    view.afficherMessage("Ce monstre est déjà mort");
                    return;
                }

                ResultatCombat res = model.combattre(m);
                view.afficherCombat(res);
                return;
            }
        }

        view.afficherMessage("Monstre introuvable dans cette salle");
    }

    private void traiterInventaire(String cmd) { 
        //normalement ici il n'y a pas besoin de faire ça, tout est gérer dans la class sac
        Sac sac = model.getJoueur().getSac();
        if(sac.getObjets().isEmpty()){
            view.afficherMessage("votre sac est vide");
        }
        System.out.println("====== INVENTAIRE ======");
        for(Objet o : sac.getObjets()){
            view.afficherMessage("- "+o.getNom());
        }
    }
}