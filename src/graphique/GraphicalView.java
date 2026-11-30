package graphique;

import combat.ResultatCombat;
import controleur.GameController;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.text.BadLocationException;
import javax.swing.text.JTextComponent;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import jeu.AdventureGame;
import objet.*;
import personnage.*;
import salle.*;
import util.Configuration;
import util.Direction;
import vue.Gameview;

/**
 * Vue Swing événementielle. Toutes les commandes passent par le contrôleur
 * existant : cette classe ne modifie pas les règles ni les objets du jeu.
 * La partie et les composants Swing sont utilisés sur le fil des événements.
 */
public final class GraphicalView extends JPanel implements Gameview {
    private Maison maison;
    private final AdventureGame jeu;
    private final GameController controleur;
    private final Runnable accueil;
    private final CartePanel carte = new CartePanel();
    private final Set<Salle> visitees = new HashSet<>();
    private final JLabel lieu = label("", 27, Theme.TEXTE);
    private final JLabel coordonnees = label("", 12, Theme.SECONDAIRE);
    private final JLabel mode = label("EXPLORATION", 11, Theme.VERT);
    private final JLabel vie = label("", 28, Theme.TEXTE);
    private final JProgressBar barreVie = new JProgressBar();
    private final JLabel arme = label("", 13, Theme.TEXTE);
    private final JLabel statistiquesArme = label("", 11, Theme.SECONDAIRE);
    private final JLabel objectifTresor = label("", 13, Theme.TEXTE);
    private final JLabel objectifSortie = label("", 13, Theme.SECONDAIRE);
    private final JLabel exploration = label("", 12, Theme.SECONDAIRE);
    private final JLabel capacite = label("", 11, Theme.SECONDAIRE);
    private final JPanel listeSalle = liste();
    private final JPanel listeSac = liste();
    private final JPanel listeGroupe = liste();
    private final CardLayout onglets = new CardLayout();
    private final JPanel contenuOnglets = new JPanel(onglets);
    private final List<JButton> boutonsOnglets = new ArrayList<>();
    private final JLabel titreSelection = label("", 16, Theme.TEXTE);
    private final JLabel detailSelection = label("", 12, Theme.SECONDAIRE);
    private final JButton action = Theme.bouton("Interagir · E", true);
    private final JButton monter = Theme.bouton("Monter", false);
    private final JButton descendre = Theme.bouton("Descendre", false);
    private final JButton attaquer = Theme.bouton("Attaquer · Espace", true);
    private final JButton fuir = Theme.bouton("Fuir", false);
    private final JPanel combat = new JPanel(new BorderLayout(8, 8));
    private final JLabel adversaire = label("", 14, Theme.ROUGE);
    private final JLabel dernierMessage = label("Explorez les lieux. L’aventure commence ici.", 12, Theme.SECONDAIRE);
    private final JTextPane journal = new JTextPane();
    private final JTextField commande = new JTextField();
    private JComponent colonneStatut;
    private JPanel carnet;
    private JButton boutonStatut;
    private JButton boutonCarnet;
    private JLabel rappelTouches;
    private final JPanel dessinSelection = new JPanel() {
        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            Symboles.dessiner(g, typeSelection(), 4, 4, 42, 0);
            g.dispose();
        }
    };
    private Cible selection;
    private Position caseSelectionnee;
    private Salle salleAffichee;
    private boolean traitement;
    private boolean finAffichee;
    private String ongletActif = "Salle";

    public GraphicalView(Maison maison, AdventureGame jeu, String nomMaison, Runnable accueil) {
        super(new BorderLayout(0, 16));
        this.maison = maison;
        this.jeu = jeu;
        this.accueil = accueil;
        this.controleur = new GameController(jeu, this);
        setBackground(Theme.FOND);
        setBorder(new EmptyBorder(16, 20, 14, 20));
        add(entete(nomMaison), BorderLayout.NORTH);

        JPanel corps = new JPanel(new BorderLayout(16, 0));
        corps.setOpaque(false);
        colonneStatut = colonneJoueur();
        corps.add(colonneStatut, BorderLayout.WEST);
        corps.add(centre(), BorderLayout.CENTER);
        corps.add(colonneObjets(), BorderLayout.EAST);
        add(corps, BorderLayout.CENTER);

        JPanel pied = new JPanel(new BorderLayout());
        pied.setOpaque(false);
        pied.add(dernierMessage, BorderLayout.CENTER);
        rappelTouches = label("ZQSD / flèches : déplacer   ·   E : interagir   ·   I : sac   ·   ? : aide", 11, Theme.SECONDAIRE);
        pied.add(rappelTouches, BorderLayout.EAST);
        add(pied, BorderLayout.SOUTH);

        carte.setCaseListener(this::choisirCase);
        action.addActionListener(e -> interagir());
        monter.addActionListener(e -> envoyer("monter"));
        descendre.addActionListener(e -> envoyer("descendre"));
        attaquer.addActionListener(e -> envoyer("attaquer"));
        fuir.addActionListener(e -> choisirFuite());
        installerRaccourcis();
        addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) { adapterDisposition(); }
        });
        jeu.commencer();
        afficherMessage("Bienvenue dans les Aventures d’Atticus.");
        afficherMessage("Trouvez le trésor, puis atteignez la sortie en restant en vie.");
        actualiser();
    }

    @Override public void paint(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        super.paint(g);
        g.dispose();
    }

    /** Les panneaux détaillés restent accessibles dans les petites fenêtres. */
    private void adapterDisposition() {
        boolean etroit = getWidth() < 1150;
        boolean bas = getHeight() < 740;
        colonneStatut.setVisible(!etroit);
        boutonStatut.setVisible(etroit);
        carnet.setVisible(!bas);
        boutonCarnet.setVisible(bas);
        rappelTouches.setText(etroit ? "ZQSD / flèches · E : action · I : sac" :
                "ZQSD / flèches : déplacer   ·   E : interagir   ·   I : sac   ·   ? : aide");
        revalidate();
    }

    private JPanel entete(String nomMaison) {
        JPanel p = new JPanel(new BorderLayout(16, 0));
        p.setOpaque(false);
        JPanel identite = vertical();
        JLabel titre = label("Les Aventures d’Atticus", 24, Theme.TEXTE);
        titre.setFont(Theme.titre(Font.PLAIN, 24));
        identite.add(titre);
        identite.add(Box.createVerticalStrut(4));
        identite.add(label("LE MANOIR  /  " + nomMaison.toUpperCase(java.util.Locale.FRENCH), 10, Theme.OR));
        p.add(identite, BorderLayout.WEST);
        JPanel outils = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        outils.setOpaque(false);
        boutonStatut = Theme.bouton("Personnage", false);
        boutonStatut.setVisible(false);
        boutonStatut.addActionListener(e -> afficherStatut());
        outils.add(boutonStatut);
        boutonCarnet = Theme.bouton("Carnet", false);
        boutonCarnet.setVisible(false);
        boutonCarnet.addActionListener(e -> afficherCarnet());
        outils.add(boutonCarnet);
        JButton aide = Theme.bouton("Comment jouer", false);
        aide.addActionListener(e -> afficherAide());
        JButton menu = Theme.bouton("Menu", false);
        menu.addActionListener(e -> pause());
        outils.add(aide);
        outils.add(menu);
        p.add(outils, BorderLayout.EAST);
        return p;
    }

    private JComponent colonneJoueur() {
        JPanel interieur = vertical();
        interieur.setBorder(new EmptyBorder(19, 17, 18, 17));
        interieur.add(label("VOTRE AVENTURIER", 10, Theme.OR));
        interieur.add(Box.createVerticalStrut(17));
        JPanel portrait = new JPanel() {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int cx = getWidth() / 2;
                g.setPaint(new RadialGradientPaint(cx, 57, 70,
                        new float[]{0f, 1f}, new Color[]{new Color(64, 62, 47), Theme.PANNEAU}));
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(Theme.BORDURE);
                g.drawOval(cx - 48, 9, 96, 96);
                g.setColor(Theme.OR);
                g.drawArc(cx - 53, 4, 106, 106, 30, 120);
                g.drawArc(cx - 53, 4, 106, 106, 210, 120);
                Symboles.dessiner(g, "joueur", cx - 40, 17, 80, 0);
                g.dispose();
            }
        };
        portrait.setOpaque(false);
        portrait.setAlignmentX(LEFT_ALIGNMENT);
        portrait.setPreferredSize(new Dimension(174, 115));
        portrait.setMaximumSize(new Dimension(Integer.MAX_VALUE, 115));
        interieur.add(portrait);
        interieur.add(Box.createVerticalStrut(7));
        interieur.add(label("Atticus", 23, Theme.TEXTE));
        interieur.add(label("Explorateur du manoir", 11, Theme.SECONDAIRE));
        separer(interieur);
        interieur.add(label("VITALITÉ", 10, Theme.SECONDAIRE));
        interieur.add(Box.createVerticalStrut(5));
        interieur.add(vie);
        barreVie.setStringPainted(false);
        barreVie.setAlignmentX(LEFT_ALIGNMENT);
        barreVie.setBorderPainted(false);
        barreVie.setBackground(Theme.BORDURE);
        barreVie.setForeground(Theme.VERT);
        barreVie.setPreferredSize(new Dimension(170, 7));
        barreVie.setMaximumSize(new Dimension(Integer.MAX_VALUE, 7));
        interieur.add(Box.createVerticalStrut(7));
        interieur.add(barreVie);
        separer(interieur);
        interieur.add(label("ARME ÉQUIPÉE", 10, Theme.SECONDAIRE));
        interieur.add(Box.createVerticalStrut(8));
        interieur.add(arme);
        interieur.add(Box.createVerticalStrut(5));
        interieur.add(statistiquesArme);
        separer(interieur);
        interieur.add(label("VOTRE QUÊTE", 10, Theme.OR));
        interieur.add(Box.createVerticalStrut(13));
        interieur.add(objectifTresor);
        interieur.add(Box.createVerticalStrut(9));
        interieur.add(objectifSortie);
        separer(interieur);
        interieur.add(label("EXPLORATION", 10, Theme.SECONDAIRE));
        interieur.add(Box.createVerticalStrut(9));
        interieur.add(exploration);
        interieur.add(Box.createVerticalStrut(12));
        JButton plan = Theme.bouton("Salles découvertes", false);
        plan.setAlignmentX(LEFT_ALIGNMENT);
        plan.addActionListener(e -> afficherPlan());
        interieur.add(plan);
        interieur.add(Box.createVerticalGlue());
        JScrollPane scroll = defilement(interieur);
        scroll.setPreferredSize(new Dimension(218, 400));
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDURE));
        return scroll;
    }

    private JPanel centre() {
        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setOpaque(false);
        JPanel terrain = Theme.panneau();
        terrain.setLayout(new BorderLayout());
        terrain.setBorder(BorderFactory.createLineBorder(Theme.BORDURE));
        JPanel infos = new JPanel(new BorderLayout(12, 0));
        infos.setOpaque(false);
        infos.setBorder(new EmptyBorder(16, 19, 14, 19));
        JPanel textes = vertical();
        lieu.setFont(Theme.titre(Font.PLAIN, 27));
        textes.add(lieu);
        textes.add(Box.createVerticalStrut(4));
        textes.add(coordonnees);
        infos.add(textes, BorderLayout.CENTER);
        mode.setHorizontalAlignment(SwingConstants.RIGHT);
        infos.add(mode, BorderLayout.EAST);
        terrain.add(infos, BorderLayout.NORTH);
        terrain.add(carte, BorderLayout.CENTER);

        JPanel basCarte = new JPanel(new BorderLayout(12, 10));
        basCarte.setOpaque(false);
        basCarte.setBorder(new EmptyBorder(12, 16, 12, 16));
        JPanel inspection = new JPanel(new BorderLayout(12, 0));
        inspection.setOpaque(false);
        dessinSelection.setOpaque(false);
        dessinSelection.setPreferredSize(new Dimension(51, 51));
        inspection.add(dessinSelection, BorderLayout.WEST);
        JPanel textesSelection = vertical();
        textesSelection.add(Box.createVerticalStrut(5));
        textesSelection.add(titreSelection);
        textesSelection.add(Box.createVerticalStrut(5));
        textesSelection.add(detailSelection);
        inspection.add(textesSelection, BorderLayout.CENTER);
        basCarte.add(inspection, BorderLayout.NORTH);

        JPanel controles = new JPanel(new BorderLayout(8, 0));
        controles.setOpaque(false);
        controles.add(action, BorderLayout.CENTER);
        JPanel escaliers = new JPanel(new GridLayout(1, 2, 6, 0));
        escaliers.setOpaque(false);
        escaliers.add(monter);
        escaliers.add(descendre);
        controles.add(escaliers, BorderLayout.EAST);
        basCarte.add(controles, BorderLayout.SOUTH);
        terrain.add(basCarte, BorderLayout.SOUTH);
        p.add(terrain, BorderLayout.CENTER);
        carnet = construireJournal();
        p.add(carnet, BorderLayout.SOUTH);
        return p;
    }

    private JPanel construireJournal() {
        JPanel p = Theme.panneau();
        p.setLayout(new BorderLayout(0, 6));
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.BORDURE),
                new EmptyBorder(10, 13, 10, 13)));
        p.add(label("CARNET D’AVENTURE", 10, Theme.OR), BorderLayout.NORTH);
        journal.setEditable(false);
        journal.setFocusable(false);
        journal.setBackground(Theme.PANNEAU);
        journal.setForeground(Theme.SECONDAIRE);
        journal.setFont(Theme.texte(Font.PLAIN, 12));
        journal.setBorder(null);
        JScrollPane scroll = defilement(journal);
        scroll.setPreferredSize(new Dimension(100, 77));
        p.add(scroll, BorderLayout.CENTER);
        commande.setFont(Theme.texte(Font.PLAIN, 12));
        commande.setBackground(Theme.FOND);
        commande.setForeground(Theme.TEXTE);
        commande.setCaretColor(Theme.OR);
        commande.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.BORDURE),
                new EmptyBorder(6, 9, 6, 9)));
        commande.setToolTipText("Commande libre, par exemple : ramasser clé. Entrée pour envoyer.");
        commande.getAccessibleContext().setAccessibleName("Commande libre");
        commande.addActionListener(e -> {
            String texte = commande.getText();
            commande.setText("");
            envoyer(texte);
            carte.requestFocusInWindow();
        });
        JPanel ligne = new JPanel(new BorderLayout(8, 0));
        ligne.setOpaque(false);
        ligne.add(label("Commande", 11, Theme.SECONDAIRE), BorderLayout.WEST);
        ligne.add(commande, BorderLayout.CENTER);
        p.add(ligne, BorderLayout.SOUTH);
        return p;
    }

    private JPanel colonneObjets() {
        JPanel p = Theme.panneau();
        p.setLayout(new BorderLayout(0, 12));
        p.setPreferredSize(new Dimension(282, 400));
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.BORDURE),
                new EmptyBorder(14, 12, 12, 12)));
        JPanel haut = new JPanel(new BorderLayout(0, 13));
        haut.setOpaque(false);
        JPanel entete = new JPanel(new BorderLayout());
        entete.setOpaque(false);
        entete.add(label("VOTRE ENVIRONNEMENT", 10, Theme.OR), BorderLayout.WEST);
        entete.add(capacite, BorderLayout.EAST);
        haut.add(entete, BorderLayout.NORTH);
        JPanel choix = new JPanel(new GridLayout(1, 3, 5, 0));
        choix.setOpaque(false);
        for (String nom : new String[]{"Salle", "Sac", "Groupe"}) {
            JButton bouton = Theme.bouton(nom, false);
            bouton.setBorder(new EmptyBorder(9, 5, 9, 5));
            bouton.addActionListener(e -> onglet(nom));
            boutonsOnglets.add(bouton);
            choix.add(bouton);
        }
        haut.add(choix, BorderLayout.CENTER);
        p.add(haut, BorderLayout.NORTH);
        contenuOnglets.setOpaque(false);
        contenuOnglets.add(defilement(listeSalle), "Salle");
        contenuOnglets.add(defilement(listeSac), "Sac");
        contenuOnglets.add(defilement(listeGroupe), "Groupe");
        p.add(contenuOnglets, BorderLayout.CENTER);

        combat.setOpaque(false);
        combat.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0,
                Theme.ROUGE), new EmptyBorder(13, 0, 0, 0)));
        JPanel situation = vertical();
        situation.add(label("COMBAT EN COURS", 10, Theme.ROUGE));
        situation.add(Box.createVerticalStrut(8));
        situation.add(adversaire);
        combat.add(situation, BorderLayout.NORTH);
        JPanel boutons = new JPanel(new GridLayout(2, 1, 0, 7));
        boutons.setOpaque(false);
        boutons.add(attaquer);
        boutons.add(fuir);
        combat.add(boutons, BorderLayout.CENTER);
        p.add(combat, BorderLayout.SOUTH);
        onglet("Salle");
        return p;
    }

    private void actualiser() {
        Joueur j = jeu.getJoueur();
        Salle s = j.getSalleActuelle();
        boolean changement = salleAffichee != s;
        if (changement) {
            selection = null;
            caseSelectionnee = null;
            salleAffichee = s;
            if (visitees.add(s)) afficherMessage("Lieu découvert : " + s.getNom() + " · étage " + s.getEtage() + ".");
        }
        visitees.add(s);
        lieu.setText(s.getNom());
        Position position = j.getPosition();
        coordonnees.setText("Étage " + s.getEtage() + "   /   Position " + position.get_x() + ", " + position.get_y());
        boolean enCombat = jeu.getMonstreEnCombat() != null;
        mode.setText(jeu.estTermine() ? (jeu.verifierVictoire() ? "VICTOIRE" : "DÉFAITE") : enCombat ? "EN COMBAT" : "EXPLORATION");
        mode.setForeground(enCombat ? Theme.ROUGE : Theme.VERT);
        vie.setText(j.getPointsVie() + " / " + Configuration.getPvJoueur());
        barreVie.setMaximum(Configuration.getPvJoueur());
        barreVie.setValue(j.getPointsVie());
        barreVie.setForeground(j.getPointsVie() <= Configuration.getPvJoueur() / 3 ? Theme.ROUGE : Theme.VERT);
        Arme equipee = j.getArmeEquipee();
        arme.setText(equipee == null ? "Aucune arme" : equipee.getNom());
        statistiquesArme.setText(equipee != null && equipee.getType() != null
                ? equipee.getType().getDegats() + " dégâts · " + (int) (equipee.getType().getPrecision() * 100) + " % précision"
                : Configuration.getDegatsSansArme() + " dégâts à mains nues");
        objectifTresor.setText((j.possedeTresor() ? "✓" : "○") + "  Trouver le trésor");
        objectifTresor.setForeground(j.possedeTresor() ? Theme.VERT : Theme.TEXTE);
        objectifSortie.setText((jeu.estTermine() && jeu.verifierVictoire() ? "✓" : "○") + "  Rejoindre la sortie");
        objectifSortie.setForeground(j.possedeTresor() ? Theme.OR : Theme.SECONDAIRE);
        exploration.setText(visitees.size() + " / " + maison.getSalles().size() + " salles découvertes");
        capacite.setText(j.getSac().getObjets().size() + " / " + Configuration.getCapaciteSac());
        remplirSalle();
        remplirSac();
        remplirGroupe();
        combat.setVisible(enCombat && !jeu.estTermine());
        if (enCombat) {
            Monstre m = jeu.getMonstreEnCombat();
            adversaire.setText(m.estVivant() ? m.getNom() + " · " + m.getPointsVie() + " PV" : "Des traîtres vous attaquent");
        }
        monter.setEnabled(peutUtiliserEscalier(Direction.HAUT));
        descendre.setEnabled(peutUtiliserEscalier(Direction.BAS));
        monter.setToolTipText("Placez-vous sur un escalier montant pour changer d’étage (Page précédente).");
        descendre.setToolTipText("Placez-vous sur un escalier descendant pour changer d’étage (Page suivante).");
        if (selection != null) selection = ciblesSalle().stream().filter(c -> c.element == selection.element).findFirst().orElse(null);
        if (selection == null && caseSelectionnee == null) {
            selection = ciblesSalle().stream().filter(c -> c.distance() <= 1).min(Comparator.comparingInt(Cible::distance)).orElse(null);
        }
        afficherSelection();
        carte.setEtat(maison, j);
        carte.setSelection(selection == null ? caseSelectionnee : selection.position);
        commande.setEnabled(!jeu.estTermine());
        revalidate();
        repaint();
        if (jeu.estTermine() && !finAffichee) {
            finAffichee = true;
            SwingUtilities.invokeLater(this::afficherFin);
        }
    }

    private List<Cible> ciblesSalle() {
        Salle s = jeu.getJoueur().getSalleActuelle();
        List<Cible> cibles = new ArrayList<>();
        for (Objet o : s.getObjets()) cibles.add(new Cible(o, o.getPosition(), o.getNom(), Symboles.typeObjet(o), "ramasser " + o.getNom(), "Ramasser"));
        for (Monstre m : s.getMonstres()) if (m.estVivant()) cibles.add(new Cible(m, m.getPosition(), m.getNom(), "monstre", "attaquer " + m.getNom(), "Attaquer"));
        for (PersonnageSecondaire p : s.getPersonnages()) cibles.add(new Cible(p, p.getPosition(), p.getNom(), "compagnon", "recruter " + p.getNom(), "Recruter"));
        for (Direction d : Direction.values()) for (Porte porte : s.getPortes(d)) {
            Position position = porte.getPosition(s);
            if (position == null) continue;
            boolean escalier = d == Direction.HAUT || d == Direction.BAS;
            String nom = escalier ? (d == Direction.HAUT ? "Escalier montant" : "Escalier descendant") : "Porte · " + nomDirection(d);
            String commande;
            String verbe;
            if (porte.estVerrouillee()) {
                commande = "ouvrir " + d.name();
                verbe = "Ouvrir";
            } else if (escalier && position.equals(jeu.getJoueur().getPosition())) {
                commande = d == Direction.HAUT ? "monter" : "descendre";
                verbe = "Emprunter";
            } else {
                commande = escalier ? pasVers(position) : commandeDirection(d);
                verbe = escalier ? "Rejoindre" : "Franchir";
            }
            cibles.add(new Cible(porte, position, nom, escalier ? "escalier" : "porte", commande, verbe));
        }
        return cibles;
    }

    private void remplirSalle() {
        listeSalle.removeAll();
        List<Cible> cibles = ciblesSalle();
        cibles.sort(Comparator.comparingInt(Cible::distance));
        if (cibles.isEmpty()) vide(listeSalle, "Le calme règne ici.", "Explorez les passages de la salle.");
        for (Cible c : cibles) {
            JPanel ligne = carteElement(c.type, c.nom, c.description(), () -> selectionner(c));
            JButton bouton = petitBouton(c.verbe, () -> envoyer(c.commande));
            bouton.setEnabled(c.accessible());
            bouton.setToolTipText(c.accessible() ? c.verbe + " « " + c.nom + " »" : raisonIndisponible(c));
            ligne.add(bouton, BorderLayout.SOUTH);
            ajouterCarte(listeSalle, ligne);
        }
        if (maison.estSortie(jeu.getJoueur().getSalleActuelle())) {
            ajouterCarte(listeSalle, carteElement("sortie", "La sortie du manoir", "Atteignez-la avec le trésor.", () -> {
                selection = null;
                caseSelectionnee = maison.getPositionSortie();
                afficherSelection();
                carte.setSelection(caseSelectionnee);
            }));
        }
        listeSalle.add(Box.createVerticalGlue());
    }

    private void remplirSac() {
        listeSac.removeAll();
        List<Objet> objets = jeu.getJoueur().getSac().getObjets();
        if (objets.isEmpty()) vide(listeSac, "Votre sac est vide.", "Ramassez les objets à proximité.");
        for (Objet o : objets) {
            String description = o instanceof Nourriture ? "+ " + ((Nourriture) o).getPv() + " points de vie" : o.getDescription();
            boolean equipe = o == jeu.getJoueur().getArmeEquipee();
            JPanel ligne = carteElement(Symboles.typeObjet(o), o.getNom() + (equipe ? " · équipée" : ""), description, null);
            JPanel boutons = new JPanel(new GridLayout(1, o instanceof Arme || o instanceof Nourriture ? 2 : 1, 6, 0));
            boutons.setOpaque(false);
            if (o instanceof Arme) {
                JButton equiper = petitBouton(equipe ? "Équipée" : "Équiper", () -> envoyer("equiper " + o.getNom()));
                equiper.setEnabled(!equipe && !jeu.estTermine());
                boutons.add(equiper);
            } else if (o instanceof Nourriture) {
                JButton manger = petitBouton("Consommer", () -> envoyer("consommer " + o.getNom()));
                manger.setEnabled(!jeu.estTermine() && jeu.getMonstreEnCombat() == null);
                boutons.add(manger);
            }
            JButton deposer = petitBouton("Déposer", () -> envoyer("deposer " + o.getNom()));
            deposer.setEnabled(!jeu.estTermine() && jeu.getMonstreEnCombat() == null);
            boutons.add(deposer);
            ligne.add(boutons, BorderLayout.SOUTH);
            ajouterCarte(listeSac, ligne);
        }
        listeSac.add(Box.createVerticalGlue());
    }

    private void remplirGroupe() {
        listeGroupe.removeAll();
        List<PersonnageSecondaire> groupe = jeu.getJoueur().getGroupe();
        if (groupe.isEmpty()) vide(listeGroupe, "Vous voyagez seul.", "Recrutez un personnage voisin pour vous accompagner.");
        for (PersonnageSecondaire p : groupe) {
            String camp = !p.estRevele() ? "Camp inconnu" : p.estAllie() ? "Allié" : "Traître révélé";
            ajouterCarte(listeGroupe, carteElement("compagnon", p.getNom(), p.getPointsVie() + " PV · " + camp, null));
        }
        listeGroupe.add(Box.createVerticalGlue());
    }

    private JPanel carteElement(String symbole, String nom, String description, Runnable selectionner) {
        JPanel p = new JPanel(new BorderLayout(8, 9));
        p.setBackground(Theme.FOND);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.BORDURE), new EmptyBorder(10, 10, 10, 10)));
        JPanel contenu = new JPanel(new BorderLayout(9, 0));
        contenu.setOpaque(false);
        JPanel icone = new JPanel() {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                Symboles.dessiner(g, symbole, 0, 0, 32, 0);
                g.dispose();
            }
        };
        icone.setOpaque(false);
        icone.setPreferredSize(new Dimension(32, 35));
        contenu.add(icone, BorderLayout.WEST);
        JPanel texte = vertical();
        JLabel titre = label(nom, 12, Theme.TEXTE);
        titre.setToolTipText(nom);
        texte.add(titre);
        texte.add(Box.createVerticalStrut(5));
        JLabel detail = label("<html><div style='width:135px'>" + html(description) + "</div></html>", 11, Theme.SECONDAIRE);
        texte.add(detail);
        contenu.add(texte, BorderLayout.CENTER);
        p.add(contenu, BorderLayout.CENTER);
        if (selectionner != null) {
            MouseAdapter clic = new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { selectionner.run(); }
            };
            for (Component composant : new Component[]{p, contenu, icone, texte, titre, detail}) {
                composant.addMouseListener(clic);
                composant.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
        }
        return p;
    }

    private void choisirCase(Position p) {
        List<Cible> cibles = ciblesSalle();
        Cible cible = cibles.stream().filter(c -> c.position.equals(p)).findFirst().orElse(null);
        if (cible != null) {
            selectionner(cible);
            return;
        }
        selection = null;
        caseSelectionnee = p;
        Position actuelle = jeu.getJoueur().getPosition();
        if (actuelle.distance(p) == 1 && !jeu.estTermine()) {
            if (p.get_x() < actuelle.get_x()) envoyer("q");
            else if (p.get_x() > actuelle.get_x()) envoyer("d");
            else if (p.get_y() < actuelle.get_y()) envoyer("z");
            else envoyer("s");
        } else {
            afficherSelection();
            carte.setSelection(p);
        }
        carte.requestFocusInWindow();
    }

    private String pasVers(Position p) {
        Position actuelle = jeu.getJoueur().getPosition();
        if (p.get_x() < actuelle.get_x()) return "q";
        if (p.get_x() > actuelle.get_x()) return "d";
        return p.get_y() < actuelle.get_y() ? "z" : "s";
    }

    private static String commandeDirection(Direction d) {
        return switch (d) {
            case NORD -> "z";
            case SUD -> "s";
            case EST -> "d";
            case OUEST -> "q";
            case HAUT -> "monter";
            case BAS -> "descendre";
        };
    }

    private void selectionner(Cible c) {
        selection = c;
        caseSelectionnee = null;
        afficherSelection();
        carte.setSelection(c.position);
        carte.requestFocusInWindow();
    }

    private void afficherSelection() {
        if (selection != null) {
            titreSelection.setText(selection.nom);
            detailSelection.setText(selection.description());
            action.setText(selection.verbe + " · E");
            action.setEnabled(selection.accessible());
            action.setToolTipText(selection.accessible() ? selection.commande : raisonIndisponible(selection));
        } else if (caseSelectionnee != null && maison.estSortie(jeu.getJoueur().getSalleActuelle())
                && caseSelectionnee.equals(maison.getPositionSortie())) {
            titreSelection.setText("La sortie du manoir");
            detailSelection.setText(jeu.getJoueur().possedeTresor() ? "Rejoignez cette case avec le trésor." : "Trouvez d’abord le trésor.");
            action.setText("Explorez le manoir");
            action.setEnabled(false);
        } else {
            titreSelection.setText("À vous de tracer votre chemin");
            detailSelection.setText("Sélectionnez un objet, une porte ou un personnage.");
            action.setText("Interagir · E");
            action.setEnabled(false);
        }
        dessinSelection.repaint();
    }

    private String typeSelection() {
        return selection == null ? "joueur" : selection.type;
    }

    private void interagir() {
        if (selection != null && selection.accessible()) envoyer(selection.commande);
    }

    private String raisonIndisponible(Cible c) {
        if (jeu.estTermine()) return "La partie est terminée.";
        if (jeu.getMonstreEnCombat() != null) return "Terminez le combat ou prenez la fuite.";
        if (c.element instanceof Objet && jeu.getJoueur().getSac().estPlein()) return "Votre sac est plein : déposez ou consommez un objet.";
        if (c.commande.equals("monter") || c.commande.equals("descendre")) return "Placez-vous sur l’escalier.";
        return "Approchez-vous : " + c.distance() + " cases de distance.";
    }

    private boolean peutUtiliserEscalier(Direction d) {
        if (jeu.estTermine() || jeu.getMonstreEnCombat() != null) return false;
        Salle s = jeu.getJoueur().getSalleActuelle();
        return s.getPortes(d).stream().anyMatch(p -> !p.estVerrouillee()
                && jeu.getJoueur().getPosition().equals(p.getPosition(s)));
    }

    /** Un point d’entrée unique pour les boutons, le clavier et le champ libre. */
    public void envoyer(String texte) {
        if (texte == null || texte.isBlank() || jeu.estTermine()) return;
        if (texte.trim().equalsIgnoreCase("quitter")) { pause(); return; }
        traitement = true;
        try {
            controleur.traiterCommande(texte);
        } finally {
            traitement = false;
            actualiser();
            carte.requestFocusInWindow();
        }
    }

    private void installerRaccourcis() {
        raccourci("UP", "nord", () -> envoyer("z"));
        raccourci("DOWN", "sud", () -> envoyer("s"));
        raccourci("LEFT", "ouest", () -> envoyer("q"));
        raccourci("RIGHT", "est", () -> envoyer("d"));
        for (String touche : new String[]{"Z", "Q", "S", "D"}) raccourci(touche, touche, () -> envoyer(touche.toLowerCase(java.util.Locale.ROOT)));
        raccourci("E", "interagir", this::interagir);
        raccourci("SPACE", "attaquer", () -> { if (jeu.getMonstreEnCombat() != null) envoyer("attaquer"); });
        raccourci("I", "inventaire", () -> onglet(ongletActif.equals("Sac") ? "Salle" : "Sac"));
        raccourci("PAGE_UP", "monter", () -> envoyer("monter"));
        raccourci("PAGE_DOWN", "descendre", () -> envoyer("descendre"));
        raccourci("ESCAPE", "menu", this::pause);
        raccourci("F1", "aide", this::afficherAide);
        raccourci("typed ?", "aide-question", this::afficherAide);
        raccourci("ENTER", "commande", this::saisirCommande);
    }

    private void raccourci(String touche, String nom, Runnable action) {
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(touche), nom);
        getActionMap().put(nom, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                Component focus = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
                if (focus instanceof JTextComponent texte && texte.isEditable() && !touche.equals("ESCAPE")) return;
                action.run();
            }
        });
    }

    private void onglet(String nom) {
        ongletActif = nom;
        onglets.show(contenuOnglets, nom);
        for (JButton bouton : boutonsOnglets) {
            bouton.setForeground(bouton.getText().equals(nom) ? Theme.OR : Theme.SECONDAIRE);
        }
        carte.requestFocusInWindow();
    }

    private void choisirFuite() {
        if (jeu.getMonstreEnCombat() == null || jeu.estTermine()) return;
        String[] choix = {"Nord", "Est", "Sud", "Ouest", "Rester"};
        int reponse = JOptionPane.showOptionDialog(this,
                "Choisissez une direction libre qui vous éloigne de l’ennemi.", "Prendre la fuite",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, choix, choix[4]);
        if (reponse >= 0 && reponse < 4) envoyer("fuir " + new String[]{"NORD", "EST", "SUD", "OUEST"}[reponse]);
        carte.requestFocusInWindow();
    }

    private void saisirCommande() {
        if (jeu.estTermine()) return;
        if (carnet.isVisible()) commande.requestFocusInWindow();
        else {
            String texte = JOptionPane.showInputDialog(this, "Saisissez une commande du jeu :", "Commande libre", JOptionPane.PLAIN_MESSAGE);
            if (texte != null) envoyer(texte);
        }
    }

    private void afficherCarnet() {
        JTextPane copie = new JTextPane(journal.getStyledDocument());
        copie.setEditable(false);
        copie.setBackground(Theme.PANNEAU);
        copie.setFont(Theme.texte(Font.PLAIN, 13));
        JScrollPane scroll = defilement(copie);
        scroll.setPreferredSize(new Dimension(550, 330));
        copie.setCaretPosition(copie.getDocument().getLength());
        JOptionPane.showMessageDialog(this, scroll, "Carnet d’aventure", JOptionPane.PLAIN_MESSAGE);
        carte.requestFocusInWindow();
    }

    private void afficherStatut() {
        Joueur j = jeu.getJoueur();
        String texte = "Atticus\n\nVitalité : " + j.getPointsVie() + " / " + Configuration.getPvJoueur()
                + " PV\nArme équipée : " + (j.getArmeEquipee() == null ? "Aucune" : j.getArmeEquipee().getNom())
                + "\nTrésor : " + (j.possedeTresor() ? "Trouvé" : "À retrouver")
                + "\nObjectif : rejoindre la sortie avec le trésor.\n\n"
                + visitees.size() + " / " + maison.getSalles().size() + " salles découvertes\n"
                + j.getGroupe().size() + " compagnon(s) dans votre groupe";
        JOptionPane.showMessageDialog(this, texte, "Votre aventurier", JOptionPane.PLAIN_MESSAGE);
        carte.requestFocusInWindow();
    }

    private void pause() {
        String[] choix = {"Reprendre", "Choisir une maison"};
        int reponse = JOptionPane.showOptionDialog(this, "Les Aventures d’Atticus", "Menu",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, choix, choix[0]);
        if (reponse == 1) accueil.run();
        else carte.requestFocusInWindow();
    }

    private void afficherAide() {
        JTextArea texte = new JTextArea(
                "VOTRE QUÊTE\nTrouvez le trésor, puis rejoignez la case de sortie en vie.\n\n"
                + "EXPLORER\nFlèches ou Z Q S D : se déplacer d’une case.\n"
                + "Un clic sur une case libre voisine permet aussi de s’y déplacer.\n"
                + "Cliquez un objet, un personnage ou une porte pour l’examiner.\n"
                + "E : effectuer l’action proposée sur la sélection.\n\n"
                + "VOTRE SAC\nI : ouvrir le sac. Les boutons permettent d’équiper une arme,\n"
                + "de consommer de la nourriture ou de déposer un objet.\n"
                + "Les clés correspondantes sont consommées à l’ouverture des portes.\n\n"
                + "COMBATTRE\nApprochez-vous à une case, puis cliquez sur Attaquer.\n"
                + "Espace ou Attaquer : poursuivre le combat.\n"
                + "Fuir : choisir une direction pour s’éloigner de l’ennemi.\n"
                + "Le camp des compagnons se révèle au premier combat.\n\n"
                + "CHANGER D’ÉTAGE\nPlacez-vous sur l’escalier, puis utilisez Monter / Descendre\n"
                + "ou Page précédente / Page suivante.\n\n"
                + "Entrée : saisir une commande libre. Échap : menu. F1 ou ? : aide.");
        texte.setEditable(false);
        texte.setFont(Theme.texte(Font.PLAIN, 13));
        texte.setForeground(Theme.TEXTE);
        texte.setBackground(Theme.PANNEAU);
        texte.setBorder(new EmptyBorder(15, 18, 15, 18));
        JScrollPane scroll = defilement(texte);
        scroll.setPreferredSize(new Dimension(540, 510));
        JOptionPane.showMessageDialog(this, scroll, "Comment jouer", JOptionPane.PLAIN_MESSAGE);
        carte.requestFocusInWindow();
    }

    private void afficherPlan() {
        JPanel liste = liste();
        visitees.stream().sorted(Comparator.comparingInt(Salle::getEtage).thenComparing(Salle::getNom)).forEach(s -> {
            StringBuilder passages = new StringBuilder();
            for (Direction d : Direction.values()) for (Porte p : s.getPortes(d)) {
                Salle autre = p.autreCote(s);
                if (!passages.isEmpty()) passages.append(" · ");
                passages.append(nomDirection(d)).append(" : ");
                passages.append(autre != null && visitees.contains(autre) ? autre.getNom() : "inexploré");
                if (p.estVerrouillee()) passages.append(" (verrouillé)");
            }
            String nom = s.getNom() + " · étage " + s.getEtage();
            if (s == jeu.getJoueur().getSalleActuelle()) nom += " · vous êtes ici";
            ajouterCarte(liste, carteElement("porte", nom, passages.isEmpty() ? "Aucun passage répertorié." : passages.toString(), null));
        });
        JScrollPane scroll = defilement(liste);
        scroll.setPreferredSize(new Dimension(490, 400));
        JOptionPane.showMessageDialog(this, scroll, "Salles découvertes", JOptionPane.PLAIN_MESSAGE);
        carte.requestFocusInWindow();
    }

    private void afficherFin() {
        if (!isShowing()) return;
        boolean victoire = jeu.verifierVictoire();
        JPanel message = vertical();
        message.setBorder(new EmptyBorder(12, 12, 12, 12));
        JLabel titre = label(victoire ? "Le manoir a livré son secret." : "L’aventure s’arrête ici.", 27, victoire ? Theme.OR : Theme.ROUGE);
        titre.setFont(Theme.titre(Font.PLAIN, 27));
        message.add(titre);
        message.add(Box.createVerticalStrut(14));
        message.add(label(victoire ? "Vous avez retrouvé le trésor et atteint la sortie." : "Atticus a perdu tous ses points de vie.", 14, Theme.TEXTE));
        message.add(Box.createVerticalStrut(10));
        message.add(label(visitees.size() + " salles découvertes · " + jeu.getJoueur().getPointsVie() + " PV restants", 12, Theme.SECONDAIRE));
        String[] choix = {"Nouvelle aventure", "Revoir la partie"};
        int reponse = JOptionPane.showOptionDialog(this, message, victoire ? "Victoire !" : "Défaite",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, choix, choix[0]);
        if (reponse == 0) accueil.run();
    }

    @Override public void afficherMessage(String message) {
        dernierMessage.setText(message);
        Color couleur = message.contains("impossible") || message.contains("refusée") || message.contains("introuvable")
                ? Theme.ROUGE : message.contains("ramassé") || message.contains("rejoint") || message.contains("découvert")
                ? Theme.OR : Theme.SECONDAIRE;
        dernierMessage.setForeground(couleur);
        // Le dernier déplacement reste dans la barre d’état, pour garder un carnet lisible.
        if (message.equals("Déplacement réussi !")) return;
        SimpleAttributeSet style = new SimpleAttributeSet();
        StyleConstants.setForeground(style, couleur);
        try {
            javax.swing.text.StyledDocument document = journal.getStyledDocument();
            document.insertString(document.getLength(), "›  " + message + "\n", style);
            while (document.getDefaultRootElement().getElementCount() > 150) {
                int fin = document.getDefaultRootElement().getElement(0).getEndOffset();
                document.remove(0, fin);
            }
            journal.setCaretPosition(document.getLength());
        } catch (BadLocationException e) {
            throw new IllegalStateException("Impossible de mettre à jour le carnet", e);
        }
    }

    @Override public void afficherSalle(Salle salle, Joueur joueur) {
        afficherMessage(salle.getNom() + " : " + salle.getDescription());
        if (!traitement) actualiser();
    }

    @Override public void afficherSac(Joueur joueur) {
        onglet("Sac");
        if (!traitement) actualiser();
    }

    @Override public void afficherJoueur(Joueur joueur) {
        if (!traitement) actualiser();
    }

    @Override public void afficherCombat(ResultatCombat resultat) {
        afficherMessage("Tour de combat · " + resultat.getDegatsSubis() + " dégâts subis."
                + (resultat.getEnnemiTue() ? " Ennemi vaincu." : ""));
        for (PersonnageSecondaire p : resultat.getAlliesMorts()) afficherMessage(p.getNom() + " est tombé au combat.");
        if (resultat.estVictoire()) afficherMessage("Combat remporté. Vous pouvez poursuivre l’exploration.");
    }

    /** La vue reçoit ses commandes par événements et n’utilise pas de boucle bloquante. */
    @Override public String lireCommande() { return null; }
    @Override public void setMaison(Maison maison) { this.maison = maison; }
    @Override public void afficherCarte(Salle salle, Joueur joueur) { if (!traitement) actualiser(); }

    private final class Cible {
        final Object element;
        final Position position;
        final String nom;
        final String type;
        final String commande;
        final String verbe;

        Cible(Object element, Position position, String nom, String type, String commande, String verbe) {
            this.element = element;
            this.position = position;
            this.nom = nom;
            this.type = type;
            this.commande = commande;
            this.verbe = verbe;
        }

        int distance() { return position == null ? Integer.MAX_VALUE : position.distance(jeu.getJoueur().getPosition()); }

        boolean accessible() {
            if (jeu.estTermine()) return false;
            if (jeu.getMonstreEnCombat() != null) return element == jeu.getMonstreEnCombat();
            if (commande.equals("monter") || commande.equals("descendre")) return distance() == 0;
            if (verbe.equals("Franchir") || verbe.equals("Rejoindre")) return distance() == 1;
            if (element instanceof Monstre || element instanceof PersonnageSecondaire) return distance() == 1;
            if (element instanceof Objet && jeu.getJoueur().getSac().estPlein()) return false;
            return distance() <= 1;
        }

        String description() {
            String proximite = distance() <= 1 ? "À portée" : "À " + distance() + " cases";
            if (element instanceof Nourriture) return proximite + " · +" + ((Nourriture) element).getPv() + " PV";
            if (element instanceof Arme && ((Arme) element).getType() != null) return proximite + " · " + ((Arme) element).getType().getDegats() + " dégâts";
            if (element instanceof Personnage) return proximite + " · " + ((Personnage) element).getPointsVie() + " PV";
            if (element instanceof Porte) return proximite + " · " + (((Porte) element).estVerrouillee() ? "Verrouillée" : "Passage libre");
            return proximite + " · " + (element instanceof Tresor ? "L’objet de votre quête" : element instanceof Cle ? "Ouvre une porte correspondante" : "Objet à ramasser");
        }
    }

    private static JLabel label(String texte, int taille, Color couleur) {
        JLabel label = new JLabel(texte);
        label.setFont(Theme.texte(Font.PLAIN, taille));
        label.setForeground(couleur);
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    private static JPanel vertical() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setAlignmentX(LEFT_ALIGNMENT);
        return panel;
    }

    private static JPanel liste() {
        JPanel panel = vertical();
        panel.setBackground(Theme.PANNEAU);
        panel.setOpaque(true);
        return panel;
    }

    private static JScrollPane defilement(Component composant) {
        JScrollPane scroll = new JScrollPane(composant);
        scroll.setBorder(null);
        scroll.setBackground(Theme.PANNEAU);
        scroll.getViewport().setBackground(Theme.PANNEAU);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(6, 0));
        scroll.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                thumbColor = Theme.BORDURE;
                trackColor = Theme.PANNEAU;
            }
            @Override protected JButton createDecreaseButton(int orientation) { return sansFleche(); }
            @Override protected JButton createIncreaseButton(int orientation) { return sansFleche(); }
            private JButton sansFleche() {
                JButton bouton = new JButton();
                bouton.setPreferredSize(new Dimension(0, 0));
                bouton.setMinimumSize(new Dimension(0, 0));
                bouton.setMaximumSize(new Dimension(0, 0));
                return bouton;
            }
        });
        return scroll;
    }

    private static void separer(JPanel p) {
        p.add(Box.createVerticalStrut(19));
        JSeparator separateur = new JSeparator();
        separateur.setAlignmentX(LEFT_ALIGNMENT);
        separateur.setForeground(Theme.BORDURE);
        separateur.setBackground(Theme.BORDURE);
        separateur.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        p.add(separateur);
        p.add(Box.createVerticalStrut(17));
    }

    private static JButton petitBouton(String texte, Runnable action) {
        JButton bouton = Theme.bouton(texte, false);
        bouton.setFont(Theme.texte(Font.PLAIN, 11));
        bouton.setBorder(new EmptyBorder(8, 9, 8, 9));
        bouton.addActionListener(e -> action.run());
        return bouton;
    }

    private static void ajouterCarte(JPanel liste, JPanel carte) {
        carte.setAlignmentX(LEFT_ALIGNMENT);
        carte.setMaximumSize(new Dimension(Integer.MAX_VALUE, carte.getPreferredSize().height));
        liste.add(carte);
        liste.add(Box.createVerticalStrut(9));
    }

    private static void vide(JPanel panel, String titre, String detail) {
        JPanel message = vertical();
        message.setBorder(new EmptyBorder(20, 7, 12, 7));
        message.add(label(titre, 14, Theme.TEXTE));
        message.add(Box.createVerticalStrut(9));
        message.add(label("<html><div style='width:160px'>" + html(detail) + "</div></html>", 12, Theme.SECONDAIRE));
        panel.add(message);
    }

    private static String nomDirection(Direction d) {
        return switch (d) {
            case NORD -> "Nord";
            case SUD -> "Sud";
            case EST -> "Est";
            case OUEST -> "Ouest";
            case HAUT -> "Haut";
            case BAS -> "Bas";
        };
    }

    private static String html(String texte) {
        return texte == null ? "" : texte.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
