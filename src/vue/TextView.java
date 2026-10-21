package vue;

import combat.EtatCombat;
import combat.ResultatCombat;
import java.util.List;
import java.util.Scanner;
import objet.Objet;
import personnage.*;
import salle.*;
import util.Configuration;
import util.Direction;



/**
 * Vue textuelle du jeu d'aventure, utilisant la console.
 * <p>Elle affiche les informations d'une salle, du joueur et des combats,
 * et récupère les commandes saisies sur l'entrée standard. Elle ne décide
 * pas si les actions demandées sont autorisées.</p>
 */
public class TextView implements Gameview {
    private Scanner scanner;
    private Maison maison;
    

    public TextView(Scanner scanner) {
        this.scanner = scanner;
    }
    public void setMaison(Maison maison) {
        this.maison = maison;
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
        System.out.println("===== SALLE ========");

        System.out.println("Nom : " + s.getNom());
        System.out.println("Description : " + s.getDescription());

        System.out.println("----- Objets");

        if (s.getObjets().isEmpty()) {
            System.out.println("Aucun objet");
        } else {
            for (Objet element : s.getObjets()) {
                Objet objet = element;
                Position position = element.getPosition();

                System.out.println(
                    "- " + objet.getNom()
                    + " : (" + position.get_x()
                    + ", " + position.get_y() + ")"
                );
            }
        }

        System.out.println("----- Monstres");

        if (s.getMonstres().isEmpty()) {
            System.out.println("Aucun monstre");
        } else {
            for (Monstre m : s.getMonstres()) {
                System.out.print("- " + m.getNom()+" ");
                System.out.println("PV: " + m.getPointsVie());
            }
        }
        System.out.println("----- Personnages secondaires");

        if (s.getPersonnages().isEmpty()) {
            System.out.println("Aucun personnage secondaire");
        }else{
            for (PersonnageSecondaire p : s.getPersonnages()) {
                System.out.println("- "+p.getNom()+": ("+p.getPosition().get_x()+","+p.getPosition().get_y()+"), Pv:"  +p.getPointsVie());

            }
        }

        System.out.println("----- Portes");

        boolean portePresente = false;

        for (Direction direction : Direction.values()) {
            for (Porte porte : s.getPortes(direction)) {

                Position position = porte.getPosition(s);

                if (position == null) {
                    continue;
                }

                portePresente = true;

                String statut = porte.estVerrouillee()
                        ? "Verrouillée"
                        : "Déverrouillée";

                System.out.println(
                    "- " + direction
                    + " : (" + position.get_x()
                    + ", " + position.get_y()
                    + ") - " + statut
                );
            }
        }

    if (!portePresente) {
        System.out.println("Aucune porte");
    }
        afficherCarte(s,j);
    }

    @Override
    /**
     * Affiche l'état du joueur : nom, position, points de vie, compagnons,
     * arme équipée et possession du trésor.
     *
     * @param j joueur dont l'état doit être affiché
     */
    public void afficherJoueur(Joueur j){
        System.out.println("===== JOUEUR =====");
        System.out.println("NOM : "+ j.getNom());
        Position p = j.getPosition();

        System.out.println(
            "Position : (" + p.get_x()
            + ", " + p.get_y() + ")"
        );

        System.out.println("PV : " + j.getPointsVie() + "/" + Configuration.getPvJoueur());
        List<PersonnageSecondaire> groupe = j.getGroupe();

        if(j.getArmeEquipee()!=null){
            System.out.println("Arme équipée : "+j.getArmeEquipee().getNom());
        }else{
            System.out.println("Arme : aucune");
        }
        System.out.println("Trésor : " + (j.possedeTresor() ? "Oui" : "Non"));

        System.out.println("----- Groupe ");
        if (j.getGroupe().isEmpty()) {
            System.out.println("Groupe vide !");
        } else {
            for (PersonnageSecondaire g : groupe) {
                String camp;
                if(!g.estRevele()){
                    camp="Camp inconnu";
                }else if(g.estAllie()){
                    camp="ALLIE";
                }else{
                    camp="TRAITRE";
                }
                System.out.println("- " + g.getNom()+ " : "+camp +", Pv : "+g.getPointsVie());
            }
        }


        System.out.println("----- Sac");
        if (j.getSac().getObjets().isEmpty()) {
            System.out.println("Sac vide !");
        } else {
            for (Objet elem : j.getSac().getObjets()) {
                System.out.println("-"+elem.getNom());
            }
        }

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
        if (r.getEtatCombat()==EtatCombat.EN_COURS) {
            System.out.println("Combat en cours ! Vous pouvez attaquer à nouveau ou fuir");
        }else if (r.getEtatCombat()==EtatCombat.VICTOIRE) {
            System.out.println("Combat gagné ! Tous les ennemies ont été éliminés");
        }else if(r.getEtatCombat()==EtatCombat.DEFAITE){
            System.out.println("Combat perdu ! Le joueur est mort");
        } 
        
        System.out.println(
            "Dégâts subis : " + r.getDegatsSubis()
        );
        System.out.println(
            "Nombre d'alliés morts : " + r.getAlliesMorts().size()
        );

        for (Personnage elem : r.getAlliesMorts()) {
            System.out.println("- "+elem.getNom());
        }

        if(r.getEnnemiTue()){
            System.out.println("Monstre éliminé ce tour !");
        }
    }
    @Override
    /**
     * Invite l'utilisateur à saisir une commande sur la console.
     *
     * @return ligne saisie, sans espaces en début ni en fin
     */
    public String lireCommande(){
        System.out.print("> ");
        if(!scanner.hasNextLine()){
            return null;
        }
        return scanner.nextLine().trim();
    }
    private String symbolePorte(Salle salle, Direction direction, Position position) {

        for (Porte porte : salle.getPortes(direction)) {

            if (position.equals(porte.getPosition(salle))) {

                return porte.estVerrouillee() ? "⛩" : "🚪";
            }
        }

        return "";
    }
    private boolean personnagePresent(Salle salle, Position position) {

    for (PersonnageSecondaire perso : salle.getPersonnages()) {

        Position pos = perso.getPosition();

        if (pos != null && pos.equals(position)) {
            return true;
        }
    }

        return false;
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
    public void afficherCarte(Salle s, Joueur j) {

        System.out.println("======= CARTE ======");

        for(int x =-1;x<s.getLargeur()+1;x++){
            System.out.print(symboleBordure(s,Direction.NORD,new Position(x,-1)));
        }
        System.out.println();

        for (int y = 0; y < s.getHauteur(); y++) {
            System.out.print(
            symboleBordure(s, Direction.OUEST, new Position(-1, y)));

            for (int x = 0; x < s.getLargeur(); x++) {

                Position p = new Position(x, y);

                if (j.getPosition().equals(p)) {
                    System.out.print("🧍");
                }
                else if (s.getMonstre(p) != null) {
                    System.out.print("👹");
                }
                else if (s.getObjet(p) != null) {
                    Objet obj = s.getObjet(p);
                    if(obj.getNom().equals("Nourriture")){
                        System.out.print("🍖");
                    }else if(obj.getNom().equals("Clé")){
                        System.out.print("🗝️");
                    }else if(obj.getNom().equals("Trésor")){
                        System.out.print("💎");
                    }else if(obj.getNom().equals("Arme")){
                        System.out.print("⚔️");
                    }else{
                        System.err.print("\uD83D\uDD32");
                    }
                }
                else if (s.getTypeCase(x, y) == TypeCase.MUR) {
                    System.out.print("🧱");
                }else if (personnagePresent(s, p)) {
                    System.out.print("🧙");
                }else if (maison != null
                        && s == maison.getSalleSortie()
                        && p.equals(maison.getPositionSortie())) {
                    System.out.print("🏁");
                }

                else {
                    System.out.print("\uD83D\uDD32");
                }
            }
            //System.out.print("  ");
            System.out.print(
            symboleBordure(s, Direction.EST, new Position(s.getLargeur(), y)));

            System.out.println();
        }


        for (int x = -1; x < s.getLargeur()+1; x++) {
            System.out.print(
                symboleBordure(s, Direction.SUD, new Position(x, s.getHauteur()))
            );
        }

        System.out.println();
    }

    private String symboleBordure(
        Salle salle,
        Direction direction,
        Position position) {

    String symbole = symbolePorte(salle, direction, position);

    if (symbole.isBlank()) {
        return "🧱";
    }

    return symbole;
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
