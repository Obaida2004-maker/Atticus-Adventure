package graphique;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import objet.Arme;
import objet.Cle;
import objet.Nourriture;
import objet.Objet;
import objet.Tresor;

/** Petites illustrations vectorielles de l'interface, sans police d'emojis ni ressources externes. */
public final class Symboles {
    private static final Color OR = new Color(221, 181, 101);
    private static final Color CLAIR = new Color(248, 229, 177);
    private Symboles() { }

    public static String typeObjet(Objet objet) {
        if (objet instanceof Arme) return "arme";
        if (objet instanceof Nourriture) return "nourriture";
        if (objet instanceof Cle) return "cle";
        if (objet instanceof Tresor) return "tresor";
        return "sac";
    }

    /** Dessine dans un carré, en conservant l'état du Graphics2D fourni. */
    public static void dessiner(Graphics2D source, String type, int x, int y, int taille, double temps) {
        Graphics2D g = (Graphics2D) source.create();
        g.translate(x, y);
        g.scale(taille / 64.0, taille / 64.0);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (type.startsWith("monstre")) monstre(g, type);
        else if (type.startsWith("compagnon")) personnage(g, false, type);
        else switch (type) {
            case "joueur" -> personnage(g, true, type);
            case "arme" -> arme(g);
            case "cle" -> cle(g);
            case "nourriture" -> nourriture(g);
            case "tresor" -> tresor(g, temps);
            case "porte" -> porte(g);
            case "escalier" -> escalier(g);
            case "sortie" -> sortie(g);
            case "coeur" -> coeur(g);
            default -> sac(g);
        }
        g.dispose();
    }

    private static void ombre(Graphics2D g, int largeur) {
        g.setColor(new Color(0, 0, 0, 95));
        g.fillOval(32 - largeur / 2, 50, largeur, 10);
    }

    private static void personnage(Graphics2D g, boolean joueur, String type) {
        ombre(g, 39);
        Color cape = joueur ? new Color(58, 107, 117) : new Color(116, 101, 146);
        Color sombre = joueur ? new Color(34, 63, 74) : new Color(71, 60, 93);
        g.setColor(sombre);
        g.fillPolygon(new int[] {19, 45, 50, 14}, new int[] {25, 25, 53, 53}, 4);
        g.setColor(cape);
        g.fillRoundRect(19, 25, 26, 28, 10, 10);
        g.setColor(new Color(28, 30, 35));
        g.fillRoundRect(22, 47, 8, 10, 3, 3);
        g.fillRoundRect(35, 47, 8, 10, 3, 3);
        g.setColor(OR);
        g.fillRoundRect(20, 40, 24, 4, 2, 2);
        g.setColor(CLAIR);
        g.fillRect(29, 40, 5, 5);
        g.setColor(sombre);
        g.fillOval(17, 9, 30, 30);
        g.setColor(cape);
        g.fillArc(18, 7, 28, 32, 0, 180);
        g.setColor(new Color(212, 171, 126));
        g.fillRoundRect(24, 19, 17, 15, 7, 7);
        g.setColor(new Color(36, 36, 40));
        g.fillRect(26, 24, 3, 3);
        g.fillRect(36, 24, 3, 3);
        g.setColor(new Color(255, 228, 165));
        g.drawLine(24, 15, 33, 10);
        if (joueur) {
            g.setColor(new Color(197, 213, 214));
            g.fillPolygon(new int[] {48, 52, 55, 49}, new int[] {40, 15, 11, 41}, 4);
            g.setColor(OR);
            g.drawLine(45, 39, 56, 42);
            g.setColor(new Color(137, 89, 60));
            g.drawLine(49, 41, 47, 49);
        } else {
            g.setColor(new Color(154, 119, 75));
            g.setStroke(new BasicStroke(3));
            g.drawLine(49, 19, 49, 54);
            if (type.contains("MAGE")) {
                g.setColor(new Color(170, 186, 236));
                g.fillOval(45, 12, 9, 11);
            }
        }
    }

    private static void monstre(Graphics2D g, String type) {
        ombre(g, 42);
        boolean squelette = type.contains("SQUELETTE");
        boolean dragon = type.contains("DRAGON");
        boolean vampire = type.contains("VAMPIRE");
        Color peau = squelette ? new Color(209, 206, 182)
                : dragon ? new Color(163, 91, 65)
                : vampire ? new Color(183, 167, 177) : new Color(139, 160, 99);
        if (dragon) {
            g.setColor(new Color(111, 55, 48));
            g.fillPolygon(new int[] {22, 5, 12, 2, 26}, new int[] {28, 13, 35, 42, 45}, 5);
            g.fillPolygon(new int[] {42, 59, 52, 62, 38}, new int[] {28, 13, 35, 42, 45}, 5);
        }
        g.setColor(new Color(91, 60, 61));
        g.fillRoundRect(17, 28, 32, 25, 10, 10);
        g.setColor(new Color(58, 43, 43));
        g.fillRect(21, 48, 9, 8);
        g.fillRect(36, 48, 9, 8);
        g.setColor(peau.darker());
        g.fillPolygon(new int[] {21, 7, 18}, new int[] {17, 12, 29}, 3);
        g.fillPolygon(new int[] {43, 57, 46}, new int[] {17, 12, 29}, 3);
        g.setColor(peau);
        g.fillRoundRect(17, 12, 30, 28, 12, 12);
        if (squelette) {
            g.setColor(new Color(60, 60, 55));
            g.fillOval(22, 21, 8, 9);
            g.fillOval(35, 21, 8, 9);
            g.drawLine(25, 34, 39, 34);
            g.drawLine(29, 31, 29, 37);
            g.drawLine(35, 31, 35, 37);
        } else {
            g.setColor(new Color(41, 43, 34));
            g.fillPolygon(new int[] {22, 30, 28, 23}, new int[] {22, 24, 28, 27}, 4);
            g.fillPolygon(new int[] {35, 43, 42, 37}, new int[] {24, 22, 27, 28}, 4);
            g.setColor(new Color(249, 211, 126));
            g.fillRect(25, 24, 3, 2);
            g.fillRect(37, 24, 3, 2);
            g.setColor(new Color(69, 55, 45));
            g.drawLine(26, 33, 39, 33);
            g.setColor(CLAIR);
            g.fillPolygon(new int[] {25, 29, 28}, new int[] {31, 31, 36}, 3);
            g.fillPolygon(new int[] {36, 40, 37}, new int[] {31, 31, 36}, 3);
        }
        g.setColor(new Color(132, 94, 65));
        g.setStroke(new BasicStroke(4));
        g.drawLine(49, 36, 54, 52);
        g.setColor(new Color(164, 174, 163));
        g.fillPolygon(new int[] {46, 48, 56, 53}, new int[] {33, 24, 30, 38}, 4);
    }

    private static void arme(Graphics2D g) {
        ombre(g, 35);
        g.rotate(.60, 32, 32);
        g.setColor(new Color(178, 198, 204));
        g.fillPolygon(new int[] {27, 27, 32, 37, 37}, new int[] {40, 15, 6, 15, 40}, 5);
        g.setColor(new Color(231, 239, 235));
        g.fillPolygon(new int[] {28, 28, 32, 32}, new int[] {38, 15, 9, 38}, 4);
        g.setColor(OR);
        g.fillRoundRect(18, 37, 28, 5, 3, 3);
        g.setColor(new Color(129, 84, 63));
        g.fillRoundRect(29, 41, 6, 14, 3, 3);
        g.setColor(OR);
        g.fillOval(27, 52, 10, 6);
    }

    private static void cle(Graphics2D g) {
        ombre(g, 34);
        g.rotate(.58, 32, 32);
        g.setColor(new Color(124, 91, 42));
        g.setStroke(new BasicStroke(8));
        g.drawOval(22, 8, 20, 20);
        g.drawLine(32, 29, 32, 53);
        g.setColor(OR);
        g.setStroke(new BasicStroke(5));
        g.drawOval(22, 7, 20, 20);
        g.drawLine(32, 28, 32, 51);
        g.drawLine(33, 43, 42, 43);
        g.drawLine(33, 51, 42, 51);
        g.setColor(CLAIR);
        g.setStroke(new BasicStroke(1.5f));
        g.drawArc(23, 8, 18, 18, 35, 135);
    }

    private static void nourriture(Graphics2D g) {
        ombre(g, 37);
        g.setColor(new Color(118, 65, 47));
        g.fillOval(12, 25, 40, 30);
        g.setColor(new Color(197, 90, 76));
        g.fillOval(13, 23, 27, 29);
        g.setColor(new Color(168, 67, 61));
        g.fillOval(28, 23, 24, 29);
        g.setColor(new Color(242, 152, 119));
        g.fillOval(18, 28, 6, 11);
        g.setColor(new Color(145, 112, 74));
        g.setStroke(new BasicStroke(3));
        g.drawLine(32, 26, 35, 14);
        g.setColor(new Color(140, 164, 95));
        g.fillOval(34, 13, 15, 8);
    }

    private static void tresor(Graphics2D g, double temps) {
        ombre(g, 43);
        g.setColor(new Color(100, 69, 45));
        g.fillRoundRect(12, 26, 40, 27, 5, 5);
        g.setColor(new Color(172, 119, 58));
        g.fillRoundRect(12, 19, 40, 20, 9, 9);
        g.setColor(OR);
        g.fillRect(18, 22, 4, 29);
        g.fillRect(42, 22, 4, 29);
        g.drawLine(13, 36, 51, 36);
        g.setColor(CLAIR);
        g.fillRoundRect(28, 32, 8, 11, 2, 2);
        g.setColor(new Color(78, 66, 47));
        g.fillOval(31, 35, 3, 4);
        g.setColor(new Color(250, 226, 160, (int) (150 + 100 * Math.sin(temps * 2) * Math.sin(temps * 2))));
        g.drawLine(45, 7, 45, 17);
        g.drawLine(40, 12, 50, 12);
        g.drawLine(19, 9, 19, 15);
        g.drawLine(16, 12, 22, 12);
    }

    private static void porte(Graphics2D g) {
        g.setColor(new Color(106, 101, 85));
        g.fillRoundRect(12, 6, 40, 52, 16, 16);
        g.setColor(new Color(113, 78, 51));
        g.fillRoundRect(17, 11, 30, 47, 12, 12);
        g.setColor(new Color(65, 48, 39));
        g.drawLine(26, 14, 26, 57);
        g.drawLine(36, 14, 36, 57);
        g.setColor(OR);
        g.fillRect(17, 29, 30, 3);
        g.fillRect(17, 47, 30, 3);
        g.fillOval(37, 37, 5, 5);
    }

    private static void escalier(Graphics2D g) {
        g.setColor(new Color(99, 124, 130));
        Path2D p = new Path2D.Double();
        p.moveTo(8, 53); p.lineTo(8, 44); p.lineTo(20, 44); p.lineTo(20, 33);
        p.lineTo(32, 33); p.lineTo(32, 22); p.lineTo(44, 22); p.lineTo(44, 11);
        p.lineTo(56, 11); p.lineTo(56, 53); p.closePath(); g.fill(p);
        g.setColor(new Color(181, 202, 197));
        g.drawLine(8, 44, 20, 44); g.drawLine(20, 33, 32, 33);
        g.drawLine(32, 22, 44, 22); g.drawLine(44, 11, 56, 11);
        g.setColor(new Color(54, 77, 85));
        g.drawLine(9, 53, 56, 53);
    }

    private static void sortie(Graphics2D g) {
        g.setColor(new Color(88, 126, 113));
        g.fillRoundRect(10, 6, 44, 53, 18, 18);
        g.setColor(new Color(41, 69, 66));
        g.fillRoundRect(16, 12, 32, 47, 14, 14);
        g.setColor(new Color(175, 209, 167));
        g.setStroke(new BasicStroke(4));
        g.drawLine(22, 35, 42, 35);
        g.drawLine(35, 27, 43, 35);
        g.drawLine(43, 35, 35, 43);
    }

    private static void sac(Graphics2D g) {
        ombre(g, 37);
        g.setColor(new Color(126, 91, 62));
        g.fillRoundRect(15, 18, 34, 37, 9, 9);
        g.setColor(new Color(173, 130, 79));
        g.fillRoundRect(15, 16, 34, 17, 9, 9);
        g.setColor(new Color(111, 80, 56));
        g.drawRoundRect(23, 9, 18, 13, 7, 7);
        g.setColor(OR);
        g.fillRoundRect(28, 26, 8, 10, 2, 2);
        g.setColor(new Color(193, 151, 100));
        g.drawRoundRect(22, 39, 20, 11, 4, 4);
    }

    private static void coeur(Graphics2D g) {
        g.setColor(new Color(191, 92, 88));
        Path2D p = new Path2D.Double();
        p.moveTo(32, 54); p.curveTo(5, 38, 7, 11, 21, 12);
        p.curveTo(28, 11, 32, 18, 32, 20); p.curveTo(35, 11, 44, 9, 50, 15);
        p.curveTo(64, 31, 45, 45, 32, 54); g.fill(p);
        g.setColor(new Color(233, 145, 129));
        g.drawArc(16, 17, 12, 18, 75, 100);
    }
}
