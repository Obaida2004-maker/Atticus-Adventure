package vue;

import combat.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import objet.*;
import personnage.*;
import salle.*;
import util.*;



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

                System.out.print(
                    "- " + emojiObjet(objet) + objet.getNom()
                    + " : (" + position.get_x()
                    + ", " + position.get_y() + ")"
                );
                if(element instanceof Nourriture){
                    System.out.print(" ,PV: "+((Nourriture) element).getPv());
                }
                System.out.println();
            }
        }

        System.out.println("----- Monstres");

        if (s.getMonstres().isEmpty()) {
            System.out.println("Aucun monstre");
        } else {
            for (Monstre m : s.getMonstres()) {
                System.out.print("- " + emojiMonstre(m) + m.getNom()+" ");
                System.out.println("PV: " + m.getPointsVie());
            }
        }
        System.out.println("----- Personnages secondaires");

        if (s.getPersonnages().isEmpty()) {
            System.out.println("Aucun personnage secondaire");
        }else{
            Map<String, List<PersonnageSecondaire>> parNom = new LinkedHashMap<>();
            for (PersonnageSecondaire p : s.getPersonnages()) {

                parNom.computeIfAbsent(p.getNom(), k -> new ArrayList<>()).add(p);
            }
            for (List<PersonnageSecondaire> memes : parNom.values()) {
                PersonnageSecondaire premier = memes.getFirst();
                StringBuilder positions = new StringBuilder();
                for (PersonnageSecondaire p : memes) {
                    if (!positions.isEmpty()) {
                        positions.append(", ");
                    }
                    positions.append("(").append(p.getPosition().get_x())
                             .append(",").append(p.getPosition().get_y()).append(")");
                }
                System.out.println("- " + emojiPersonnage(premier) + premier.getNom()
                        + (memes.size() > 1 ? " x" + memes.size() : "") + " : " + positions + " , PV: "+premier.getPointsVie());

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

    /**
     * Emoji d'un objet : celui de son type s'il en a un, sinon un emoji par défaut
     * selon sa classe. C'est la seule source d'emojis pour les listes et pour la carte.
     */
    private String symboleObjet(Objet objet) {
        if (objet instanceof Arme) {
            TypeArme t = ((Arme) objet).getType();
            return (t != null) ? t.getEmoji() : "⚔️";
        }
        if (objet instanceof Nourriture) {
            TypeNourriture t = ((Nourriture) objet).getType();
            return (t != null) ? t.getEmoji() : "🍖";
        }
        if (objet instanceof Cle) {
            return "🗝️";
        }
        if (objet instanceof Tresor) {
            return "💎";
        }
        return "🔲";
    }

    private String symboleMonstre(Monstre m) {
        return (m.getType() != null) ? m.getType().getEmoji() : "👹";
    }

    private String symbolePersonnage(PersonnageSecondaire p) {
        return (p.getType() != null) ? p.getType().getEmoji() : "🧙";
    }

    /** Versions pour les listes : l'emoji suivi d'une espace. */
    private String emojiObjet(Objet objet) {
        return symboleObjet(objet) + " ";
    }

    private String emojiMonstre(Monstre m) {
        return symboleMonstre(m) + " ";
    }

    private String emojiPersonnage(PersonnageSecondaire p) {
        return symbolePersonnage(p) + " ";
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
            Map<String, Integer> effectifs = new LinkedHashMap<>();
            for (PersonnageSecondaire g : groupe) {
                String libelle = emojiPersonnage(g) + g.getNom()
                        + (g.estRevele() ? (g.estAllie() ? " (allié)" : " (traître)") : "")+" PV: "+g.getPointsVie();
                effectifs.merge(libelle, 1, Integer::sum);
            }
            for (Map.Entry<String, Integer> e : effectifs.entrySet()) {
                System.out.println("- " + e.getKey() + (e.getValue() > 1 ? " x" + e.getValue() : ""));
            }
        }


        System.out.println("----- Sac");
        if (j.getSac().getObjets().isEmpty()) {
            System.out.println("Sac vide !");
        } else {
            for (Objet elem : j.getSac().getObjets()) {
                System.out.print("-"+elem.getNom());
                if(elem instanceof Nourriture){
                    System.out.print(" ,PV: "+((Nourriture) elem).getPv());
                }
                System.out.println("");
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

    private boolean estEscalier(Salle salle,Position position){
        for(Direction direction:new Direction[]{Direction.HAUT,Direction.BAS}){
            for(Porte porte :salle.getPortes(direction)){
                if(position.equals(porte.getPosition(salle))){
                    return true;
                }
            }
        }
        return false;
    }

    /** Personnage secondaire présent sur la case, ou {@code null}. */
    private PersonnageSecondaire personnageEn(Salle salle, Position position) {
        for (PersonnageSecondaire perso : salle.getPersonnages()) {
            Position pos = perso.getPosition();
            if (pos != null && pos.equals(position)) {
                return perso;
            }
        }
        return null;
    }

     /**
     * Affiche une représentation de la salle case par case, avec des emojis.
     *
     * <p>Chaque case montre, par ordre de priorité : le joueur (🧍), un monstre
     * (emoji de son type), un objet (emoji de son type), un mur (🧱), un personnage
     * secondaire (emoji de son type), la sortie (🏁) ou une case vide (🔲).
     * Les bordures affichent les murs (🧱) et les portes (🚪 ouverte, ⛩ verrouillée).</p>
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
                    System.out.print(symboleMonstre(s.getMonstre(p)));
                }
                else if (s.getObjet(p) != null) {
                    System.out.print(symboleObjet(s.getObjet(p)));
                }
                else if (s.getTypeCase(x, y) == TypeCase.MUR) {
                    System.out.print("🧱");
                }else if (personnageEn(s, p) != null) {
                    System.out.print(symbolePersonnage(personnageEn(s, p)));
                }else if (maison != null
                        && s == maison.getSalleSortie()
                        && p.equals(maison.getPositionSortie())) {
                    System.out.print("🏁");
                }else if(estEscalier(s, p)){
                    System.out.print("🪜");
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
            if(objet instanceof Nourriture){

                this.afficherMessage("- " + objet.getNom()+" ,PV: "+((Nourriture) objet).getPv());
            }else{

                this.afficherMessage("- " + objet.getNom());
            }
        }

        this.afficherMessage("========================");
    }
}