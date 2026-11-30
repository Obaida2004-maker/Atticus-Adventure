package graphique;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.LinearGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;

/** Choix de la maison avant de créer une partie; aucun état du jeu n'est modifié ici. */
public final class AccueilPanel extends JPanel {
    private Path selection;
    private JLabel titrePrincipal;
    private JLabel nomAtticus;
    private Box.Filler espaceAvantChoix;
    private Box.Filler espaceAvantBouton;
    private boolean modeCompact;

    public AccueilPanel(List<Path> maisons, Consumer<Path> demarrer) {
        super(new BorderLayout(0, 14));
        setBackground(Theme.FOND);
        setBorder(BorderFactory.createEmptyBorder(22, 34, 20, 34));

        JPanel entete = transparent(new BorderLayout());
        entete.add(label("A  /  ATTICUS", Theme.texte(Font.BOLD, 13), Theme.OR), BorderLayout.WEST);
        JLabel edition = label("LE MANOIR VOUS ATTEND", Theme.texte(Font.PLAIN, 10), Theme.SECONDAIRE);
        edition.setHorizontalAlignment(SwingConstants.RIGHT);
        entete.add(edition, BorderLayout.EAST);
        entete.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        add(entete, BorderLayout.NORTH);

        JPanel centre = transparent(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.weightx = .54;
        c.weighty = 1;
        c.fill = GridBagConstraints.BOTH;
        c.insets = new Insets(0, 0, 0, 22);
        centre.add(contenu(maisons, demarrer), c);
        c.gridx = 1;
        c.weightx = .46;
        c.insets = new Insets(0, 0, 0, 0);
        centre.add(new ManoirPanel(), c);
        add(centre, BorderLayout.CENTER);

        JPanel pied = transparent(new BorderLayout(12, 0));
        pied.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDURE),
                BorderFactory.createEmptyBorder(13, 0, 0, 0)));
        pied.add(label("Z Q S D  /  FLÈCHES   Se déplacer", Theme.texte(Font.PLAIN, 11), Theme.SECONDAIRE), BorderLayout.WEST);
        pied.add(label("Explorez. Trouvez le trésor. Rejoignez la sortie.", Theme.texte(Font.PLAIN, 11), Theme.SECONDAIRE), BorderLayout.EAST);
        add(pied, BorderLayout.SOUTH);
    }

    @Override public void paint(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        super.paint(g);
        g.dispose();
    }

    @Override public void doLayout() {
        boolean compact = getHeight() < 660;
        if (compact != modeCompact && titrePrincipal != null) {
            modeCompact = compact;
            titrePrincipal.setFont(Theme.titre(Font.PLAIN, compact ? 40 : 47));
            nomAtticus.setFont(Theme.titre(Font.ITALIC, compact ? 46 : 55));
            redimensionnerEspace(espaceAvantChoix, compact ? 13 : 23);
            redimensionnerEspace(espaceAvantBouton, compact ? 11 : 17);
            titrePrincipal.getParent().invalidate();
        }
        super.doLayout();
    }

    private static void redimensionnerEspace(Box.Filler espace, int hauteur) {
        espace.changeShape(new Dimension(0, hauteur), new Dimension(0, hauteur),
                new Dimension(Short.MAX_VALUE, hauteur));
    }

    private JPanel contenu(List<Path> maisons, Consumer<Path> demarrer) {
        JPanel contenu = transparent(null);
        contenu.setLayout(new BoxLayout(contenu, BoxLayout.Y_AXIS));
        contenu.setMinimumSize(new Dimension(365, 510));
        ajouter(contenu, label("UNE AVENTURE, CASE APRÈS CASE", Theme.texte(Font.BOLD, 10), Theme.OR));
        contenu.add(Box.createVerticalStrut(12));
        titrePrincipal = label("Les Aventures", Theme.titre(Font.PLAIN, 47), Theme.TEXTE);
        nomAtticus = label("d’Atticus.", Theme.titre(Font.ITALIC, 55), Theme.OR);
        ajouter(contenu, titrePrincipal);
        ajouter(contenu, nomAtticus);
        contenu.add(Box.createVerticalStrut(10));
        JLabel description = label("<html>Un manoir mystérieux. Des rencontres inattendues.<br>Un trésor à retrouver… et un chemin pour revenir.</html>",
                Theme.texte(Font.PLAIN, 13), Theme.SECONDAIRE);
        ajouter(contenu, description);
        espaceAvantChoix = (Box.Filler) Box.createVerticalStrut(23);
        contenu.add(espaceAvantChoix);
        ajouter(contenu, label("CHOISISSEZ VOTRE MAISON", Theme.texte(Font.BOLD, 10), Theme.SECONDAIRE));
        contenu.add(Box.createVerticalStrut(10));

        JPanel choix = transparent(null);
        choix.setLayout(new BoxLayout(choix, BoxLayout.Y_AXIS));
        ButtonGroup groupe = new ButtonGroup();
        for (int i = 0; i < maisons.size(); i++) {
            Path chemin = maisons.get(i);
            String nom = chemin.getFileName().toString().replaceFirst("\\.txt$", "");
            MaisonBouton bouton = new MaisonBouton(nom, i + 1);
            bouton.setAlignmentX(LEFT_ALIGNMENT);
            bouton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));
            bouton.setPreferredSize(new Dimension(390, 65));
            bouton.addActionListener(event -> selection = chemin);
            groupe.add(bouton);
            choix.add(bouton);
            if (i < maisons.size() - 1) choix.add(Box.createVerticalStrut(7));
            if (i == 0) {
                bouton.setSelected(true);
                selection = chemin;
            }
        }
        choix.setAlignmentX(LEFT_ALIGNMENT);
        if (maisons.size() > 3) {
            javax.swing.JScrollPane defilement = new javax.swing.JScrollPane(choix);
            defilement.setOpaque(false);
            defilement.getViewport().setOpaque(false);
            defilement.setBorder(null);
            defilement.setPreferredSize(new Dimension(390, 209));
            defilement.setMaximumSize(new Dimension(Integer.MAX_VALUE, 209));
            defilement.setAlignmentX(LEFT_ALIGNMENT);
            contenu.add(defilement);
        } else contenu.add(choix);
        espaceAvantBouton = (Box.Filler) Box.createVerticalStrut(17);
        contenu.add(espaceAvantBouton);
        JButton commencer = Theme.bouton("Commencer l’aventure     →", true);
        commencer.setAlignmentX(LEFT_ALIGNMENT);
        commencer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 47));
        commencer.setPreferredSize(new Dimension(390, 47));
        commencer.setEnabled(selection != null);
        commencer.addActionListener(event -> {
            if (selection != null) demarrer.accept(selection);
        });
        contenu.add(commencer);
        contenu.add(Box.createVerticalStrut(10));
        ajouter(contenu, label(maisons.isEmpty() ? "Aucune carte trouvée dans src/maisons." : "À la souris ou au clavier · Combat au tour par tour", Theme.texte(Font.PLAIN, 10), Theme.SECONDAIRE));
        contenu.add(Box.createVerticalGlue());
        return contenu;
    }

    private static void ajouter(JPanel panel, javax.swing.JComponent composant) {
        composant.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(composant);
    }

    private static JPanel transparent(java.awt.LayoutManager disposition) {
        JPanel p = new JPanel(disposition);
        p.setOpaque(false);
        return p;
    }

    private static JLabel label(String texte, Font font, Color couleur) {
        JLabel label = new JLabel(texte);
        label.setFont(font);
        label.setForeground(couleur);
        return label;
    }

    /** Les éléments décoratifs d'une carte laissent les clics au bouton parent. */
    private static JLabel labelMaison(String texte, Font font, Color couleur) {
        JLabel label = new JLabel(texte) {
            @Override public boolean contains(int x, int y) { return false; }
        };
        label.setFont(font);
        label.setForeground(couleur);
        return label;
    }

    private static final class MaisonBouton extends JToggleButton {
        MaisonBouton(String nom, int numero) {
            super();
            setLayout(new BorderLayout(12, 0));
            setBorder(BorderFactory.createEmptyBorder(10, 13, 10, 13));
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            getAccessibleContext().setAccessibleName("Choisir " + nom);
            JLabel chiffre = labelMaison(String.format("%02d", numero), Theme.titre(Font.PLAIN, 23), Theme.OR);
            chiffre.setPreferredSize(new Dimension(35, 40));
            add(chiffre, BorderLayout.WEST);
            JPanel lignes = new JPanel(new BorderLayout(0, 4)) {
                @Override public boolean contains(int x, int y) { return false; }
            };
            lignes.setOpaque(false);
            String titre = nom.isEmpty() ? nom : nom.substring(0, 1).toUpperCase(Locale.FRENCH) + nom.substring(1);
            lignes.add(labelMaison(titre, Theme.texte(Font.BOLD, 13), Theme.TEXTE), BorderLayout.NORTH);
            String detail = switch (nom.toLowerCase(Locale.FRENCH)) {
                case "maison facile" -> "Un étage · Pour découvrir l’aventure";
                case "maison moyenne" -> "Deux étages · Poussez l’exploration";
                case "maison difficile" -> "Trois étages · Relevez le défi";
                default -> "Une maison à explorer";
            };
            lignes.add(labelMaison(detail, Theme.texte(Font.PLAIN, 11), Theme.SECONDAIRE), BorderLayout.SOUTH);
            add(lignes, BorderLayout.CENTER);
            JLabel fleche = labelMaison("→", Theme.texte(Font.PLAIN, 21), Theme.OR);
            add(fleche, BorderLayout.EAST);
        }

        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(isSelected() ? new Color(0x272a27) : getModel().isRollover() ? new Color(0x20272d) : Theme.PANNEAU);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g.setStroke(new BasicStroke(hasFocus() ? 2 : 1));
            g.setColor(isSelected() || hasFocus() ? Theme.OR : Theme.BORDURE);
            g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 11, 11);
            if (isSelected()) {
                g.setColor(Theme.OR);
                g.fillRoundRect(0, 14, 3, getHeight() - 28, 3, 3);
            }
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    /** Illustration vectorielle originale, indépendante de la grille et des règles du jeu. */
    private static final class ManoirPanel extends JPanel {
        ManoirPanel() {
            setOpaque(false);
            setMinimumSize(new Dimension(270, 400));
            setPreferredSize(new Dimension(400, 530));
            getAccessibleContext().setAccessibleName("Illustration d’un manoir sous la lune");
        }

        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            double sx = getWidth() / 440.0;
            double sy = getHeight() / 560.0;
            g.scale(sx, sy);
            g.setPaint(new GradientPaint(0, 0, new Color(0x1a2328), 440, 560, new Color(0x12171b)));
            g.fill(new RoundRectangle2D.Double(0, 0, 440, 560, 24, 24));
            g.setColor(new Color(0x2d383d));
            g.draw(new RoundRectangle2D.Double(.5, .5, 439, 559, 24, 24));
            g.setClip(new RoundRectangle2D.Double(1, 1, 438, 558, 23, 23));

            // Halo et lune.
            for (int r = 130; r > 25; r -= 3) {
                g.setColor(new Color(213, 173, 105, 1));
                g.fill(new Ellipse2D.Double(304 - r, 114 - r, r * 2, r * 2));
            }
            g.setColor(new Color(0xdfc493));
            g.fillOval(276, 84, 57, 57);
            g.setColor(new Color(0x202b2e));
            g.fillOval(263, 74, 57, 57);
            g.setColor(new Color(0xc5b58d));
            int[][] etoiles = {{46,91},{124,43},{207,106},{381,52},{357,191},{61,186},{183,66},{394,141},{91,33},{245,35}};
            for (int[] e : etoiles) {
                g.fillOval(e[0], e[1], 2, 2);
                if (e[0] % 2 == 0) {
                    g.drawLine(e[0] - 2, e[1] + 1, e[0] + 4, e[1] + 1);
                    g.drawLine(e[0] + 1, e[1] - 2, e[0] + 1, e[1] + 4);
                }
            }
            g.setColor(new Color(0x293338));
            g.drawArc(42, 20, 353, 353, 17, 146);
            g.drawArc(53, 31, 331, 331, 20, 140);
            // Collines en plusieurs plans.
            forme(g, new Color(0x1e2a2d), new int[]{-30,70,137,204,288,346,470,470,-30}, new int[]{343,262,301,248,282,236,331,560,560});
            forme(g, new Color(0x182225), new int[]{-30,52,144,232,316,401,470,470,-30}, new int[]{383,334,357,315,352,308,370,560,560});

            // Ombre du manoir, murs et toitures.
            g.setColor(new Color(0x10191d));
            g.fillOval(47, 386, 355, 55);
            g.setColor(new Color(0x253035));
            g.fillRect(97, 262, 241, 132);
            g.fillRect(79, 230, 58, 169);
            g.fillRect(298, 239, 58, 160);
            g.fillRect(178, 212, 77, 183);
            forme(g, new Color(0x111a1e), new int[]{69,108,147}, new int[]{236,160,236});
            forme(g, new Color(0x111a1e), new int[]{287,327,367}, new int[]{246,174,246});
            forme(g, new Color(0x111a1e), new int[]{161,216,272}, new int[]{220,133,220});
            forme(g, new Color(0x172126), new int[]{131,178,178,131}, new int[]{270,229,260,300});
            forme(g, new Color(0x172126), new int[]{255,300,300,255}, new int[]{229,270,300,260});

            g.setColor(new Color(0x55605c));
            g.setStroke(new BasicStroke(1));
            g.drawLine(79, 236, 108, 177);
            g.drawLine(178, 213, 216, 151);
            g.drawLine(298, 239, 327, 191);
            g.drawLine(79, 239, 79, 391);
            g.drawLine(178, 222, 178, 391);
            g.drawLine(298, 247, 298, 391);
            g.setColor(new Color(0x344147));
            for (int y = 280; y < 394; y += 19) {
                g.drawLine(88, y, 126, y);
                g.drawLine(306, y, 348, y);
                g.drawLine(186, y + 3, 246, y + 3);
            }
            for (int x : new int[]{99, 158, 216, 274, 327}) {
                fenetre(g, x - 7, 287, 14, 25, true);
                fenetre(g, x - 7, 337, 14, 25, x != 158);
            }
            fenetre(g, 207, 237, 18, 27, true);
            fenetre(g, 100, 247, 14, 23, false);
            fenetre(g, 319, 252, 14, 23, true);
            g.setColor(new Color(0x0c1418));
            g.fillRoundRect(199, 350, 35, 57, 31, 31);
            g.setColor(Theme.OR);
            g.drawArc(199, 350, 34, 31, 0, 180);
            g.drawLine(199, 365, 199, 405);
            g.drawLine(233, 365, 233, 405);
            g.fillOval(225, 378, 3, 3);

            // Allée et balustrades.
            g.setPaint(new LinearGradientPaint(0, 399, 0, 495,
                    new float[]{0, 1}, new Color[]{new Color(0x685c43), new Color(0x172125)}));
            forme(g, null, new int[]{199,233,300,140}, new int[]{402,402,500,500});
            g.setColor(new Color(0x667067));
            for (int y = 410; y < 477; y += 12) {
                int perspective = (y - 402) / 2;
                g.drawLine(199 - perspective, y, 233 + perspective, y);
            }
            g.setColor(new Color(0x111b1f));
            for (int x = 28; x < 412; x += 17) {
                if (x > 177 && x < 254) continue;
                g.fillRect(x, 381, 3, 40);
                forme(g, new Color(0x111b1f), new int[]{x - 2, x + 1, x + 4}, new int[]{382,374,382});
            }
            g.drawLine(25, 399, 173, 399);
            g.drawLine(257, 399, 416, 399);
            // Brume en avant-plan.
            for (int i = 0; i < 6; i++) {
                g.setColor(new Color(124, 141, 130, 4));
                g.fillOval(-50 + i * 23, 402 + i * 9, 510, 52);
            }
            g.setClip(null);
            g.setColor(new Color(0x53615d));
            g.drawLine(164, 496, 198, 496);
            g.drawLine(242, 496, 276, 496);
            g.setColor(Theme.OR);
            g.draw(new Ellipse2D.Double(213, 488, 14, 14));
            g.drawLine(220, 502, 220, 512);
            g.drawLine(220, 508, 225, 508);
            g.setFont(Theme.titre(Font.ITALIC, 18));
            g.setColor(Theme.TEXTE);
            String phrase = "Chaque porte cache une histoire.";
            g.drawString(phrase, (440 - g.getFontMetrics().stringWidth(phrase)) / 2, 538);
            g.dispose();
        }

        private static void fenetre(Graphics2D g, int x, int y, int w, int h, boolean eclairee) {
            if (eclairee) {
                g.setColor(new Color(218, 168, 91, 13));
                g.fillOval(x - 13, y - 11, w + 26, h + 22);
            }
            g.setColor(eclairee ? new Color(0xbc9459) : new Color(0x142024));
            g.fillRoundRect(x, y, w, h, w, w);
            g.setColor(new Color(0x263137));
            g.drawLine(x + w / 2, y, x + w / 2, y + h);
            g.drawLine(x, y + h / 2, x + w, y + h / 2);
        }

        private static void forme(Graphics2D g, Color couleur, int[] xs, int[] ys) {
            if (couleur != null) g.setColor(couleur);
            Path2D chemin = new Path2D.Double();
            chemin.moveTo(xs[0], ys[0]);
            for (int i = 1; i < xs.length; i++) chemin.lineTo(xs[i], ys[i]);
            chemin.closePath();
            g.fill(chemin);
        }
    }
}
