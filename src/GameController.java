public class GameController{
    private AdvetureGame model;
    private Gameview view;
    
    public GameController(AdventureGame model, GameView view) {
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
            d = Direction.valueof(cmd.toUpperCase());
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

     }

    private void traiterCombat(String cmd) { 
        
    }

    private void traiterInventaire(String cmd) { 
        Sac sac = model.getJoueur().getSac();
        if(sac.getObjets().isEmpty){
            view.afficherMessage("votre sac est vide");
        }
        System.out.println("====== INVENTAIRE ======");
        for(objet o : sac.getObjets()){
            view.afficherMessage("- "+o.getNom());
        }
    }
}