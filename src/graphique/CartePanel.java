package graphique;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;
import java.util.function.Consumer;
import javax.swing.JPanel;
import javax.swing.Timer;
import objet.Objet;
import personnage.Joueur;
import personnage.Monstre;
import personnage.PersonnageSecondaire;
import salle.Maison;
import salle.Porte;
import salle.Position;
import salle.Salle;
import salle.TypeCase;
import util.Direction;

/** Carte de la salle courante. Elle observe le modèle et ne décide d'aucune règle du jeu. */
public class CartePanel extends JPanel {
    private static final Color FOND = new Color(15, 20, 23);
    private static final Color OR = new Color(218, 178, 105);
    private static final Color ATTENUE = new Color(126, 138, 141);
    private Maison maison;
    private Joueur joueur;
    private Salle derniereSalle;
    private Consumer<Position> caseListener = p -> { };
    private Position survol;
    private Position selection;
    private int minX = -1, minY = -1, maxX = 1, maxY = 1;
    private double tailleCase = 64, origineX, origineY;
    private double departX, departY;
    private int cibleX, cibleY;
    private long debutMouvement;
    private final long origineTemps = System.nanoTime();
    private final Timer animation = new Timer(33, e -> repaint());

    public CartePanel() {
        setBackground(FOND);
        setOpaque(true);
        setFocusable(true);
        setPreferredSize(new Dimension(680, 480));
        setMinimumSize(new Dimension(240, 200));
        setToolTipText("");
        getAccessibleContext().setAccessibleName("Carte de la salle");
        getAccessibleContext().setAccessibleDescription("Cliquez sur une case pour la sélectionner, ou sur une case libre voisine pour vous déplacer.");
        MouseAdapter souris = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                Position p = positionSouris(e);
                if (p == null ? survol != null : !p.equals(survol)) {
                    survol = p;
                    setCursor(p == null ? Cursor.getDefaultCursor() : Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    repaint();
                }
            }
            @Override public void mouseExited(MouseEvent e) { survol = null; repaint(); }
            @Override public void mousePressed(MouseEvent e) {
                Position p = positionSouris(e);
                if (p != null && e.getButton() == MouseEvent.BUTTON1) caseListener.accept(p);
            }
        };
        addMouseMotionListener(souris);
        addMouseListener(souris);
    }

    public void setCaseListener(Consumer<Position> listener) {
        caseListener = listener == null ? p -> { } : listener;
    }

    public void setSelection(Position position) { selection = position; repaint(); }

    public void setEtat(Maison maison, Joueur joueur) {
        this.maison = maison;
        this.joueur = joueur;
        if (joueur == null || joueur.getPosition() == null) { repaint(); return; }
        Salle salle = joueur.getSalleActuelle();
        Position p = joueur.getPosition();
        if (salle != derniereSalle) {
            cibleX = p.get_x(); cibleY = p.get_y();
            departX = cibleX; departY = cibleY;
            debutMouvement = 0;
            selection = null; survol = null;
        } else if (p.get_x() != cibleX || p.get_y() != cibleY) {
            double progression = progression();
            departX += (cibleX - departX) * progression;
            departY += (cibleY - departY) * progression;
            cibleX = p.get_x(); cibleY = p.get_y();
            debutMouvement = System.nanoTime();
        }
        derniereSalle = salle;
        repaint();
    }

    @Override public void addNotify() { super.addNotify(); animation.start(); }
    @Override public void removeNotify() { animation.stop(); super.removeNotify(); }

    private double progression() {
        if (debutMouvement == 0) return 1;
        double t = Math.min(1, (System.nanoTime() - debutMouvement) / 145_000_000.0);
        return 1 - Math.pow(1 - t, 3);
    }

    private Position positionSouris(MouseEvent e) {
        if (joueur == null || tailleCase <= 0) return null;
        int x = (int) Math.floor((e.getX() - origineX) / tailleCase) + minX;
        int y = (int) Math.floor((e.getY() - origineY) / tailleCase) + minY;
        if (x < minX || x > maxX || y < minY || y > maxY) return null;
        Position p = new Position(x, y);
        Salle salle = joueur.getSalleActuelle();
        return salle.getTypeCase(x, y) == TypeCase.MUR && porteA(p) == null ? null : p;
    }

    @Override public String getToolTipText(MouseEvent event) {
        Position p = positionSouris(event);
        if (p == null || joueur == null) return null;
        Salle salle = joueur.getSalleActuelle();
        String prefixe = "(" + p.get_x() + ", " + p.get_y() + ") · ";
        if (p.equals(joueur.getPosition())) return prefixe + "Atticus · " + joueur.getPointsVie() + " PV";
        Objet objet = salle.getObjet(p);
        if (objet != null) return prefixe + objet.getNom() + " · cliquer pour sélectionner";
        Monstre monstre = salle.getMonstre(p);
        if (monstre != null) return prefixe + monstre.getNom() + " · " + monstre.getPointsVie() + " PV";
        for (PersonnageSecondaire personnage : salle.getPersonnages()) {
            if (p.equals(personnage.getPosition())) return prefixe + personnage.getNom() + " · " + personnage.getPointsVie() + " PV";
        }
        Porte porte = porteA(p);
        if (porte != null) {
            for (Direction d : Direction.values()) {
                if (salle.getPortes(d).contains(porte) && (d == Direction.HAUT || d == Direction.BAS)) {
                    return prefixe + "Escalier · " + (d == Direction.HAUT ? "monter" : "descendre");
                }
            }
            return prefixe + "Porte " + (porte.estVerrouillee() ? "verrouillée" : "déverrouillée");
        }
        if (estSortie(p)) return prefixe + "Sortie · rejoignez-la avec le trésor";
        return prefixe + "Sol libre";
    }

    private Porte porteA(Position p) {
        if (joueur == null || p == null) return null;
        Salle salle = joueur.getSalleActuelle();
        for (Porte porte : salle.getToutesLesPortes()) if (p.equals(porte.getPosition(salle))) return porte;
        return null;
    }

    private boolean estSortie(Position p) {
        return maison != null && joueur != null && maison.estSortie(joueur.getSalleActuelle())
                && p.equals(maison.getPositionSortie());
    }

    private int px(double x) { return (int) Math.round(origineX + (x - minX) * tailleCase); }
    private int py(double y) { return (int) Math.round(origineY + (y - minY) * tailleCase); }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        int largeur = getWidth(), hauteur = getHeight();
        double temps = (System.nanoTime() - origineTemps) / 1_000_000_000.0;
        g.setPaint(new RadialGradientPaint(new Point2D.Float(largeur * .5f, hauteur * .48f),
                Math.max(1, largeur * .65f), new float[] {0, 1}, new Color[] {new Color(32, 42, 43), FOND}));
        g.fillRect(0, 0, largeur, hauteur);
        dessinerFond(g, largeur, hauteur, temps);
        if (joueur == null || joueur.getSalleActuelle() == null) { g.dispose(); return; }
        Salle salle = joueur.getSalleActuelle();
        minX = -1; minY = -1; maxX = salle.getLargeur(); maxY = salle.getHauteur();
        for (Porte porte : salle.getToutesLesPortes()) {
            Position p = porte.getPosition(salle);
            if (p != null) {
                minX = Math.min(minX, p.get_x()); minY = Math.min(minY, p.get_y());
                maxX = Math.max(maxX, p.get_x()); maxY = Math.max(maxY, p.get_y());
            }
        }
        int colonnes = maxX - minX + 1, lignes = maxY - minY + 1;
        tailleCase = Math.max(4, Math.min(90, Math.min((largeur - 68.0) / colonnes, (hauteur - 64.0) / lignes)));
        origineX = (largeur - colonnes * tailleCase) / 2;
        origineY = (hauteur - lignes * tailleCase) / 2 - 4;
        int t = (int) Math.ceil(tailleCase);
        g.setColor(new Color(0, 0, 0, 65));
        g.fillRoundRect((int) origineX - 10, (int) origineY + 10, (int) (colonnes * tailleCase) + 20,
                (int) (lignes * tailleCase) + 18, 16, 16);
        for (int y = minY; y <= maxY; y++) for (int x = minX; x <= maxX; x++) {
            Position p = new Position(x, y);
            if (salle.getTypeCase(x, y) == TypeCase.SOL) sol(g, x, y, t);
            else mur(g, salle, x, y, t);
            if (estSortie(p)) {
                g.setColor(new Color(92, 154, 122, 35));
                g.fillRoundRect(px(x) + 3, py(y) + 3, t - 6, t - 6, 8, 8);
                symbole(g, "sortie", p, temps, 0);
            }
        }
        dessinerPortes(g, salle, temps);
        Position positionJoueur = joueur.getPosition();
        g.setPaint(new RadialGradientPaint(new Point2D.Double(px(positionJoueur.get_x()) + tailleCase / 2,
                py(positionJoueur.get_y()) + tailleCase / 2), (float) Math.max(1, tailleCase * 2.1),
                new float[] {0, 1}, new Color[] {new Color(244, 201, 113, 19), new Color(244, 201, 113, 0)}));
        g.fillRect((int) origineX, (int) origineY, (int) (colonnes * tailleCase), (int) (lignes * tailleCase));
        for (Objet objet : salle.getObjets()) {
            if (objet.getPosition() != null) symbole(g, Symboles.typeObjet(objet), objet.getPosition(), temps,
                    Math.sin(temps * 1.8 + objet.getPosition().get_x()) * 1.3);
        }
        for (PersonnageSecondaire personnage : salle.getPersonnages()) {
            String type = "compagnon" + (personnage.getType() == null ? "" : ":" + personnage.getType().name());
            symbole(g, type, personnage.getPosition(), temps, 0);
        }
        for (Monstre monstre : salle.getMonstres()) {
            String type = "monstre" + (monstre.getType() == null ? "" : ":" + monstre.getType().name());
            symbole(g, type, monstre.getPosition(), temps, Math.sin(temps * 2 + monstre.getPosition().get_x()) * .8);
            barreMonstre(g, monstre);
        }
        if (selection != null) encadrer(g, selection, OR, false);
        if (survol != null) encadrer(g, survol, new Color(230, 223, 197, 135), true);
        double progression = progression();
        double joueurX = departX + (cibleX - departX) * progression;
        double joueurY = departY + (cibleY - departY) * progression;
        g.setColor(new Color(216, 183, 112, 35));
        g.fillOval(px(joueurX) + t / 7, py(joueurY) + t * 5 / 7, t * 5 / 7, t / 5);
        g.setColor(new Color(218, 178, 105, 170));
        g.setStroke(new BasicStroke(1.2f));
        g.drawOval(px(joueurX) + t / 6, py(joueurY) + t * 5 / 7, t * 2 / 3, t / 6);
        Symboles.dessiner(g, "joueur", px(joueurX) + t / 12, py(joueurY) - t / 12, t * 5 / 6, temps);
        dessinerTorches(g, salle, temps);
        coordonnees(g, salle);
        boussole(g, largeur - 38, 34);
        legende(g, largeur, hauteur);
        g.dispose();
    }

    private void dessinerFond(Graphics2D g, int largeur, int hauteur, double temps) {
        g.setColor(new Color(100, 113, 110, 12));
        for (int y = 17; y < hauteur; y += 28) for (int x = 17; x < largeur; x += 28) g.fillRect(x, y, 1, 1);
        for (int i = 0; i < 13; i++) {
            double x = largeur * ((i * .237 + .11) % 1);
            double y = hauteur - ((temps * (3 + i % 4) + i * 43) % Math.max(1, hauteur));
            g.setColor(new Color(214, 178, 107, 12 + i % 4 * 6));
            g.fill(new java.awt.geom.Ellipse2D.Double(x, y, 1.5, 1.5));
        }
    }

    private void sol(Graphics2D g, int x, int y, int t) {
        int a = px(x), b = py(y), variation = Math.floorMod(x * 13 + y * 7, 6);
        g.setPaint(new GradientPaint(a, b, new Color(58 + variation, 67 + variation, 65 + variation),
                a + t, b + t, new Color(42 + variation, 50 + variation, 49 + variation)));
        g.fillRect(a, b, t, t);
        g.setColor(new Color(23, 31, 31, 180));
        g.drawRect(a + 1, b + 1, t - 2, t - 2);
        g.setColor(new Color(130, 139, 128, 26));
        g.drawLine(a + 3, b + 3, a + t - 4, b + 3);
        g.drawLine(a + 3, b + 3, a + 3, b + t - 4);
        if (variation == 0 && t > 28) {
            g.setColor(new Color(28, 37, 35, 95));
            g.drawLine(a + t * 2 / 3, b + t / 3, a + t * 3 / 4, b + t / 2);
            g.drawLine(a + t * 3 / 4, b + t / 2, a + t * 2 / 3, b + t * 3 / 4);
        }
        g.setColor(new Color(166, 172, 145, 15));
        g.fillRect(a + t / 5, b + t * 3 / 4, 2, 2);
    }

    private void mur(Graphics2D g, Salle salle, int x, int y, int t) {
        boolean voisin = false;
        for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++) {
            if (salle.getTypeCase(x + dx, y + dy) == TypeCase.SOL) voisin = true;
        }
        if (!voisin) return;
        int a = px(x), b = py(y);
        g.setColor(new Color(25, 31, 33));
        g.fillRect(a, b, t, t);
        g.setPaint(new GradientPaint(a, b + 3, new Color(68, 73, 69), a, b + t - 5, new Color(38, 45, 45)));
        g.fillRoundRect(a + 2, b + 2, t - 4, t - 7, 4, 4);
        g.setColor(new Color(123, 127, 111, 48));
        g.drawLine(a + 5, b + 3, a + t - 6, b + 3);
        g.setColor(new Color(14, 21, 23, 160));
        g.drawLine(a + 2, b + t / 2, a + t - 3, b + t / 2);
        int joint = Math.floorMod(x + y, 2) == 0 ? t / 3 : t * 2 / 3;
        g.drawLine(a + joint, b + 3, a + joint, b + t / 2);
        g.drawLine(a + t - joint, b + t / 2, a + t - joint, b + t - 7);
        if (salle.getTypeCase(x, y + 1) == TypeCase.SOL) {
            g.setColor(new Color(0, 0, 0, 36));
            g.fillRect(a, b + t, t, Math.max(2, t / 10));
        }
    }

    private void dessinerPortes(Graphics2D g, Salle salle, double temps) {
        int t = (int) tailleCase;
        for (Direction direction : Direction.values()) for (Porte porte : salle.getPortes(direction)) {
            Position p = porte.getPosition(salle);
            if (p == null) continue;
            boolean escalier = direction == Direction.HAUT || direction == Direction.BAS;
            int a = px(p.get_x()), b = py(p.get_y());
            g.setColor(escalier ? new Color(40, 65, 69) : new Color(43, 37, 29));
            g.fillRoundRect(a + 2, b + 2, t - 4, t - 4, 5, 5);
            symbole(g, escalier ? "escalier" : "porte", p, temps, 0);
            if (porte.estVerrouillee()) {
                int s = Math.max(10, t / 4), bx = a + t - s - 3, by = b + t - s - 3;
                g.setColor(new Color(43, 32, 28));
                g.fillRoundRect(bx - 2, by - 3, s + 4, s + 5, 4, 4);
                g.setColor(OR);
                g.setStroke(new BasicStroke(1.5f));
                g.drawArc(bx + s / 4, by - s / 5, s / 2, s * 2 / 3, 0, 180);
                g.fillRoundRect(bx, by + s / 4, s, s * 3 / 4, 2, 2);
                g.setColor(new Color(85, 62, 35));
                g.fillOval(bx + s / 2 - 1, by + s / 2, 3, 4);
            }
            if (escalier && t > 30) {
                g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(10, t / 6)));
                g.setColor(new Color(198, 219, 209));
                g.drawString(direction == Direction.HAUT ? "+" : "−", a + t - 14, b + 15);
            }
        }
    }

    private void symbole(Graphics2D g, String type, Position p, double temps, double dy) {
        if (p == null) return;
        int t = (int) tailleCase;
        Symboles.dessiner(g, type, px(p.get_x()) + t / 10, py(p.get_y()) + t / 12 + (int) dy, t * 4 / 5, temps);
    }

    private void barreMonstre(Graphics2D g, Monstre monstre) {
        if (tailleCase < 30) return;
        int t = (int) tailleCase;
        Position p = monstre.getPosition();
        int a = px(p.get_x()) + t / 4, b = py(p.get_y()) + t - 5, w = t / 2;
        g.setColor(new Color(25, 25, 27)); g.fillRoundRect(a, b, w, 3, 2, 2);
        // La longueur de cette jauge est relative aux PV initiaux configurés du monstre.
        double ratio = Math.min(1, monstre.getPointsVie() / (double) Math.max(1, util.Configuration.getPvMonstre()));
        g.setColor(new Color(190, 94, 79)); g.fillRoundRect(a, b, (int) (w * ratio), 3, 2, 2);
    }

    private void encadrer(Graphics2D g, Position p, Color couleur, boolean pointille) {
        int t = (int) tailleCase, a = px(p.get_x()), b = py(p.get_y());
        g.setColor(new Color(couleur.getRed(), couleur.getGreen(), couleur.getBlue(), 18));
        g.fillRoundRect(a + 2, b + 2, t - 4, t - 4, 7, 7);
        g.setColor(couleur);
        g.setStroke(pointille ? new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 1, new float[] {3, 4}, 0)
                : new BasicStroke(1.7f));
        g.drawRoundRect(a + 3, b + 3, t - 6, t - 6, 6, 6);
        g.setStroke(new BasicStroke(1));
    }

    private void dessinerTorches(Graphics2D g, Salle salle, double temps) {
        int t = (int) tailleCase;
        if (t < 30) return;
        int[] xs = {-1, salle.getLargeur()};
        for (int cote = 0; cote < 2; cote++) {
            int x = xs[cote], y = Math.max(0, salle.getHauteur() / 2);
            if (porteA(new Position(x, y)) != null || salle.getTypeCase(cote == 0 ? 0 : salle.getLargeur() - 1, y) == TypeCase.MUR) continue;
            float a = px(x) + t / 2f, b = py(y) + t / 2f;
            float rayon = (float) (t * (1.15 + .05 * Math.sin(temps * 6 + cote)));
            g.setPaint(new RadialGradientPaint(new Point2D.Float(a, b), rayon, new float[] {0, .35f, 1},
                    new Color[] {new Color(244, 174, 66, 62), new Color(244, 174, 66, 17), new Color(244, 174, 66, 0)}));
            g.fillOval((int) (a - rayon), (int) (b - rayon), (int) (rayon * 2), (int) (rayon * 2));
            g.setStroke(new BasicStroke(Math.max(2, t / 18)));
            g.setColor(new Color(104, 81, 52)); g.drawLine((int) a - 2, (int) b + 5, (int) a + 2, (int) b + t / 5);
            g.setColor(new Color(224, 140, 53));
            g.fillOval((int) a - t / 16, (int) b - t / 8, t / 8 + 2, t / 5);
            g.setColor(new Color(255, 224, 141));
            g.fillOval((int) a - t / 30, (int) b - t / 12, t / 15 + 1, t / 8);
        }
    }

    private void coordonnees(Graphics2D g, Salle salle) {
        if (tailleCase < 22) return;
        g.setColor(new Color(115, 128, 127, 155));
        g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 10));
        for (int x = 0; x < salle.getLargeur(); x++) {
            String s = Integer.toString(x);
            g.drawString(s, px(x) + ((int) tailleCase - g.getFontMetrics().stringWidth(s)) / 2, (int) origineY - 11);
        }
        for (int y = 0; y < salle.getHauteur(); y++) {
            String s = Integer.toString(y);
            g.drawString(s, (int) origineX - g.getFontMetrics().stringWidth(s) - 12, py(y) + (int) tailleCase / 2 + 4);
        }
    }

    private void boussole(Graphics2D g, int x, int y) {
        g.setColor(new Color(132, 139, 128, 80));
        g.setStroke(new BasicStroke(1));
        g.drawLine(x - 10, y, x + 10, y); g.drawLine(x, y - 10, x, y + 10);
        g.setColor(OR);
        g.fillPolygon(new int[] {x, x - 3, x + 3}, new int[] {y - 9, y + 1, y + 1}, 3);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 9));
        g.setColor(ATTENUE); g.drawString("N", x - 3, y - 15);
    }

    private void legende(Graphics2D g, int largeur, int hauteur) {
        if (largeur < 330 || hauteur < 220) return;
        String[] noms = {"Vous", "Compagnon", "Ennemi", "Objet"};
        Color[] couleurs = {OR, new Color(155, 140, 188), new Color(192, 107, 90), new Color(145, 174, 137)};
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
        int total = 0;
        for (String nom : noms) total += 21 + g.getFontMetrics().stringWidth(nom);
        int x = (largeur - total) / 2, y = hauteur - 22;
        for (int i = 0; i < noms.length; i++) {
            g.setColor(couleurs[i]); g.fillOval(x, y - 6, 5, 5);
            g.setColor(ATTENUE); g.drawString(noms[i], x + 11, y);
            x += 21 + g.getFontMetrics().stringWidth(noms[i]);
        }
    }
}
